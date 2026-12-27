"""Generates the 16x16 FB Sight icon: a round scope in the recipe's materials, with two copper posts like a cat's ears, a
gold ring, a diamond lens with a crosshair, and an iron foot with redstone in the middle.

Run from the project root:  python tools/catbus/gen_sight_icon.py
Writes:
  src/main/resources/assets/ts/textures/item/fb_sight.png
"""
import os
import struct
import zlib

PALETTE = {
    ".": (0, 0, 0, 0),
    "O": (58, 42, 30, 255),     # outline
    "C": (224, 122, 88, 255),   # copper
    "c": (166, 82, 56, 255),
    "I": (216, 216, 216, 255),  # iron
    "i": (150, 150, 150, 255),
    "G": (250, 214, 74, 255),   # gold
    "g": (214, 148, 40, 255),
    "D": (110, 236, 224, 255),  # diamond
    "d": (62, 186, 182, 255),
    "W": (226, 255, 252, 255),  # shine
    "K": (36, 60, 66, 255),     # crosshair
    "R": (214, 32, 18, 255),    # redstone
    "r": (146, 16, 8, 255),
}
ICON = [
    "..OO.......OO...",
    ".OCCO.....OCCO..",
    ".OCcOOOOOOOCcO..",
    ".OCcGGGGGGGCcO..",
    ".OOGGDDKDDGGOO..",
    ".OGGWDDKDDDGGO..",
    ".OGWDDDDDDDDgO..",
    ".OGDDDDDDDDDgO..",
    ".OGKKDDKDDKKgO..",
    ".OGDDDDDDDDDgO..",
    ".OGDDDDDDDddgO..",
    ".OGgDDDKDddggO..",
    "..OggddKddggO...",
    "...OOgggggOO....",
    "...OIIRRrIiO....",
    "...OOOOOOOOO....",
]
assert len(ICON) == 16 and all(len(row) == 16 for row in ICON)

raw = b"".join(b"\x00" + bytes(c for ch in row for c in PALETTE[ch]) for row in ICON)


def chunk(kind, data):
    return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)


ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
with open(os.path.join(ROOT, "src/main/resources/assets/ts/textures/item/fb_sight.png"), "wb") as f:
    f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0))
            + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
print("wrote fb_sight.png")
