"""Generates the floating base's cat-bus model: the texture PNG and the Java model class.

Every part is an axis-aligned box in model pixels (16 per block). Model space follows vanilla entity models:
y grows downwards with the ground at y = 24, and the front of the bus faces -z.

Run from the project root:  python tools/catbus/gen_catbus.py
Writes:
  src/main/resources/assets/floatingbase/textures/entity/base/catbus.png
  src/main/java/ts/mc/fb/client/render/FbModel.java
"""
import os
import random
import struct
import zlib

TEX_W, TEX_H = 512, 512

# ---- Colours ----------------------------------------------------------------------------------------------------
YELLOW = (240, 176, 56)
YELLOW_DARK = (214, 148, 40)
BROWN = (124, 74, 34)
BROWN_DARK = (92, 52, 22)
CREAM = (248, 232, 196)
WHITE = (246, 246, 240)
BLACK = (34, 30, 28)
PINK = (232, 132, 132)
PINK_DARK = (200, 100, 104)
DARK = (58, 56, 54)
FLOOR = (104, 84, 64)
SEAT = (232, 220, 192)
EYE = (250, 244, 204)
CARPET = (176, 42, 46)
CARPET_DARK = (140, 30, 34)

# ---- Parts: (name, x0, y0, z0, x1, y1, z1, style) -------------------------------------------------------------
# Footprint is x, z in [-36, 36] (4.5 blocks). The body is x [-30, 30], z [-32, 34]; the face sits in front of it.
PARTS = [
    # Chassis, floors and roof
    ("chassis", -26, 20, -30, 26, 23, 30, "dark"),
    ("floor_lower", -30, 16, -32, 30, 20, 34, "floor"),
    ("floor_upper", -30, -20, -32, 30, -16, 34, "floor"),
    ("roof", -30, -52, -32, 30, -48, 34, "roof"),
    # Paws at the four corners
    ("paw_fl", -36, 16, -36, -26, 24, -26, "paw"),
    ("paw_fr", 26, 16, -36, 36, 24, -26, "paw"),
    ("paw_bl", -36, 16, 26, -26, 24, 36, "paw"),
    ("paw_br", 26, 16, 26, 36, 24, 36, "paw"),
    # Lower deck sides: sill, top beam and slim pillars, open windows between
    ("lsill_l", -30, 4, -32, -28, 16, 34, "side"),
    ("lsill_r", 28, 4, -32, 30, 16, 34, "side"),
    ("lbeam_l", -30, -16, -32, -28, -12, 34, "side"),
    ("lbeam_r", 28, -16, -32, 30, -12, 34, "side"),
    ("lpil_lf", -30, -12, -32, -28, 4, -30, "yellow"),
    ("lpil_lm", -30, -12, -1, -28, 4, 1, "yellow"),
    ("lpil_lb", -30, -12, 32, -28, 4, 34, "yellow"),
    ("lpil_rf", 28, -12, -32, 30, 4, -30, "yellow"),
    ("lpil_rm", 28, -12, -1, 30, 4, 1, "yellow"),
    ("lpil_rb", 28, -12, 32, 30, 4, 34, "yellow"),
    ("lback", -28, -16, 32, 28, 16, 34, "back"),
    # Upper deck: thin rails and posts all round so players can see out
    ("usill_l", -30, -24, -32, -28, -20, 34, "side"),
    ("usill_r", 28, -24, -32, 30, -20, 34, "side"),
    ("ubeam_l", -30, -48, -32, -28, -46, 34, "side"),
    ("ubeam_r", 28, -48, -32, 30, -46, 34, "side"),
    ("upil_lf", -30, -46, -34, -28, -24, -32, "yellow"),
    ("upil_lm", -30, -46, -1, -28, -24, 1, "yellow"),
    ("upil_lb", -30, -46, 32, -28, -24, 34, "yellow"),
    ("upil_rf", 28, -46, -34, 30, -24, -32, "yellow"),
    ("upil_rm", 28, -46, -1, 30, -24, 1, "yellow"),
    ("upil_rb", 28, -46, 32, 30, -24, 34, "yellow"),
    ("uback_sill", -28, -24, 32, 28, -20, 34, "back"),
    ("uback_beam", -28, -48, 32, 28, -46, 34, "side"),
    ("ufront_sill", -28, -22, -34, 28, -20, -32, "yellow"),
    ("ufront_beam", -30, -48, -34, 30, -46, -32, "forehead"),
    # Face on the lower deck front: eyes, nose and grin; two small ears standing on top of it
    ("face_lower", -30, -16, -34, 30, 16, -32, "face_lower"),
    ("eye_l", -21, -13, -36, -11, -3, -34, "eye"),
    ("eye_r", 11, -13, -36, 21, -3, -34, "eye"),
    ("nose", -2, -2, -36, 2, 1, -34, "pink"),
    ("ear_l", -24, -22, -36, -16, -16, -32, "ear"),
    ("ear_r", 16, -22, -36, 24, -16, -32, "ear"),
    # Short tail sticking out of the back
    ("tail", -3, -12, 34, 3, -6, 40, "tail"),
    # Upper deck: driver's seat with steering wheel, then a 2 x 2 square of seats
    ("seat_d", -5, -26, -25, 5, -20, -17, "seat"),
    ("back_d", -5, -34, -17, 5, -26, -15, "seat"),
    ("wheel", -4, -32, -29, 4, -30, -27, "black"),
    ("column", -1, -30, -30, 1, -20, -28, "black"),
]
# Passenger seats sit next to the side windows (centres 20 px = 1.25 blocks from the middle).
# The front pair sits just behind the driver, the back pair near the rear wall.
for name, cx, cz in (("a_l", -20, -12), ("a_r", 20, -12), ("b_l", -20, 22), ("b_r", 20, 22)):
    PARTS.append(("seat_" + name, cx - 4, -26, cz - 4, cx + 4, -20, cz + 4, "seat"))
    PARTS.append(("back_" + name, cx - 4, -34, cz + 4, cx + 4, -26, cz + 6, "seat"))
