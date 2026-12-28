"""Generates the floating base's cat-bus model: the texture PNG and the Java model class.

Every part is an axis-aligned box in model pixels (16 per block). Model space follows vanilla entity models:
y grows downwards with the ground at y = 24, and the front of the bus faces -z.

Run from the project root:  python tools/catbus/gen_catbus.py
Writes:
  src/main/resources/assets/ts/textures/entity/fb/fb.png
  src/main/java/ts/mc/fb/client/render/FbModel.java
  src/main/java/ts/mc/fb/client/render/FbWireframe.java
"""
import math
import os
import random
import struct
import zlib

TEX_W, TEX_H = 512, 1024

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
# The hitbox is a 5 x 5 square (x and z in [-40, 40]). The body is x [-34, 34], z [-36, 38]; the face sits in front of
# it, reaching the hitbox's front edge with the nose. The short tail and the last pair of paws stick out 2 px past the
# back edge. Paws and ears reach the hitbox's sides at x = +-40. Both decks are 4 blocks wide and 4.5 long inside
# (x [-32, 32], z [-36, 36]). The lower deck is 2 blocks high inside (y [-16, 16]), the upper one 22 px (y [-42, -20]).
FRONT, BACK = -36, 38
PARTS = [
    # Chassis, floors and roof
    ("chassis", -30, 20, -34, 30, 23, 34, "dark"),
    ("floor_lower", -34, 16, FRONT, 34, 20, BACK, "floor"),
    ("floor_upper", -34, -20, FRONT, 34, -16, BACK, "floor"),
    ("roof", -34, -46, FRONT, 34, -42, BACK, "roof"),
    # Lower deck sides: sill, top beam and slim pillars, open windows between
    ("lsill_l", -34, 4, FRONT, -32, 16, BACK, "side"),
    ("lsill_r", 32, 4, FRONT, 34, 16, BACK, "side"),
    ("lbeam_l", -34, -16, FRONT, -32, -12, BACK, "side"),
    ("lbeam_r", 32, -16, FRONT, 34, -12, BACK, "side"),
    ("lback", -32, -16, 36, 32, 16, BACK, "back"),
    # Upper deck: thin rails and posts all round so players can see out
    ("usill_l", -34, -24, FRONT, -32, -20, BACK, "side"),
    ("usill_r", 32, -24, FRONT, 34, -20, BACK, "side"),
    ("ubeam_l", -34, -42, FRONT, -32, -40, BACK, "side"),
    ("ubeam_r", 32, -42, FRONT, 34, -40, BACK, "side"),
    ("uback_sill", -32, -24, 36, 32, -20, BACK, "back"),
    ("uback_beam", -32, -42, 36, 32, -40, BACK, "side"),
    ("ufront_beam", -34, -42, FRONT - 2, 34, -40, FRONT, "forehead"),
    # Face: covers the front from the lower floor up to the upper deck's windscreen opening. Eyes, nose and grin; the
    # two small ears are below
    ("face_lower", -34, -22, FRONT - 2, 34, 16, FRONT, "face_lower"),
    ("eye_l", -23, -18, FRONT - 4, -13, -8, FRONT - 2, "eye"),
    ("eye_r", 13, -18, FRONT - 4, 23, -8, FRONT - 2, "eye"),
    ("nose", -2, -5, FRONT - 4, 2, -2, FRONT - 2, "pink"),
    # Short tail sticking out of the back
    ("tail", -3, -9, BACK, 3, -3, BACK + 4, "tail"),
    # Upper deck: driver's seat, 1 block square with its backrest and 1.25 blocks in front of the centre, and steering wheel
    ("seat_d", -8, -22, -28, 8, -20, -12, "seat"),
    ("back_d", -8, -30, -14, 8, -22, -12, "seat"),
    ("wheel", -4, -28, -30, 4, -26, -28, "black"),
    ("column", -1, -26, -31, 1, -20, -29, "black"),
]
# Ears: triangles leaning outwards, built from 1 px rows. Left-ear corners (x, y): the tip up and out at the paws'
# outer edge, the bottom point on the face's outer edge above the eye, and the inner corner just below
# the face's top edge. The right ear mirrors it.
EAR_TRIANGLE = ((-40.0, -29.0), (-34.0, -10.0), (-25.0, -21.0))


