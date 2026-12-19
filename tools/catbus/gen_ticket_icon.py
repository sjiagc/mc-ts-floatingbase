"""Draws the 16x16 FB Ticket item icon: a yellow cat-bus ticket with a small cat face and a torn-off stub.

Run from the project root:  python tools/catbus/gen_ticket_icon.py
Writes src/main/resources/assets/ts/textures/item/fb_ticket.png
"""
import os
import struct
import zlib

W = H = 16
CLEAR = (0, 0, 0, 0)
OUTLINE = (92, 52, 22, 255)
YELLOW = (240, 176, 56, 255)
YELLOW_LIGHT = (250, 206, 96, 255)
STUB = (248, 232, 196, 255)
BROWN = (124, 74, 34, 255)
BLACK = (34, 30, 28, 255)
WHITE = (246, 246, 240, 255)
PINK = (232, 132, 132, 255)

img = [[CLEAR] * W for _ in range(H)]

# Ticket body: rows 3..12, columns 1..14, with a half-round notch in the middle of each short end.
for y in range(3, 13):
    for x in range(1, 15):
        img[y][x] = YELLOW if x < 11 else STUB
for y in (7, 8):
    img[y][1] = CLEAR
    img[y][14] = CLEAR
# Outline
for y in range(3, 13):
    for x in range(1, 15):
        if img[y][x] == CLEAR:
            continue
        edge = y in (3, 12) or x in (1, 14) or any(
            not (0 <= y + dy < H and 0 <= x + dx < W) or img[y + dy][x + dx] == CLEAR
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if edge:
            img[y][x] = OUTLINE
# Highlight along the top
for x in range(2, 11):
    img[4][x] = YELLOW_LIGHT
# Perforation between the ticket and the stub
for y in range(4, 12, 2):
    img[y][11] = OUTLINE
# Tabby stripes on the stub
for y in range(4, 12):
    for x in (12, 13):
        if (y + x) % 3 == 0:
            img[y][x] = BROWN
# Cat face: eyes, nose, grin
for x, y in ((4, 6), (8, 6)):
    img[y][x] = BLACK
    img[y + 1][x] = BLACK
img[8][6] = PINK
for x in range(4, 9):
    img[10][x] = BLACK
for x in range(5, 8):
    img[9][x] = WHITE
img[9][4] = BLACK
img[9][8] = BLACK


def write_png(path, rows):
    raw = b"".join(b"\x00" + bytes(c for px in row for c in px) for row in rows)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", W, H, 8, 6, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)


ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
write_png(os.path.join(ROOT, "src/main/resources/assets/ts/textures/item/fb_ticket.png"), img)
print("wrote fb_ticket.png")
