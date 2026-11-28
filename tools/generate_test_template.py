"""Write an empty vanilla structure template for the dedicated Forge GameTests."""
from pathlib import Path
import gzip
import struct


def text(value):
    raw=value.encode()
    return struct.pack('>H',len(raw))+raw


def named(kind, name, payload):
    return bytes([kind])+text(name)+payload


root=b'\x0a\x00\x00'
root+=named(3,'DataVersion',struct.pack('>i',3465))
root+=named(9,'size',b'\x03'+struct.pack('>iiii',3,32,8,34))
root+=named(9,'palette',b'\x0a'+struct.pack('>i',1)+named(8,'Name',text('minecraft:air'))+b'\x00')
root+=named(9,'blocks',b'\x0a'+struct.pack('>i',0))
root+=named(9,'entities',b'\x0a'+struct.pack('>i',0))+b'\x00'
path=Path(__file__).resolve().parents[1]/'src/main/resources/data/siteecho/structures/empty.nbt'
path.parent.mkdir(parents=True,exist_ok=True)
path.write_bytes(gzip.compress(root,mtime=0))