# Lower deck: a carpet under each mob spot towards the corners (centres 16 px to the side, 18 px forward or back),
# longer than wide because the mobs face forwards or backwards. 1 px on the floor.
for name, cx, cz in (("fl", -16, -18), ("fr", 16, -18), ("bl", -16, 18), ("br", 16, 18)):
    PARTS.append(("carpet_" + name, cx - 7, 15, cz - 10, cx + 7, 16, cz + 10, "carpet"))


# ---- Texture painting -----------------------------------------------------------------------------------------
pixels = [[(0, 0, 0, 0)] * TEX_W for _ in range(TEX_H)]
rng = random.Random(1234)


def put(x, y, colour):
    if 0 <= x < TEX_W and 0 <= y < TEX_H:
        pixels[y][x] = (colour[0], colour[1], colour[2], 255)


def noisy(colour, amount=8):
    d = rng.randint(-amount, amount)
    return tuple(max(0, min(255, c + d)) for c in colour)


def fill(x0, y0, w, h, colour, noise=True):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            put(x, y, noisy(colour) if noise else colour)


def stripes(x0, y0, w, h, base, stripe, period=6, width=2):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            put(x, y, noisy(stripe if (x - x0) % period < width else base))


def ellipse(x0, y0, w, h, cx, cy, rx, ry, colour):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            dx = (x - x0 + 0.5 - cx) / rx
            dy = (y - y0 + 0.5 - cy) / ry
            if dx * dx + dy * dy <= 1.0:
                put(x, y, noisy(colour, 4))


