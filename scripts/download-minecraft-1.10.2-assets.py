#!/usr/bin/env python3
"""Fetch Mojang's official Minecraft 1.10.2 resources into this workspace.

The Java client JAR supplies textures, models, and the default English locale;
the 1.10 asset index supplies sounds and translated locales. Downloads are
checked against Mojang's published SHA-1 hashes and sizes before installation.
"""

from __future__ import annotations

import concurrent.futures
import hashlib
import json
import shutil
import tempfile
import time
import urllib.request
import zipfile
from pathlib import Path, PurePosixPath


VERSION = "1.10.2"
MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
ASSET_BASE = "https://resources.download.minecraft.net/"
ROOT = Path(__file__).resolve().parents[1]
RESOURCE_ROOT = ROOT / "desktopRuntime" / "resources"
MC_ASSET_ROOT = RESOURCE_ROOT / "assets" / "minecraft"
LANG_INPUT = ROOT / "target_teavm_javascript" / "javascript" / "lang"


def get_json(url: str) -> dict:
    with urllib.request.urlopen(url, timeout=60) as response:
        return json.load(response)


def fetch_verified(url: str, path: Path, sha1: str, size: int) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    last_error = "unknown error"
    for attempt in range(4):
        digest = hashlib.sha1()
        written = 0
        try:
            with urllib.request.urlopen(url, timeout=120) as response, path.open("wb") as out:
                while chunk := response.read(1024 * 1024):
                    digest.update(chunk)
                    written += len(chunk)
                    out.write(chunk)
            if written == size and digest.hexdigest() == sha1:
                return
            last_error = f"size={written} (expected {size}), sha1={digest.hexdigest()} (expected {sha1})"
        except Exception as exc:  # retry intermittent CDN/network failures
            last_error = str(exc)
        path.unlink(missing_ok=True)
        if attempt < 3:
            time.sleep(1 + attempt)
    raise RuntimeError(f"Integrity check failed for {url}: {last_error}")


def merge_custom_language(official_path: Path, old_paths: list[Path]) -> None:
    """Keep Eaglercraft-only keys while letting 1.10.2 values win on overlaps."""
    official_text = official_path.read_text(encoding="utf-8-sig")
    official_keys = {
        line.split("=", 1)[0].strip()
        for line in official_text.splitlines()
        if "=" in line and not line.lstrip().startswith("#")
    }
    extras: list[str] = []
    seen: set[str] = set()
    for old_path in old_paths:
        if not old_path.is_file():
            continue
        for line in old_path.read_text(encoding="utf-8-sig").splitlines():
            if not line.strip() or line.lstrip().startswith("#") or "=" not in line:
                continue
            key = line.split("=", 1)[0].strip()
            if key not in official_keys and key not in seen:
                extras.append(line)
                seen.add(key)
    if extras:
        official_path.write_text(official_text.rstrip() + "\n" + "\n".join(extras) + "\n", encoding="utf-8")