def triangle_row(tri, yc):
    """x range covered by the triangle on the horizontal line y = yc, or None."""
    xs = []
    for (xa, ya), (xb, yb) in ((tri[0], tri[1]), (tri[1], tri[2]), (tri[2], tri[0])):
        if (ya <= yc <= yb) or (yb <= yc <= ya):
            if ya == yb:
                xs += [xa, xb]
            else:
                xs.append(xa + (yc - ya) * (xb - xa) / (yb - ya))
    return (min(xs), max(xs)) if xs else None


ear_top = int(min(y for _, y in EAR_TRIANGLE))
ear_bottom = int(max(y for _, y in EAR_TRIANGLE))
for y in range(ear_top, ear_bottom):
    row = triangle_row(EAR_TRIANGLE, y + 0.5)
    if row is None:
        continue
    x0, x1 = int(round(row[0])), int(round(row[1]))
    if x1 - x0 < 1:
        continue
    edge_row = y < ear_top + 2 or y >= ear_bottom - 2
    style = "ear_edge" if edge_row else "ear_row"
    PARTS.append(("ear_l_%d" % (y - ear_top), x0, y, FRONT - 4, x1, y + 1, FRONT, style))
    PARTS.append(("ear_r_%d" % (y - ear_top), -x1, y, FRONT - 4, -x0, y + 1, FRONT, style))

# Window posts on both decks and both sides: front corner, two in the middle, back corner
# (the upper front posts stand in line with the windscreen, the lower ones just behind the face panel).
# The first middle post stands 1 px behind the driver's backrest (z = -12), the second between the passenger seats, so
# that each side window has one seat next to it. The windows are 23, 21 and 22 px long.
for side, x0 in (("l", -34), ("r", 32)):
    for i, (z0, z1) in enumerate(((FRONT, FRONT + 2), (-11, -9), (12, 14), (36, BACK))):
        uz0, uz1 = (FRONT - 2, FRONT) if i == 0 else (z0, z1)
        PARTS.append(("lpil_%s%d" % (side, i), x0, -12, z0, x0 + 2, 4, z1, "yellow"))
        PARTS.append(("upil_%s%d" % (side, i), x0, -40, uz0, x0 + 2, -22 if i == 0 else -24, uz1, "yellow"))
# Six paws along each side (cat-bus legs), as evenly spaced as half pixels allow: the first lines up
# with the nose, the last with the tail tip
for side, x0 in (("l", -40), ("r", 30)):
    for i, cz in enumerate((-35, -20.5, -6, 8.5, 23, 37)):
        PARTS.append(("paw_%s%d" % (side, i), x0, 16, cz - 5, x0 + 10, 24, cz + 5, "paw"))
# Seats are thin cushions 2 px above the upper floor (top at y = -22), with backrests.
# Passenger seats facing the side windows, 1 block square with their backrests on the aisle side: the front pair at the
# base's centre, the back pair 1.5 blocks behind it. Centres are 16 px (1 block) to the side, which leaves room for
# sitting players' legs; must match PASSENGER_PLAYER_OFFSETS in FbEntity.
for name, cx, cz in (("a_l", -16, 0), ("a_r", 16, 0), ("b_l", -16, 24), ("b_r", 16, 24)):
    PARTS.append(("seat_" + name, cx - 8, -22, cz - 8, cx + 8, -20, cz + 8, "seat"))
    bx = cx + 6 if cx < 0 else cx - 8
    PARTS.append(("back_" + name, bx, -30, cz - 8, bx + 2, -22, cz + 8, "seat"))
