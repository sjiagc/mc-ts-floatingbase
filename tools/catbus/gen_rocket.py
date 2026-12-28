"""Generates the FB Rocket, shaped like a cat's paw: the flying entity's texture PNG and Java model class, the 16x16 item icon,
and the crosshair shown while aiming.

The rocket is a cat's front paw flying toes first: four toes, pink pads underneath, a striped leg behind, and a rocket
nozzle and three fins at the back. The model is 21 px long; FbRocketRenderer scales it to 1 block. Every part is an axis-aligned box in model pixels (16 per block), centred on the
origin; y grows downwards and the toes face -z.

Run from the project root:  python tools/catbus/gen_rocket.py
Writes:
  src/main/resources/assets/ts/textures/entity/fb/fb_rocket.png
  src/main/resources/assets/ts/textures/item/fb_rocket.png
  src/main/resources/assets/ts/textures/gui/sprites/hud/aim_crosshair.png
  src/main/java/ts/mc/fb/client/render/FbRocketModel.java
"""
import os
import random
import struct
import zlib

TEX = 64

# Colours match tools/catbus/gen_catbus.py.
YELLOW = (240, 176, 56)
YELLOW_DARK = (214, 148, 40)
BROWN = (124, 74, 34)
BROWN_DARK = (92, 52, 22)
PINK = (232, 132, 132)
DARK = (58, 56, 54)
# Green like the copper torch's flame, to match the trail (see FbRocketEntity)
FLAME = (105, 178, 110)
FLAME_LIGHT = (153, 235, 153)

# ---- Parts: (name, x0, y0, z0, x1, y1, z1, style) -------------------------------------------------------------
PARTS = [
    ("palm", -5, -3, -7, 5, 3, 1, "fur"),
    ("knuckles", -4, -4, -6, 4, -3, 1, "fur"),
    # Four toes, the middle two longer, with a gap between them
    ("toe_0", -5.5, -2, -9, -3.5, 3, -7, "toe"),
    ("toe_1", -3.5, -2, -10, -0.5, 3, -7, "toe"),
    ("toe_2", 0.5, -2, -10, 3.5, 3, -7, "toe"),
    ("toe_3", 3.5, -2, -9, 5.5, 3, -7, "toe"),
    # Pads, 1 px proud of the underside: one under each toe, and the big one in two steps
    ("bean_0", -5.5, 3, -8, -3.5, 4, -6, "pink"),
    ("bean_1", -3, 3, -9.5, -1, 4, -7.5, "pink"),
    ("bean_2", 1, 3, -9.5, 3, 4, -7.5, "pink"),
    ("bean_3", 3.5, 3, -8, 5.5, 4, -6, "pink"),
    ("pad_front", -2, 3, -5, 2, 4, -4, "pink"),
    ("pad_back", -3, 3, -4, 3, 4, -1, "pink"),
    ("leg", -4, -3, 1, 4, 3, 9, "leg"),
    ("nozzle", -3, -2, 9, 3, 2, 11, "nozzle"),
    ("fin_l", -7, -0.5, 5, -4, 0.5, 10, "brown"),
    ("fin_r", 4, -0.5, 5, 7, 0.5, 10, "brown"),
    ("fin_top", -0.5, -6, 5, 0.5, -3, 10, "brown"),
]

ICON_PALETTE = {
    ".": (0, 0, 0, 0),
    "O": BROWN_DARK + (255,),
    "Y": YELLOW + (255,),
    "y": YELLOW_DARK + (255,),
    "B": BROWN + (255,),
    "P": PINK + (255,),
    "F": FLAME_LIGHT + (255,),
    "R": FLAME + (255,),
}
# The paw from its pad side, toes up, with the rocket's flame below the leg.
ICON = [
    "....OO....OO....",
    "...OYYO..OYYO...",
    ".OOOPPO..OPPOOO.",
    "OYYOPPOOOOPPOYYO",
    "OPPOYYYYYYYYOPPO",
    "OPPYYYYYYYYYYPPO",
    "OYYYYYPPPPYYYYYO",
    ".OYYYPPPPPPYYYO.",
    ".OYYPPPPPPPPYYO.",
    ".OyYPPPYYPPPYyO.",
    "..OyYYYYYYYYyO..",
    "...OBBBBBBBBO...",
    "...OYYYYYYYYO...",
    "....OBBBBBBO....",
    ".....RFFFFR.....",
    "......RFFR......",
]
assert len(ICON) == 16 and all(len(row) == 16 for row in ICON)
assert all(row == row[::-1] for row in ICON), "the paw should be symmetric"

# ---- Texture ----------------------------------------------------------------------------------------------------
pixels = [[(0, 0, 0, 0)] * TEX for _ in range(TEX)]
rng = random.Random(1234)


def fill(x0, y0, w, h, colour, noise=6):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            d = rng.randint(-noise, noise)
            pixels[y][x] = tuple(max(0, min(255, c + d)) for c in colour) + (255,)


