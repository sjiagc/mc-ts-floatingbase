"""Draws the 16x16 Floating Base item icon: the cat bus's face as seen from the front of the model, with pink-lined
ears, a striped forehead, pale slit-pupil eyes, a pink nose, a cream muzzle and the big toothy grin.

Run from the project root:  python tools/catbus/gen_fb_icon.py
Writes src/main/resources/assets/ts/textures/item/fb.png
"""
import os
import struct
import zlib

# Colours match tools/catbus/gen_catbus.py.
PALETTE = {
    ".": (0, 0, 0, 0),
    "O": (92, 52, 22, 255),     # outline (dark brown)
    "Y": (240, 176, 56, 255),   # yellow fur
    "y": (214, 148, 40, 255),   # yellow shade
    "B": (124, 74, 34, 255),    # brown fur
    "b": (92, 52, 22, 255),     # brown stripe
    "P": (232, 132, 132, 255),  # inner ear / nose pink
    "E": (250, 244, 204, 255),  # eye
    "K": (34, 30, 28, 255),     # black
    "C": (248, 232, 196, 255),  # cream muzzle
    "W": (246, 246, 240, 255),  # teeth
    "T": (200, 100, 104, 255),  # gaps between the teeth
}

ICON = [
    ".O............O.",
    "OPO..........OPO",
    "OPPOOOOOOOOOOPPO",
    "OPPYbBbBBbBbYPPO",
    "OYYYYBBBBBBYYYYO",
    "OYKKKYYBBYYKKKYO",
    "OKEKEKYBBYKEKEKO",
    "OKEKEKYYYYKEKEKO",
    "OYKKKYYYYYYKKKYO",
    "OYYYYYCPPCYYYYYO",
    "OKKCCCCCCCCCCKKO",
    "OYKKKKKKKKKKKKYO",
    "OyKWWTWWWWTWWKyO",
    "OyCKWWTWWTWWKCyO",
    "OyCCKKKKKKKKCCyO",
    ".OOOOOOOOOOOOOO.",
]

assert len(ICON) == 16 and all(len(row) == 16 for row in ICON)
assert all(row == row[::-1] for row in ICON), "the face should be symmetric"


def write_png(path, rows):
    h, w = len(rows), len(rows[0])
    raw = b"".join(b"\x00" + bytes(c for ch in row for c in PALETTE[ch]) for row in rows)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)


ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
write_png(os.path.join(ROOT, "src/main/resources/assets/ts/textures/item/fb.png"), ICON)
print("wrote fb.png")
