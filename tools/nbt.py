"""Legge e scrive un file NBT, la forma in cui Minecraft salva i dati di un mondo. Lo usano gli strumenti che preparano
un file per il gioco, o guardano quello che il gioco ha scritto. Solo libreria standard di Python 3.

Un tag e' una coppia (tipo, valore). Il valore e' un numero per i tipi di NUMBERS, un testo per STRING, una tupla di
interi per i tipi di ARRAYS, la coppia (tipo delle voci, [valori]) per LIST e un dizionario {nome: tag} per COMPOUND:
due tag si confrontano con ==, e l'ordine delle voci di un compound non conta. I testi sono UTF-8; il gioco ne usa una
forma sua, diversa solo per il carattere nullo e per quelli oltre U+FFFF.
"""
import gzip
import struct
import zlib

BYTE, SHORT, INT, LONG, FLOAT, DOUBLE = 1, 2, 3, 4, 5, 6
BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = 7, 8, 9, 10, 11, 12
NUMBERS = {BYTE: "b", SHORT: "h", INT: "i", LONG: "q", FLOAT: "f", DOUBLE: "d"}
ARRAYS = {BYTE_ARRAY: "b", INT_ARRAY: "i", LONG_ARRAY: "q"}


class Reader:
    """Legge i tag uno dopo l'altro da una sequenza di byte non compressa."""

    def __init__(self, data):
        self.data, self.at = data, 0

    def take(self, form):
        values = struct.unpack_from(">" + form, self.data, self.at)
        self.at += struct.calcsize(">" + form)
        return values

    def text(self):
        n = self.take("H")[0]
        self.at += n
        return self.data[self.at - n:self.at].decode("utf-8")

    def value(self, kind):
        if kind in NUMBERS:
            return self.take(NUMBERS[kind])[0]
        if kind == STRING:
            return self.text()
        if kind in ARRAYS:
            return self.take(f"{self.take('i')[0]}{ARRAYS[kind]}")
        if kind == LIST:
            entries, n = self.take("bi")
            return entries, [self.value(entries) for _ in range(n)]
        if kind == COMPOUND:
            children = {}
            while (child := self.take("b")[0]) != 0:
                name = self.text()
                children[name] = (child, self.value(child))
            return children
        raise ValueError(f"tipo di tag sconosciuto: {kind}")


def read(path):
    """Il compound radice di un file, compresso con gzip o no: il suo dizionario {nome: tag}. ValueError se il contenuto
    non e' NBT."""
    with open(path, "rb") as f:
        data = f.read()
    try:
        reader = Reader(gzip.decompress(data) if data[:2] == b"\x1f\x8b" else data)
        if reader.take("b")[0] != COMPOUND:
            raise ValueError("la radice non e' un compound")
        reader.text()
        return reader.value(COMPOUND)
    except (EOFError, OSError, ValueError, struct.error, zlib.error) as problem:
        raise ValueError(f"{path} non si legge come NBT: {problem}") from problem


def _text(value):
    data = value.encode("utf-8")
    return struct.pack(">H", len(data)) + data


def _bytes(kind, value):
    if kind in NUMBERS:
        return struct.pack(">" + NUMBERS[kind], value)
    if kind == STRING:
        return _text(value)
    if kind in ARRAYS:
        return struct.pack(f">i{len(value)}{ARRAYS[kind]}", len(value), *value)
    if kind == LIST:
        entries, values = value
        return struct.pack(">bi", entries, len(values)) + b"".join(_bytes(entries, v) for v in values)
    if kind == COMPOUND:
        return b"".join(struct.pack("b", k) + _text(name) + _bytes(k, v) for name, (k, v) in value.items()) + b"\0"
    raise ValueError(f"tipo di tag sconosciuto: {kind}")


def write(path, root):
    """Scrive il compound radice (il suo dizionario), compresso con gzip; senza l'ora, cosi' due scritture dello stesso
    compound danno gli stessi byte."""
    with open(path, "wb") as f:
        f.write(gzip.compress(struct.pack("b", COMPOUND) + _text("") + _bytes(COMPOUND, root), mtime=0))
