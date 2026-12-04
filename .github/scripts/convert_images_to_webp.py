#!/usr/bin/env python3
"""Convert PNG/JPEG images to full-size WebP and generate preview thumbnails.

Existing WebP files also get thumbnails without re-encoding the full-size image.
Thumbnails use the name <stem>.thumb.webp and are never treated as source images.
Converted PNG/JPEG sources are deleted after both outputs are written successfully.
Use --no-delete-source to retain the originals.

Requires Pillow 10 or newer:
    python -m pip install "Pillow>=10"
"""

from __future__ import annotations

import argparse
import io
import math
import os
import sys
from dataclasses import dataclass
from pathlib import Path

try:
    from PIL import Image, ImageCms, ImageOps, features
except ImportError:
    print('Pillow is required. Install it with: python -m pip install "Pillow>=10"', file=sys.stderr)
    raise SystemExit(2)


SOURCE_SUFFIXES = {".png", ".jpg", ".jpeg"}
THUMBNAIL_SUFFIX = ".thumb.webp"
DEFAULT_DIRECTORY = Path(__file__).resolve().parents[2] / "previews" / "config"


@dataclass(frozen=True)
class EncodedImage:
    data: bytes
    description: str


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description=(
            "Recursively convert PNG/JPG/JPEG files to full-size WebP and generate "
            "<stem>.thumb.webp previews. Existing WebP files also get thumbnails. "
            "Full-size images are never resized; a lossless encode is preferred, "
            "with lossy quality adjusted to fit the size limit when needed."
        )
    )
    parser.add_argument(
        "directory",
        nargs="?",
        type=Path,
        default=DEFAULT_DIRECTORY,
        help=f"directory to process (default: {DEFAULT_DIRECTORY})",
    )
    parser.add_argument(
        "--max-kb",
        type=float,
        default=200.0,
        help="strict full-size output limit in decimal KB, where 1 KB = 1000 bytes (default: 200)",
    )
    parser.add_argument(
        "--min-quality",
        type=int,
        default=60,
        help="fail instead of encoding below this lossy quality (default: 60)",
    )
    parser.add_argument(
        "--thumbnail-width",
        type=int,
        default=320,
        help="maximum thumbnail width in pixels; never upscale (default: 320)",
    )
    parser.add_argument(
        "--thumbnail-quality",
        type=int,
        default=80,
        help="lossy WebP quality for thumbnails, from 1 to 100 (default: 80)",
    )
    parser.add_argument(
        "--delete-source",
        action=argparse.BooleanOptionalAction,
        default=True,
        help="delete converted PNG/JPEG sources after both outputs are written (default: enabled)",
    )
    parser.add_argument(
        "--overwrite",
        action="store_true",
        help="replace existing thumbnails and PNG/JPEG conversion outputs; preserve source WebP files",
    )
    parser.add_argument(
        "--dry-run",
        action="store_true",
        help="encode and report results without writing or deleting files",
    )
    return parser.parse_args()


def format_size(size: int) -> str:
    return f"{size / 1000:.1f} KB"


def thumbnail_path(source: Path) -> Path:
    return source.with_name(f"{source.stem}{THUMBNAIL_SUFFIX}")


def collect_sources(directory: Path) -> list[Path]:
    files = sorted(
        (path for path in directory.rglob("*") if path.is_file()),
        key=lambda path: str(path).casefold(),
    )
    outputs: dict[str, Path] = {}
    collisions: list[tuple[Path, Path]] = []
    for source in files:
        if source.suffix.lower() not in SOURCE_SUFFIXES:
            continue
        output_key = str(source.with_suffix(".webp").resolve()).casefold()
        previous = outputs.get(output_key)
        if previous is not None:
            collisions.append((previous, source))
        else:
            outputs[output_key] = source

    if collisions:
        details = "\n".join(f"  {first}\n  {second}" for first, second in collisions)
        raise ValueError(f"multiple source files would write the same WebP:\n{details}")

    for source in files:
        if source.suffix.lower() == ".webp" and not source.name.lower().endswith(THUMBNAIL_SUFFIX):
            # Prefer the original PNG/JPEG when its converted WebP is also present.
            outputs.setdefault(str(source.resolve()).casefold(), source)

    sources = sorted(outputs.values(), key=lambda path: str(path).casefold())
    for source in sources:
        thumbnail_key = str(thumbnail_path(source).resolve()).casefold()
        if thumbnail_key in outputs:
            raise ValueError(
                f"thumbnail output conflicts with a full-size image:\n"
                f"  {source}\n  {outputs[thumbnail_key]}"
            )
    return sources


