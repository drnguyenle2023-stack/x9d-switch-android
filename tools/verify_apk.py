#!/usr/bin/env python3
"""Fail closed if the APK is corrupt, lacks native ARM64 code, or embeds user keys/game images."""
import argparse
import hashlib
import json
import struct
import zipfile
from pathlib import Path

def inspect_apk(path):
    with zipfile.ZipFile(path) as archive:
        bad = archive.testzip()
        if bad:
            raise ValueError(f"Corrupt ZIP member: {bad}")
        names = archive.namelist()
        if "AndroidManifest.xml" not in names or "classes.dex" not in names:
            raise ValueError("Missing Android manifest or primary DEX")
        libraries = [n for n in names if n.startswith("lib/") and n.endswith(".so")]
        if not libraries:
            raise ValueError("APK has no native libraries")
        if not any(n.endswith("/libyuzu-android.so") for n in libraries):
            raise ValueError("Missing emulator native library libyuzu-android.so")
        for name in names:
            p = Path(name.lower())
            if p.name in {"prod.keys", "title.keys", "console.keys"} or p.suffix in {".nsp", ".xci", ".nca"}:
                raise ValueError(f"Forbidden user data: {name}")
        for name in libraries:
            if not name.startswith("lib/arm64-v8a/"):
                raise ValueError(f"Unexpected ABI: {name}")
            header = archive.read(name)[:20]
            if len(header) < 20 or header[:6] != b"\x7fELF\x02\x01" or struct.unpack_from("<H", header, 18)[0] != 183:
                raise ValueError(f"Not an AArch64 ELF64 library: {name}")
    return {"apk": path.name, "bytes": path.stat().st_size,
            "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
            "abi": "arm64-v8a", "native_libraries": libraries,
            "device_tested": False}

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("apks", nargs="+", type=Path)
    args = parser.parse_args()
    print(json.dumps([inspect_apk(p) for p in args.apks], indent=2))
