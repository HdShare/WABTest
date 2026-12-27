#!/usr/bin/env python3
"""Build preview abtest.json with screenshot availability using the standard library.

Before serving the preview locally, run:
    python .github/scripts/build_preview_data.py
    python -m http.server 8000 --bind 127.0.0.1 --directory web

The generated abtest.json is a deployment artifact, not an application asset.
"""

from __future__ import annotations

import argparse
import json
import os
import sys
from pathlib import Path


REPOSITORY_ROOT = Path(__file__).resolve().parents[2]
PREVIEW_DIRECTORY = REPOSITORY_ROOT / "web"
DEFAULT_SOURCE = REPOSITORY_ROOT / "app/src/main/assets/abtest.json"


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=DEFAULT_SOURCE, help="application configuration JSON")
    parser.add_argument(
        "--config-directory", type=Path, default=PREVIEW_DIRECTORY / "abtest",
        help="directory containing screenshot folders and no-preview.json markers",
    )
    parser.add_argument("--output", type=Path, default=PREVIEW_DIRECTORY / "abtest.json", help="generated website JSON")
    return parser.parse_args()


def read_preview(directory: Path) -> dict[str, bool | str]:
    reason = ""
    marker = directory / "no-preview.json"
    if marker.exists():
        content = json.loads(marker.read_text(encoding="utf-8"))
        if not isinstance(content, dict) or not isinstance(content.get("reason"), str):
            raise ValueError(f"{marker}: reason must be a non-empty string")
        reason = content["reason"].strip()
        if not reason:
            raise ValueError(f"{marker}: reason must be a non-empty string")

    has_old = not reason and (directory / "old.webp").is_file()
    has_new = not reason and (directory / "new.webp").is_file()
    return {
        "hasOld": bool(has_old),
        "hasNew": bool(has_new),
        "hasOldThumbnail": bool(has_old and (directory / "old.thumb.webp").is_file()),
        "hasNewThumbnail": bool(has_new and (directory / "new.thumb.webp").is_file()),
        "ignoredReason": reason,
    }


def build_preview_data(source: Path, config_directory: Path) -> dict[str, list]:
    if not config_directory.is_dir():
        raise ValueError(f"screenshot directory does not exist: {config_directory}")
    sections = json.loads(source.read_text(encoding="utf-8"))
    if not isinstance(sections, dict) or not sections:
        raise ValueError("configuration JSON must be an object of named sections (beta, stable, ...)")
    groups: list = []
    for section_name, section_groups in sections.items():
        if not isinstance(section_groups, list) or not section_groups:
            raise ValueError(f"section {section_name}: must be a non-empty array of groups")
        groups.extend((section_name, group) for group in section_groups)

    seen_keys: set[str] = set()
    seen_groups: set[tuple[str, str]] = set()
    for group_index, (section_name, group) in enumerate(groups, 1):
        metadata = group.get("group") if isinstance(group, dict) else None
        if not isinstance(metadata, dict):
            raise ValueError(f"group {group_index}: group must be an object")
        for field in ("key", "name"):
            value = metadata.get(field)
            if not isinstance(value, str) or not value.strip():
                raise ValueError(f"group {group_index}: group.{field} is required")
        group_key = metadata["key"].strip()
        if (section_name, group_key) in seen_groups:
            raise ValueError(f"duplicate group key in section {section_name}: {group_key}")
        seen_groups.add((section_name, group_key))
        configs = group.get("configs", [])
        if not isinstance(configs, list):
            raise ValueError(f"group {group_index}: configs must be an array")
        for config_index, config in enumerate(configs, 1):
            key = config.get("key") if isinstance(config, dict) else None
            if not isinstance(key, str) or not key.strip():
                raise ValueError(f"group {group_index}, config {config_index}: key is required")
            name = config.get("name")
            if not isinstance(name, str) or not name.strip():
                raise ValueError(f"group {group_index}, config {config_index}: name is required")
            key = key.strip()
            if key in {".", ".."} or "/" in key or "\\" in key:
                raise ValueError(f"invalid screenshot folder key: {key}")
            if key in seen_keys:
                raise ValueError(f"duplicate config key: {key}")
            seen_keys.add(key)
            config["preview"] = read_preview(config_directory / section_name / group_key.lower() / key)
    return sections


def main() -> int:
    args = parse_args()
    source = args.source.expanduser().resolve()
    output = args.output.expanduser().resolve()
    if source == output:
        print("error: output must differ from the application configuration source", file=sys.stderr)
        return 2

    temporary = output.with_name(f".{output.name}.{os.getpid()}.tmp")
    try:
        sections = build_preview_data(source, args.config_directory.expanduser().resolve())
        data = json.dumps(sections, ensure_ascii=False, indent=2) + "\n"
        temporary.write_text(data, encoding="utf-8", newline="\n")
        os.replace(temporary, output)
    except (OSError, ValueError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 1
    finally:
        temporary.unlink(missing_ok=True)

    previews = [
        config["preview"]
        for section_groups in sections.values()
        for group in section_groups
        for config in group.get("configs", [])
    ]
    ignored = sum(bool(preview["ignoredReason"]) for preview in previews)
    complete = sum(preview["hasOld"] and preview["hasNew"] for preview in previews)
    missing_thumbnails = sum(
        preview[f"has{kind}"] and not preview[f"has{kind}Thumbnail"]
        for preview in previews for kind in ("Old", "New")
    )
    print(
        f"Generated {output}: {len(previews)} configs, {complete} complete, "
        f"{len(previews) - complete - ignored} missing, {ignored} ignored, "
        f"{missing_thumbnails} missing thumbnails"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
