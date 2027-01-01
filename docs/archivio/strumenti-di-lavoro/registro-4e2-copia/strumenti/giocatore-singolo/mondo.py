"""mondo.py <level.dat del server> <level.dat nuovo> <nome>: lo stesso mondo piatto, con i comandi e in creativa."""
import gzip, struct, sys
src, dst, name = sys.argv[1:4]
b = gzip.decompress(open(src, 'rb').read())
def put(tag, key, size, value):
    global b
    k = bytes([tag]) + struct.pack('>H', len(key)) + key.encode()
    assert b.count(k) == 1, (key, b.count(k))
    i = b.index(k) + len(k)
    b = b[:i] + value + b[i + size:]
put(1, 'allowCommands', 1, b'\x01')
put(3, 'GameType', 4, struct.pack('>i', 1))
k = b'\x08' + struct.pack('>H', 9) + b'LevelName'
i = b.index(k) + len(k)
n = struct.unpack('>H', b[i:i + 2])[0]
b = b[:i] + struct.pack('>H', len(name)) + name.encode() + b[i + 2 + n:]
open(dst, 'wb').write(gzip.compress(b))
print('ok', len(b))