# Lower deck: a carpet under each mob spot. Centres are 14 px (0.875 blocks) to the side and 16 px (1 block)
# forward or back, each 1.25 x 1.5 blocks; must match PASSENGER_OTHER_OFFSETS in FbEntity. 1 px on the floor.
for name, cx, cz in (("fl", -14, -16), ("fr", 14, -16), ("bl", -14, 16), ("br", 14, 16)):
    PARTS.append(("carpet_" + name, cx - 10, 15, cz - 12, cx + 10, 16, cz + 12, "carpet"))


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
    """The face: striped forehead, cream muzzle, big toothy grin, whiskers.
    The eyes and nose are separate boxes in front of this panel (see PARTS)."""
    fill(x0, y0, w, h, YELLOW)
    stripes(x0, y0, w, max(3, h // 9), BROWN, BROWN_DARK, 4, 1)
    cx = w / 2
    # Brown fur between the eyes: a trapezoid from the forehead band, narrowing down to just above the nose
    fur_bottom = int(h * 0.41)
    for y in range(fur_bottom):
        half = 9.0 - 4.0 * y / max(1, fur_bottom - 1)
        for x in range(w):
            if abs(x + 0.5 - cx) <= half:
                put(x0 + x, y0 + y, noisy(BROWN_DARK if x % 3 == 0 else BROWN, 5))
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
    if style == "ear_edge":
        return (lambda x, y, w, h: fill(x, y, w, h, YELLOW)), (lambda x, y, w, h: fill(x, y, w, h, YELLOW))
    if style == "ear_row":
        def ear_row(x, y, w, h):
            # One row of an ear's front: a yellow border 2 px wide at each end, pink inside
            fill(x, y, w, h, YELLOW)
            if w > 4:
                fill(x + 2, y, w - 4, h, PINK)
        return ear_row, (lambda x, y, w, h: fill(x, y, w, h, YELLOW))
    raise ValueError(style)


# ---- UV packing (vanilla box unwrap: width 2 * (d + w), height d + h) ---------------------------------------------
boxes = []
for name, x0, y0, z0, x1, y1, z1, style in PARTS:
    # Positions may be fractions of a pixel, but sizes must be whole pixels for the texture.
    w, h, d = int(x1 - x0), int(y1 - y0), int(z1 - z0)
    assert (w, h, d) == (x1 - x0, y1 - y0, z1 - z0), name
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

def paw_band(x0, y0, w, h, band_in_columns):
    """One brown band around a paw's leg: 2 px wide, halfway between the paw's front and back. On a side face the
    front-to-back direction runs along the columns, on the top and bottom faces along the rows."""
    fill(x0, y0, w, h, YELLOW)
    if band_in_columns:
        fill(x0 + w // 2 - 1, y0, 2, h, BROWN)
    else:
        fill(x0, y0 + h // 2 - 1, w, 2, BROWN)


for b in boxes:
    u, v = b["uv"]
    w, h, d = b["size"]
    front, other = style_painters(b["style"])
    if b["style"] == "paw":
        # The band runs up both sides and over the top (front-to-back is d), not across the front or back.
        paw_band(u + d, v, w, d, False)          # top
        paw_band(u + d + w, v, w, d, False)      # bottom
        paw_band(u, v + d, d, h, True)           # side
        front(u + d, v + d, w, h)                # front (-z), with the pads
        paw_band(u + d + w, v + d, d, h, True)   # side
        fill(u + 2 * d + w, v + d, w, h, YELLOW)  # back (+z)
        continue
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
write_png(os.path.join(ROOT, "src/main/resources/assets/ts/textures/entity/fb/fb.png"), pixels)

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
 * The floating base as a double-decker cat bus with six paws on each side: mobs ride on the lower deck, players
 * on the upper deck (driver in front). 5 blocks wide with paws and ears, 5 long plus a short tail, 4.375 tall.
 *
 * GENERATED by tools/catbus/gen_catbus.py together with assets/ts/textures/entity/fb/fb.png. Edit the script and re-run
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


# ---- Wireframe, drawn instead of the model in immersive view ------------------------------------------------------
# Not every edge of every box, which would be a tangle: just the bus's outline, floors, window frames, paws and face.
BY_NAME = {part[0]: part[1:7] for part in PARTS}
EDGES = []


def wire_path(*points):
    EDGES.extend(a + b for a, b in zip(points, points[1:]))


def wire_box(x0, y0, z0, x1, y1, z1):
    for y in (y0, y1):
        wire_path((x0, y, z0), (x1, y, z0), (x1, y, z1), (x0, y, z1), (x0, y, z0))
    for x in (x0, x1):
        for z in (z0, z1):
            wire_path((x, y0, z), (x, y1, z))


face_x0, face_top, face_z, face_x1, face_bottom, _ = BY_NAME["face_lower"]
roof_top, roof_bottom = BY_NAME["roof"][1], BY_NAME["roof"][4]
ceiling = BY_NAME["floor_upper"][4]
sill = BY_NAME["lsill_l"][1]
# The body up to the upper windows, and the roof
wire_box(face_x0, face_top, face_z, face_x1, BY_NAME["floor_lower"][4], BACK)
wire_box(face_x0, roof_top, face_z, face_x1, roof_bottom, BACK)
for x in (face_x0, face_x1):
    # The lower windows' top and bottom edges, and the posts of both decks
    for y in (ceiling, sill):
        wire_path((x, y, face_z), (x, y, BACK))
    for post in ("0", "1", "2", "3"):
        z = {"0": face_z, "3": BACK}.get(post, (BY_NAME["lpil_l" + post][2] + BY_NAME["lpil_l" + post][5]) / 2)
        wire_path((x, face_top, z), (x, roof_bottom, z))
        if post in "12":
            wire_path((x, sill, z), (x, ceiling, z))
for name, box in BY_NAME.items():
    if name.startswith("paw_") or name == "tail":
        wire_box(*box)
    elif name.startswith("eye_") or name == "nose":
        x0, y0, z0, x1, y1, _ = box
        wire_path((x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z0))
for side in (1, -1):
    ear = [(side * x, y, FRONT - 4) for x, y in EAR_TRIANGLE]
    wire_path(*ear, ear[0])
# The grin: the lower half of the same ellipse as in paint_face_lower
face_w, face_h = face_x1 - face_x0, face_bottom - face_top
grin = [(face_w * 0.32 * math.cos(math.pi * i / 12), face_top + face_h * (0.56 + 0.36 * math.sin(math.pi * i / 12)), face_z)
        for i in range(13)]
wire_path(*grin, grin[0])

WIREFRAME_JAVA = '''package ts.mc.fb.client.render;

/**
 * The lines of the floating base's wireframe, which {@link FbRenderer} draws instead of the model in immersive view.
 *
 * GENERATED by tools/catbus/gen_catbus.py together with FbModel. Edit the script and re-run it instead of editing this file.
 */
final class FbWireframe {
    /** x, y and z of both ends of each line, in model pixels like FbModel's. */
    static final float[][] LINES = {
%s
    };

    private FbWireframe() {
    }
}
''' % "\n".join("            {%s}," % ", ".join("%.2fF" % v for v in edge) for edge in EDGES)

with open(os.path.join(ROOT, "src/main/java/ts/mc/fb/client/render/FbWireframe.java"), "w", encoding="utf-8", newline="\n") as f:
    f.write(WIREFRAME_JAVA)

print("wireframe lines: %d" % len(EDGES))
used_h = max(b["uv"][1] + b["uh"] for b in boxes)
print("parts: %d, texture rows used: %d of %d" % (len(boxes), used_h, TEX_H))