def prepare_image(source: Path) -> tuple[Image.Image, dict[str, bytes]]:
    with Image.open(source) as opened:
        if getattr(opened, "n_frames", 1) != 1:
            raise ValueError("animated images are not supported")

        opened.load()
        metadata: dict[str, bytes] = {}
        icc_profile = opened.info.get("icc_profile")
        if isinstance(icc_profile, bytes) and icc_profile:
            metadata["icc_profile"] = icc_profile
        xmp = opened.info.get("xmp")
        if isinstance(xmp, bytes) and xmp:
            metadata["xmp"] = xmp

        # Bake JPEG orientation into the pixels because WebP EXIF orientation support
        # varies between consumers. This rotates only; it never rescales the image.
        image = ImageOps.exif_transpose(opened)
        exif = image.getexif()
        if exif:
            metadata["exif"] = exif.tobytes()
        image = image.copy()

    if image.mode == "CMYK":
        if "icc_profile" in metadata:
            try:
                source_profile = ImageCms.ImageCmsProfile(io.BytesIO(metadata["icc_profile"]))
                target_profile = ImageCms.createProfile("sRGB")
                image = ImageCms.profileToProfile(
                    image,
                    source_profile,
                    target_profile,
                    outputMode="RGB",
                )
                metadata["icc_profile"] = ImageCms.ImageCmsProfile(target_profile).tobytes()
            except (OSError, ValueError, ImageCms.PyCMSError):
                image = image.convert("RGB")
                metadata.pop("icc_profile", None)
        else:
            image = image.convert("RGB")
    elif image.mode == "P":
        image = image.convert("RGBA" if "transparency" in image.info else "RGB")
    elif "A" in image.getbands():
        if image.mode != "RGBA":
            image = image.convert("RGBA")
    elif image.mode != "RGB":
        image = image.convert("RGB")

    return image, metadata


def encode_webp(
    image: Image.Image,
    metadata: dict[str, bytes],
    *,
    lossless: bool,
    quality: int,
) -> bytes:
    output = io.BytesIO()
    image.save(
        output,
        format="WEBP",
        lossless=lossless,
        quality=quality,
        method=6,
        exact=True,
        **metadata,
    )
    return output.getvalue()


def choose_encoding(
    image: Image.Image,
    metadata: dict[str, bytes],
    max_bytes: int,
    min_quality: int,
) -> EncodedImage:
    lossless = encode_webp(image, metadata, lossless=True, quality=100)
    if len(lossless) < max_bytes:
        return EncodedImage(lossless, "lossless")

    cache: dict[int, bytes] = {}

    def lossy(quality: int) -> bytes:
        if quality not in cache:
            cache[quality] = encode_webp(image, metadata, lossless=False, quality=quality)
        return cache[quality]

    quality_100 = lossy(100)
    if len(quality_100) < max_bytes:
        return EncodedImage(quality_100, "lossy q100")

    low = min_quality
    high = 99
    best_quality: int | None = None
    while low <= high:
        quality = (low + high) // 2
        if len(lossy(quality)) < max_bytes:
            best_quality = quality
            low = quality + 1
        else:
            high = quality - 1

    if best_quality is None:
        smallest = lossy(min_quality)
        raise ValueError(
            f"cannot get below {format_size(max_bytes)} at q{min_quality} "
            f"(result: {format_size(len(smallest))}); lower --min-quality or allow resizing"
        )

    # WebP output size is normally monotonic with quality. Check nearby qualities
    # as well so small encoder fluctuations do not needlessly lower the result.
    for quality in range(min(99, best_quality + 3), best_quality, -1):
        if len(lossy(quality)) < max_bytes:
            best_quality = quality
            break

    return EncodedImage(lossy(best_quality), f"lossy q{best_quality}")


def encode_thumbnail(
    image: Image.Image,
    metadata: dict[str, bytes],
    width: int,
    quality: int,
) -> tuple[bytes, tuple[int, int]]:
    target_width = min(width, image.width)
    target_height = max(1, round(image.height * target_width / image.width))
    with image.resize((target_width, target_height), Image.Resampling.LANCZOS) as thumbnail:
        # Preserve color management, but omit full-size EXIF/XMP from the preview.
        color_metadata = {key: value for key, value in metadata.items() if key == "icc_profile"}
        data = encode_webp(thumbnail, color_metadata, lossless=False, quality=quality)
        return data, thumbnail.size


