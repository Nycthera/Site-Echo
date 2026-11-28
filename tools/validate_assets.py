"""Check local model/texture references and generated PNG integrity before playtesting."""
from pathlib import Path
import json
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources'
json_files = list(ROOT.rglob('*.json'))
for path in json_files:
    json.loads(path.read_text())
assert json.loads((ROOT/'pack.mcmeta').read_text())['pack']['pack_format'] == 15


def asset(kind, reference, suffix):
    namespace, value = reference.split(':', 1)
    if namespace == 'siteecho':
        path = ROOT / f'assets/{namespace}/{kind}/{value}{suffix}'
        assert path.is_file(), f'Missing {path}'


for path in (ROOT/'assets/siteecho/models').rglob('*.json'):
    model = json.loads(path.read_text())
    if 'parent' in model and ':' in model['parent']:
        asset('models', model['parent'], '.json')
    for reference in model.get('textures', {}).values():
        if not reference.startswith('#'):
            asset('textures', reference, '.png')
    for element in model.get('elements', []):
        assert all(0 <= a < b <= 16 for a, b in zip(element['from'], element['to'])), path
        for face in element['faces'].values():
            reference = face['texture']
            assert reference.startswith('#') and reference[1:] in model['textures'], path

for path in (ROOT/'assets/siteecho/blockstates').glob('*.json'):
    variants = json.loads(path.read_text())['variants']
    for variant in variants.values():
        asset('models', variant['model'], '.json')
    if path.stem in ['security_console', 'echo_core']:
        assert set(variants) == {f'facing={d}' for d in ['north','east','south','west']}

png_files = list(ROOT.rglob('*.png'))
for path in png_files:
    raw = path.read_bytes()
    assert raw[:8] == b'\x89PNG\r\n\x1a\n', path
    offset = 8
    data = b''
    while offset < len(raw):
        length = struct.unpack('>I', raw[offset:offset+4])[0]
        chunk = raw[offset+4:offset+8]
        content = raw[offset+8:offset+8+length]
        crc = struct.unpack('>I', raw[offset+8+length:offset+12+length])[0]
        assert zlib.crc32(chunk+content) == crc, path
        if chunk == b'IHDR':
            width, height, depth, color, *_ = struct.unpack('>IIBBBBB', content)
            assert (width, height, depth, color) == (16,16,8,6), path
        if chunk == b'IDAT': data += content
        offset += length+12
    assert len(zlib.decompress(data)) == 16*(1+16*4), path
print(f'PASS: {len(json_files)} JSON files, {len(png_files)} textures, model references, directional variants and pack metadata.')