def main() -> None:
    manifest = get_json(MANIFEST_URL)
    version_ref = next(v for v in manifest["versions"] if v["id"] == VERSION)
    with urllib.request.urlopen(version_ref["url"], timeout=60) as response:
        version_bytes = response.read()
    if hashlib.sha1(version_bytes).hexdigest() != version_ref["sha1"]:
        raise RuntimeError("Mojang's 1.10.2 version metadata failed SHA-1 verification")
    version = json.loads(version_bytes)
    client = version["downloads"]["client"]
    asset_index_ref = version["assetIndex"]
    with urllib.request.urlopen(asset_index_ref["url"], timeout=60) as response:
        raw_index = response.read()
    if hashlib.sha1(raw_index).hexdigest() != asset_index_ref["sha1"]:
        raise RuntimeError("Mojang's 1.10 asset index failed SHA-1 verification")
    asset_index = json.loads(raw_index)

    with tempfile.TemporaryDirectory(prefix="minecraft-1.10.2-assets-") as temp_name:
        temp = Path(temp_name)
        client_path = temp / "client.jar"
        fetch_verified(client["url"], client_path, client["sha1"], client["size"])

        stage = temp / "resources"
        vanilla_root = stage / "assets" / "minecraft"
        vanilla_root.mkdir(parents=True)
        with zipfile.ZipFile(client_path) as archive:
            for info in archive.infolist():
                prefix = "assets/minecraft/"
                if info.is_dir() or not info.filename.startswith(prefix):
                    continue
                relative = PurePosixPath(info.filename[len(prefix):])
                if ".." in relative.parts:
                    raise RuntimeError(f"Unsafe path in official client JAR: {info.filename}")
                target = vanilla_root.joinpath(*relative.parts)
                target.parent.mkdir(parents=True, exist_ok=True)
                with archive.open(info) as source, target.open("wb") as out:
                    shutil.copyfileobj(source, out)

        objects = asset_index["objects"]
        downloads = []
        for name, item in objects.items():
            if not name.startswith("minecraft/"):
                continue
            relative = PurePosixPath(name[len("minecraft/"):])
            if ".." in relative.parts:
                raise RuntimeError(f"Unsafe path in official asset index: {name}")
            target = vanilla_root.joinpath(*relative.parts)
            url = ASSET_BASE + item["hash"][:2] + "/" + item["hash"]
            downloads.append((url, target, item["hash"], item["size"]))

        print(f"Downloading {len(downloads)} official 1.10 assets…", flush=True)
        with concurrent.futures.ThreadPoolExecutor(max_workers=12) as pool:
            futures = [pool.submit(fetch_verified, *entry) for entry in downloads]
            for number, future in enumerate(concurrent.futures.as_completed(futures), 1):
                future.result()
                if number % 100 == 0 or number == len(futures):
                    print(f"  verified {number}/{len(futures)}", flush=True)

        # Preserve Eaglercraft's additions to each locale without retaining old
        # vanilla translations for keys that Mojang changed in 1.10.2.
        official_lang = vanilla_root / "lang"
        old_lang_roots = [MC_ASSET_ROOT / "lang", LANG_INPUT]
        official_locales = sorted(official_lang.glob("*.lang"))
        for official_file in official_locales:
            old_paths = [root / official_file.name for root in old_lang_roots]
            merge_custom_language(official_file, old_paths)

        # Install the complete 1.10.2 vanilla tree, including the new sound
        # layout. Preserve Eaglercraft-specific files where Mojang has no match.
        old_language_root = MC_ASSET_ROOT / "lang"
        if old_language_root.exists():
            shutil.rmtree(old_language_root)
        for source in vanilla_root.rglob("*"):
            if source.is_dir():
                continue
            destination = MC_ASSET_ROOT / source.relative_to(vanilla_root)
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(source, destination)

        # Remove obsolete sounds that have no 1.10 event path.
        sound_root = MC_ASSET_ROOT / "sounds"
        staged_sound_root = vanilla_root / "sounds"
        if sound_root.exists():
            shutil.rmtree(sound_root)
        shutil.copytree(staged_sound_root, sound_root)
        shutil.copy2(vanilla_root / "sounds.json", MC_ASSET_ROOT / "sounds.json")

        # Keep the language EPK inputs in step with the new asset index.
        LANG_INPUT.mkdir(parents=True, exist_ok=True)
        for old_file in LANG_INPUT.glob("*.lang"):
            old_file.unlink()
        for official_file in official_locales:
            shutil.copy2(official_file, LANG_INPUT / official_file.name)

    pack_meta_path = RESOURCE_ROOT / "pack.mcmeta"
    pack_meta = json.loads(pack_meta_path.read_text(encoding="utf-8-sig"))
    pack_meta["pack"]["pack_format"] = 2
    pack_meta_path.write_text(json.dumps(pack_meta, ensure_ascii=False, indent=4) + "\n", encoding="utf-8")
    print(f"Installed verified Minecraft {VERSION} resources into {RESOURCE_ROOT}")


if __name__ == "__main__":
    main()