def write_atomic(output: Path, data: bytes) -> None:
    temporary = output.with_name(f".{output.name}.{os.getpid()}.tmp")
    try:
        temporary.write_bytes(data)
        os.replace(temporary, output)
    finally:
        temporary.unlink(missing_ok=True)


def main() -> int:
    args = parse_args()
    directory = args.directory.expanduser().resolve()
    if not directory.is_dir():
        print(f"error: directory does not exist: {directory}", file=sys.stderr)
        return 2
    if not math.isfinite(args.max_kb) or args.max_kb <= 0:
        print("error: --max-kb must be finite and greater than zero", file=sys.stderr)
        return 2
    byte_limit = args.max_kb * 1000
    if not math.isfinite(byte_limit) or byte_limit < 1:
        print("error: --max-kb must produce a finite limit of at least 1 byte", file=sys.stderr)
        return 2
    max_bytes = int(byte_limit)
    if not 1 <= args.min_quality <= 100:
        print("error: --min-quality must be between 1 and 100", file=sys.stderr)
        return 2
    if args.thumbnail_width <= 0:
        print("error: --thumbnail-width must be greater than zero", file=sys.stderr)
        return 2
    if not 1 <= args.thumbnail_quality <= 100:
        print("error: --thumbnail-quality must be between 1 and 100", file=sys.stderr)
        return 2
    if not features.check("webp"):
        print("error: this Pillow installation has no WebP encoder", file=sys.stderr)
        return 2

    try:
        sources = collect_sources(directory)
    except ValueError as error:
        print(f"error: {error}", file=sys.stderr)
        return 2

    if not sources:
        print(f"No PNG/JPEG/WebP source images found under {directory}")
        return 0

    converted = 0
    thumbnails = 0
    skipped = 0
    failed = 0
    total_bytes = 0

    for source in sources:
        output = source if source.suffix.lower() == ".webp" else source.with_suffix(".webp")
        thumbnail = thumbnail_path(source)
        relative_source = source.relative_to(directory)
        convert_full_size = source.suffix.lower() in SOURCE_SUFFIXES and (
            not output.is_file() or args.overwrite
        )
        generate_thumbnail = convert_full_size or not thumbnail.is_file() or args.overwrite
        if not convert_full_size and not generate_thumbnail:
            print(f"SKIP  {relative_source} (full-size WebP and thumbnail already exist)")
            skipped += 1
            continue

        try:
            # Fill missing thumbnails from the actual full-size output when it is retained.
            image_source = source if convert_full_size else output
            image, metadata = prepare_image(image_source)
            try:
                width, height = image.size
                encoded = (
                    choose_encoding(image, metadata, max_bytes, args.min_quality)
                    if convert_full_size else None
                )
                if generate_thumbnail:
                    thumbnail_data, thumbnail_size = encode_thumbnail(
                        image, metadata, args.thumbnail_width, args.thumbnail_quality
                    )
            finally:
                image.close()

            if not args.dry_run:
                if encoded is not None:
                    write_atomic(output, encoded.data)
                if generate_thumbnail:
                    write_atomic(thumbnail, thumbnail_data)
                if args.delete_source and convert_full_size:
                    source.unlink()

            action = "WOULD" if args.dry_run else "OK"
            if encoded is not None:
                print(
                    f"{action:<5} {relative_source} -> {output.relative_to(directory)} | "
                    f"{width}x{height} | {format_size(len(encoded.data))} | {encoded.description}"
                )
                converted += 1
                total_bytes += len(encoded.data)
            if generate_thumbnail:
                thumbnail_width, thumbnail_height = thumbnail_size
                print(
                    f"{action:<5} {relative_source} -> {thumbnail.relative_to(directory)} | "
                    f"{thumbnail_width}x{thumbnail_height} | "
                    f"{format_size(len(thumbnail_data))} | thumbnail q{args.thumbnail_quality}"
                )
                thumbnails += 1
                total_bytes += len(thumbnail_data)
        except (OSError, ValueError) as error:
            print(f"FAIL  {relative_source}: {error}", file=sys.stderr)
            failed += 1

    verb = "would convert" if args.dry_run else "converted"
    thumbnail_verb = "would generate" if args.dry_run else "generated"
    print(
        f"Summary: {verb} {converted} full-size, {thumbnail_verb} {thumbnails} thumbnails, "
        f"skipped {skipped}, failed {failed}, WebP total {format_size(total_bytes)}"
    )
    return 1 if failed else 0


if __name__ == "__main__":
    raise SystemExit(main())
