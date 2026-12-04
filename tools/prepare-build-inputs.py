#!/usr/bin/env python3
"""Restore unchanged build inputs from an explicitly supplied CMFA APK."""
from pathlib import Path
import hashlib
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
ENTRIES = {
    'lib/arm64-v8a/libclash.so': ('core/src/main/jniLibs/arm64-v8a/libclash.so', 'c6e2bfa88f1cf68b2d2074a57c86d337483f901b5a4d45dbceb33a888442a3b2'),
    'lib/arm64-v8a/libbridge.so': ('core/src/main/jniLibs/arm64-v8a/libbridge.so', '1fe04bdfd77a6d9ee290c8f1d035b9b6cda2378ff9b82c40cd0710f1f8371d14'),
    'assets/ASN.mmdb': ('app/src/main/assets/ASN.mmdb', '3f729dfdbca46d6bc83fe084e15e335cef702b46f9d9afb8feaede36180959f4'),
    'assets/geoip.metadb': ('app/src/main/assets/geoip.metadb', '1772d37f4f541f86de198ba9e51131dcb223cf4dec7a2a967d636f827ff150d6'),
    'assets/geosite.dat': ('app/src/main/assets/geosite.dat', 'da712b401ea6f4fdb45983e7a3458332decb85c244307b443df3e11feb4af366'),
    'assets/BundleMRS.7z': ('app/src/main/assets/BundleMRS.7z', '684bd6210e1eab5f20d50fec8f719fc5b2ff39203dc6f48ca8d7c38c113fa213'),
}
if len(sys.argv) != 2:
    raise SystemExit('Usage: python3 tools/prepare-build-inputs.py original.apk')
prepared = []
with zipfile.ZipFile(Path(sys.argv[1]).expanduser()) as apk:
    for entry, (relative, expected) in ENTRIES.items():
        info = apk.getinfo(entry)
        if info.file_size > 150 * 1024 * 1024:
            raise SystemExit('Unexpected input size: ' + entry)
        data = apk.read(info)
        if hashlib.sha256(data).hexdigest() != expected:
            raise SystemExit('Input hash mismatch: ' + entry)
        target = ROOT / relative
        if target.is_symlink():
            raise SystemExit('Refusing symlink: ' + relative)
        if target.exists() and hashlib.sha256(target.read_bytes()).hexdigest() != expected:
            raise SystemExit('Refusing to overwrite different file: ' + relative)
        prepared.append((target, data))
for target, data in prepared:
    if not target.exists():
        target.parent.mkdir(parents=True, exist_ok=True)
        with target.open('xb') as f:
            f.write(data)
print('Verified six unchanged runtime/geodata inputs.')