SOLID = {"fur": YELLOW, "toe": YELLOW, "pink": PINK, "leg": YELLOW, "nozzle": DARK, "brown": BROWN}


def paint(style, u, v, w, h, d):
    """Paints one box in vanilla's unwrap. On the top and bottom faces the front (-z) is the last row; on the -x side
    it's the last column, and on the +x side the first."""
    top, bottom = (u + d, v, w, d), (u + d + w, v, w, d)
    left, front = (u, v + d, d, h), (u + d, v + d, w, h)
    right, back = (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h)
    for face in (top, bottom, left, front, right, back):
        fill(*face, SOLID[style])
    if style == "toe":
        # The pad wraps round the tip.
        fill(front[0], front[1] + h - 2, w, 2, PINK)
    elif style == "leg":
        # Tabby rings round the leg, on both sides, the top and the bottom
        for z in (1, 4):
            for x, y, fw, _ in (top, bottom):
                fill(x, y + d - z - 2, fw, 2, BROWN)
            fill(left[0] + d - z - 2, left[1], 2, h, BROWN)
            fill(right[0] + z, right[1], 2, h, BROWN)
    elif style == "nozzle":
        x, y, fw, fh = back
        fill(x + 1, y + 1, fw - 2, fh - 2, FLAME)
        fill(x + 2, y + 1, fw - 4, fh - 2, FLAME_LIGHT)


# UV packing (vanilla box unwrap: width 2 * (d + w), height d + h), tallest first
boxes = []
for name, x0, y0, z0, x1, y1, z1, style in PARTS:
    w, h, d = int(x1 - x0), int(y1 - y0), int(z1 - z0)
    assert (w, h, d) == (x1 - x0, y1 - y0, z1 - z0) and min(w, h, d) > 0, name
    boxes.append([name, (x0, y0, z0), (w, h, d), style, None])
cx = cy = row_h = 0
for box in sorted(boxes, key=lambda b: -(b[2][1] + b[2][2])):
    w, h, d = box[2]
    if cx + 2 * (d + w) > TEX:
        cx, cy, row_h = 0, cy + row_h, 0
    box[4] = (cx, cy)
    assert cy + d + h <= TEX, "texture too small"
    paint(box[3], cx, cy, w, h, d)
    cx += 2 * (d + w)
    row_h = max(row_h, d + h)


# ---- Output -------------------------------------------------------------------------------------------------------
def write_png(path, rows):
    h, w = len(rows), len(rows[0])
    raw = b"".join(b"\x00" + bytes(c for px in row for c in px) for row in rows)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)


ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
write_png(os.path.join(ROOT, "src/main/resources/assets/ts/textures/entity/fb/fb_rocket.png"), pixels)
write_png(os.path.join(ROOT, "src/main/resources/assets/ts/textures/item/fb_rocket.png"),
          [[ICON_PALETTE[ch] for ch in row] for row in ICON])


# ---- Aiming crosshair: a ring with four ticks across it and a dot in the middle ---------------------------------
def aim_pixel(x, y):
    dx, dy = abs(x - 10), abs(y - 10)
    ring = 6.5 <= (dx * dx + dy * dy) ** 0.5 < 7.5
    tick = min(dx, dy) == 0 and 4 <= max(dx, dy) <= 10
    return (255, 255, 255, 255) if ring or tick or dx == dy == 0 else (0, 0, 0, 0)


AIM_DIR = os.path.join(ROOT, "src/main/resources/assets/ts/textures/gui/sprites/hud")
os.makedirs(AIM_DIR, exist_ok=True)
write_png(os.path.join(AIM_DIR, "aim_crosshair.png"), [[aim_pixel(x, y) for x in range(21)] for y in range(21)])

lines = ['        root.addOrReplaceChild("%s", CubeListBuilder.create().texOffs(%d, %d)'
         '.addBox(%.1fF, %.1fF, %.1fF, %.1fF, %.1fF, %.1fF), PartPose.ZERO);' % ((name,) + uv + pos + size)
         for name, pos, size, _, uv in boxes]

JAVA = '''package ts.mc.fb.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import ts.mc.fb.FloatingBase;

/**
 * The FB Rocket: a cat's paw flying toes first (-z), pads underneath, with a nozzle and fins behind the leg. Centred
 * on the origin.
 *
 * GENERATED by tools/catbus/gen_rocket.py together with assets/ts/textures/entity/fb/fb_rocket.png. Edit the
 * script and re-run it instead of editing this file.
 */
public class FbRocketModel extends EntityModel<FbRocketRenderState> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "rocket"), "main");

    public FbRocketModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
%s
        return LayerDefinition.create(mesh, %d, %d);
    }
}
''' % ("\n".join(lines), TEX, TEX)

with open(os.path.join(ROOT, "src/main/java/ts/mc/fb/client/render/FbRocketModel.java"), "w", encoding="utf-8", newline="\n") as f:
    f.write(JAVA)
print("parts: %d, texture rows used: %d of %d" % (len(boxes), cy + row_h, TEX))