def paint_face_lower(x0, y0, w, h):
    """Front of the lower deck: striped forehead, cream muzzle, big toothy grin, whiskers.
    The eyes and nose are separate boxes in front of this panel (see PARTS)."""
    fill(x0, y0, w, h, YELLOW)
    stripes(x0, y0, w, max(3, h // 9), BROWN, BROWN_DARK, 4, 1)
    cx = w / 2
    ellipse(x0, y0, w, h, cx, h * 0.74, w * 0.36, h * 0.27, CREAM)
    # Grin: a wide white crescent with a dark outline and tooth lines, in the lower part of the face
    top = h * 0.56
    for y in range(h):
        for x in range(w):
            dx = (x + 0.5 - cx) / (w * 0.32)
            dy = (y + 0.5 - top) / (h * 0.36)
            inside = abs(dx) <= 1 and y + 0.5 >= top and (dx * dx + dy * dy) <= 1
            if inside:
                edge = (dx * dx + dy * dy) > 0.78 or (y + 0.5 < top + 1.2) or abs(dx) > 0.95
                tooth_gap = (x % 5 == 0) or (abs(y + 0.5 - (top + h * 0.17)) < 0.6)
                put(x0 + x, y0 + y, BLACK if edge else (PINK_DARK if tooth_gap else WHITE))
    # Whiskers: three dark lines on each side of the muzzle
    for i, yy in enumerate((0.60, 0.69, 0.78)):
        y = int(h * yy)
        for x in range(2, int(w * 0.16)):
            dy = (i - 1) * (1 if x < w * 0.08 else 0)
            put(x0 + x, y0 + y + dy, BLACK)
            put(x0 + w - 1 - x, y0 + y + dy, BLACK)


def paint_eye(x0, y0, w, h):
    fill(x0, y0, w, h, EYE)
    for y in range(h):
        for x in range(w):
            if x in (0, w - 1) or y in (0, h - 1):
                put(x0 + x, y0 + y, BLACK)
    ellipse(x0, y0, w, h, w / 2, h / 2, max(1.2, w * 0.14), h * 0.38, BLACK)


def paint_paw(x0, y0, w, h):
    fill(x0, y0, w, h, YELLOW)
    ellipse(x0, y0, w, h, w / 2, h * 0.68, w * 0.26, h * 0.22, PINK)
    for fx in (0.22, 0.5, 0.78):
        ellipse(x0, y0, w, h, w * fx, h * 0.28, max(1.0, w * 0.10), max(1.0, h * 0.13), PINK)


def paint_ear(x0, y0, w, h):
    fill(x0, y0, w, h, YELLOW)
    for y in range(h):
        half = (y + 1) * (w * 0.35) / h
        for x in range(w):
            if abs(x + 0.5 - w / 2) <= half:
                put(x0 + x, y0 + y, noisy(PINK, 4))


# Which face pattern to use for a box style. "front" is the -z face (the bus's front); "other" is every other face.
def style_painters(style):
    solid = {
        "yellow": YELLOW, "dark": DARK, "floor": FLOOR, "seat": SEAT, "black": BLACK, "pink": PINK,
    }
    if style in solid:
        colour = solid[style]
        return (lambda x, y, w, h: fill(x, y, w, h, colour)), (lambda x, y, w, h: fill(x, y, w, h, colour))
    tabby = lambda x, y, w, h: stripes(x, y, w, h, YELLOW, BROWN, period=7, width=3)
    if style == "carpet":
        def carpet(x, y, w, h):
            fill(x, y, w, h, CREAM)
            if w > 2 and h > 2:
                fill(x + 1, y + 1, w - 2, h - 2, CARPET)
                for yy in range(y + 3, y + h - 3, 3):
                    for xx in range(x + 3, x + w - 3, 3):
                        put(xx, yy, CARPET_DARK)
        return (lambda x, y, w, h: fill(x, y, w, h, CARPET)), carpet
    if style == "roof":
        return tabby, tabby
    if style == "side":
        return (lambda x, y, w, h: fill(x, y, w, h, YELLOW)), (lambda x, y, w, h: stripes(x, y, w, h, YELLOW, BROWN, 9, 3))
    if style == "back":
        return (lambda x, y, w, h: fill(x, y, w, h, YELLOW_DARK)), tabby
    if style == "tail":
        return tabby, tabby
    if style == "forehead":
        return (lambda x, y, w, h: stripes(x, y, w, h, BROWN, BROWN_DARK, 4, 1)), \
               (lambda x, y, w, h: stripes(x, y, w, h, BROWN, BROWN_DARK, 4, 1))
    if style == "face_lower":
        return paint_face_lower, (lambda x, y, w, h: fill(x, y, w, h, YELLOW))
    if style == "eye":
        return paint_eye, (lambda x, y, w, h: fill(x, y, w, h, EYE))
    if style == "paw":
        return paint_paw, (lambda x, y, w, h: fill(x, y, w, h, YELLOW))
    if style == "ear":
        return paint_ear, (lambda x, y, w, h: fill(x, y, w, h, YELLOW))
    raise ValueError(style)


# ---- UV packing (vanilla box unwrap: width 2 * (d + w), height d + h) ---------------------------------------------
boxes = []
for name, x0, y0, z0, x1, y1, z1, style in PARTS:
    w, h, d = x1 - x0, y1 - y0, z1 - z0
    assert w > 0 and h > 0 and d > 0, name
    boxes.append({"name": name, "pos": (x0, y0, z0), "size": (w, h, d), "style": style,
                  "uw": 2 * (d + w), "uh": d + h})

order = sorted(boxes, key=lambda b: -b["uh"])
cx = cy = row_h = 0
for b in order:
    if cx + b["uw"] > TEX_W:
        cx, cy, row_h = 0, cy + row_h, 0
    b["uv"] = (cx, cy)
    cx += b["uw"]
    row_h = max(row_h, b["uh"])
    assert cy + b["uh"] <= TEX_H, "texture too small"

for b in boxes:
    u, v = b["uv"]
    w, h, d = b["size"]
    front, other = style_painters(b["style"])
    other(u + d, v, w, d)              # top / bottom
    other(u + d + w, v, w, d)
    other(u, v + d, d, h)              # side
    front(u + d, v + d, w, h)          # front (-z)
    other(u + d + w, v + d, d, h)      # side
    other(u + 2 * d + w, v + d, w, h)  # back (+z)


# ---- Output -------------------------------------------------------------------------------------------------------
def write_png(path, rows):
    raw = b"".join(b"\x00" + bytes(c for px in row for c in px) for row in rows)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", TEX_W, TEX_H, 8, 6, 0, 0, 0)) \
        + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)


ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
write_png(os.path.join(ROOT, "src/main/resources/assets/floatingbase/textures/entity/base/catbus.png"), pixels)

lines = []
for b in boxes:
    u, v = b["uv"]
    (x0, y0, z0), (w, h, d) = b["pos"], b["size"]
    lines.append('        root.addOrReplaceChild("%s", CubeListBuilder.create().texOffs(%d, %d)'
                 '.addBox(%.1fF, %.1fF, %.1fF, %.1fF, %.1fF, %.1fF), PartPose.ZERO);'
                 % (b["name"], u, v, x0, y0, z0, w, h, d))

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
 * The floating base as a double-decker cat bus: mobs ride on the lower deck, players on the upper deck (driver in
 * front). Footprint 4.5 x 4.5 blocks, 5 blocks tall; the short tail sticks out at the back.
 *
 * GENERATED by tools/catbus/gen_catbus.py together with textures/entity/base/catbus.png. Edit the script and re-run
 * it instead of editing this file.
 */
public class FbModel extends EntityModel<FbRenderState> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "floatingbase"), "main");

    public FbModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
%s
        return LayerDefinition.create(mesh, %d, %d);
    }
}
''' % ("\n".join(lines), TEX_W, TEX_H)

with open(os.path.join(ROOT, "src/main/java/ts/mc/fb/client/render/FbModel.java"), "w", encoding="utf-8", newline="\n") as f:
    f.write(JAVA)

used_h = max(b["uv"][1] + b["uh"] for b in boxes)
print("parts: %d, texture rows used: %d of %d" % (len(boxes), used_h, TEX_H))
