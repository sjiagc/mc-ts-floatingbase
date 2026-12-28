# 9. Art

Previous: [Settings and texts](08-settings-and-texts.md) · [Contents](README.md) · Next: [Rebuild plan and acceptance tests](10-rebuild-and-tests.md)

All art is made of boxes and pixel maps, so this chapter is enough to redraw it. The quickest way, if you still have the project, is to copy the scripts in `tools/catbus`: they make every file below except the FB Fuel and FB Shrink Ray icons. Running them gives exactly the committed files.

| File, under `assets/ts/textures` | Size | Script |
|---|---|---|
| `entity/fb/fb.png` | 512 × 1024 | `gen_catbus.py`, also the model and wireframe classes |
| `entity/fb/fb_rocket.png` | 64 × 64 | `gen_rocket.py`, also the model class |
| `item/fb_rocket.png` | 16 × 16 | `gen_rocket.py` |
| `gui/sprites/hud/aim_crosshair.png` | 21 × 21 | `gen_rocket.py` |
| `item/fb.png` | 16 × 16 | `gen_fb_icon.py` |
| `item/fb_ticket.png` | 16 × 16 | `gen_ticket_icon.py` |
| `item/fb_sight.png` | 16 × 16 | `gen_sight_icon.py` |
| `item/fb_fuel.png`, `item/fb_shrink_ray.png` | 16 × 16 | None: from the old mod |
| `ts_floatingbase.png` (in the resources' root) | 240 × 240 | `gen_mod_icon.py` |

## Rules for models

- Every part is a box with its own texture area, all children of the model's root, without rotation. The tables give the corner with the lowest x, y and z.
- Texture areas use vanilla's box layout. For a box of w × h × d at (u, v):

| Face | Area starts at | Size |
|---|---|---|
| Top | u + d, v | w × d |
| Bottom | u + d + w, v | w × d |
| Side, −x | u, v + d | d × h |
| Front, −z | u + d, v + d | w × h |
| Side, +x | u + d + w, v + d | d × h |
| Back, +z | u + 2d + w, v + d | w × h |

- Positions may be fractions of a pixel, but sizes must be whole pixels.
- **Noise:** each painted pixel is made lighter or darker by one random amount for all three channels, up to ±8 unless stated otherwise, or ±6 on the rocket. It gives the fur its grain. The exact noise doesn't matter; the scripts use a fixed seed (1234), so the files don't change from run to run.

## Colours

| Name | Colour |
|---|---|
| Yellow | `#F0B038` |
| Dark yellow | `#D69428` |
| Brown | `#7C4A22` |
| Dark brown | `#5C3416` |
| Cream | `#F8E8C4` |
| White | `#F6F6F0` |
| Black | `#221E1C` |
| Pink | `#E88484` |
| Dark pink | `#C86468` |
| Dark grey | `#3A3836` |
| Floor | `#685440` |
| Seat | `#E8DCC0` |
| Eye | `#FAF4CC` |
| Carpet | `#B02A2E` |
| Dark carpet | `#8C1E22` |
| Flame | `#69B26E` |
| Light flame | `#99EB99` |

## The base model

The bus is 101 boxes with a 512 × 1024 texture. The body is 68 px wide (x −34 to 34) and runs from z = −38 (the face) to 38. Both decks are 64 px wide and 72 px long inside. The lower one is 32 px high (y −16 to 16), the upper one 22 px (y −42 to −20).

![Both decks, the outside and the paws, with dimensions](images/fb-dimensions.svg)

### Body and face

| Part | From (x, y, z) | Size (x, y, z) | Texture (u, v) | Style |
|---|---|---|---|---|
| `chassis` | −30, 20, −34 | 60 × 3 × 68 | 0, 474 | dark |
| `floor_lower` | −34, 16, −36 | 68 × 4 × 74 | 0, 86 | floor |
| `floor_upper` | −34, −20, −36 | 68 × 4 × 74 | 0, 164 | floor |
| `roof` | −34, −46, −36 | 68 × 4 × 74 | 0, 242 | roof |
| `lsill_l` | −34, 4, −36 | 2 × 12 × 74 | 0, 0 | side |
| `lsill_r` | 32, 4, −36 | 2 × 12 × 74 | 152, 0 | side |
| `lbeam_l` | −34, −16, −36 | 2 × 4 × 74 | 284, 242 | side |
| `lbeam_r` | 32, −16, −36 | 2 × 4 × 74 | 0, 320 | side |
| `lback` | −32, −16, 36 | 64 × 32 × 2 | 0, 545 | back |
| `usill_l` | −34, −24, −36 | 2 × 4 × 74 | 152, 320 | side |
| `usill_r` | 32, −24, −36 | 2 × 4 × 74 | 304, 320 | side |
| `ubeam_l` | −34, −42, −36 | 2 × 2 × 74 | 0, 398 | side |
| `ubeam_r` | 32, −42, −36 | 2 × 2 × 74 | 152, 398 | side |
| `uback_sill` | −32, −24, 36 | 64 × 4 × 2 | 176, 621 | back |
| `uback_beam` | −32, −42, 36 | 64 × 2 × 2 | 64, 644 | side |
| `ufront_beam` | −34, −42, −38 | 68 × 2 × 2 | 196, 644 | forehead |
| `face_lower` | −34, −22, −38 | 68 × 38 × 2 | 256, 474 | face lower |
| `eye_l` | −23, −18, −40 | 10 × 10 × 2 | 64, 621 | eye |
| `eye_r` | 13, −18, −40 | 10 × 10 × 2 | 88, 621 | eye |
| `nose` | −2, −5, −40 | 4 × 3 × 2 | 308, 621 | pink |
| `tail` | −3, −9, 38 | 6 × 6 × 4 | 112, 621 | tail |

### Window posts

Posts numbered 0 are at the front and 3 at the back; `l` in a name means x < 0, which is the bus's own right side. The first middle post is just behind the driver's backrest and the second is between the window seats, so each window has one seat beside it.

| Part | From (x, y, z) | Size (x, y, z) | Texture (u, v) | Style |
|---|---|---|---|---|
| `lpil_l0` | −34, −12, −36 | 2 × 16 × 2 | 224, 579 | yellow |
| `upil_l0` | −34, −40, −38 | 2 × 18 × 2 | 144, 579 | yellow |
| `lpil_l1` | −34, −12, −11 | 2 × 16 × 2 | 232, 579 | yellow |
| `upil_l1` | −34, −40, −11 | 2 × 16 × 2 | 240, 579 | yellow |
| `lpil_l2` | −34, −12, 12 | 2 × 16 × 2 | 248, 579 | yellow |
| `upil_l2` | −34, −40, 12 | 2 × 16 × 2 | 256, 579 | yellow |
| `lpil_l3` | −34, −12, 36 | 2 × 16 × 2 | 264, 579 | yellow |
| `upil_l3` | −34, −40, 36 | 2 × 16 × 2 | 272, 579 | yellow |
| `lpil_r0` | 32, −12, −36 | 2 × 16 × 2 | 280, 579 | yellow |
| `upil_r0` | 32, −40, −38 | 2 × 18 × 2 | 152, 579 | yellow |
| `lpil_r1` | 32, −12, −11 | 2 × 16 × 2 | 288, 579 | yellow |
| `upil_r1` | 32, −40, −11 | 2 × 16 × 2 | 296, 579 | yellow |
| `lpil_r2` | 32, −12, 12 | 2 × 16 × 2 | 304, 579 | yellow |
| `upil_r2` | 32, −40, 12 | 2 × 16 × 2 | 312, 579 | yellow |
| `lpil_r3` | 32, −12, 36 | 2 × 16 × 2 | 320, 579 | yellow |
| `upil_r3` | 32, −40, 36 | 2 × 16 × 2 | 328, 579 | yellow |

### Paws

There are six on each side. The first is in line with the nose, the last with the tip of the tail.

| Part | From (x, y, z) | Size (x, y, z) | Texture (u, v) | Style |
|---|---|---|---|---|
| `paw_l0` | −40, 16, −40 | 10 × 8 × 10 | 336, 579 | paw |
| `paw_l1` | −40, 16, −25.5 | 10 × 8 × 10 | 376, 579 | paw |
| `paw_l2` | −40, 16, −11 | 10 × 8 × 10 | 416, 579 | paw |
| `paw_l3` | −40, 16, 3.5 | 10 × 8 × 10 | 456, 579 | paw |
| `paw_l4` | −40, 16, 18 | 10 × 8 × 10 | 0, 603 | paw |
| `paw_l5` | −40, 16, 32 | 10 × 8 × 10 | 40, 603 | paw |
| `paw_r0` | 30, 16, −40 | 10 × 8 × 10 | 80, 603 | paw |
| `paw_r1` | 30, 16, −25.5 | 10 × 8 × 10 | 120, 603 | paw |
| `paw_r2` | 30, 16, −11 | 10 × 8 × 10 | 160, 603 | paw |
| `paw_r3` | 30, 16, 3.5 | 10 × 8 × 10 | 200, 603 | paw |
| `paw_r4` | 30, 16, 18 | 10 × 8 × 10 | 240, 603 | paw |
| `paw_r5` | 30, 16, 32 | 10 × 8 × 10 | 280, 603 | paw |

### Seats, steering wheel and carpets

These have to match the [seat offsets](04-passengers.md#seats).

| Part | From (x, y, z) | Size (x, y, z) | Texture (u, v) | Style |
|---|---|---|---|---|
| `seat_d` | −8, −22, −28 | 16 × 2 × 16 | 160, 579 | seat |
| `back_d` | −8, −30, −14 | 16 × 8 × 2 | 132, 621 | seat |
| `wheel` | −4, −28, −30 | 8 × 2 × 2 | 336, 644 | black |
| `column` | −1, −26, −31 | 2 × 6 × 2 | 168, 621 | black |
| `seat_a_l` | −24, −22, −8 | 16 × 2 × 16 | 320, 603 | seat |
| `back_a_l` | −10, −30, −8 | 2 × 8 × 16 | 0, 579 | seat |
| `seat_a_r` | 8, −22, −8 | 16 × 2 × 16 | 384, 603 | seat |
| `back_a_r` | 8, −30, −8 | 2 × 8 × 16 | 36, 579 | seat |
| `seat_b_l` | −24, −22, 16 | 16 × 2 × 16 | 448, 603 | seat |
| `back_b_l` | −10, −30, 16 | 2 × 8 × 16 | 72, 579 | seat |
| `seat_b_r` | 8, −22, 16 | 16 × 2 × 16 | 0, 621 | seat |
| `back_b_r` | 8, −30, 16 | 2 × 8 × 16 | 108, 579 | seat |
| `carpet_fl` | −24, 15, −28 | 20 × 1 × 24 | 132, 545 | carpet |
| `carpet_fr` | 4, 15, −28 | 20 × 1 × 24 | 220, 545 | carpet |
| `carpet_bl` | −24, 15, 4 | 20 × 1 × 24 | 308, 545 | carpet |
| `carpet_br` | 4, 15, 4 | 20 × 1 × 24 | 396, 545 | carpet |

### Ears

Each ear is a triangle made of rows 1 px high. The one at x < 0 has its corners at (−40, −29), (−34, −10) and (−25, −21) in x and y, and z runs from −40 to −36. A row covers the triangle's width at the row's middle, rounded to whole pixels, and is left out if that's empty. The other ear mirrors it.

| Part | From (x, y, z) | Size (x, y, z) | Texture (u, v) | Style |
|---|---|---|---|---|
| `ear_l_0` | −40, −29, −40 | 1 × 1 × 4 | 320, 621 | ear edge |
| `ear_r_0` | 39, −29, −40 | 1 × 1 × 4 | 330, 621 | ear edge |
| `ear_l_1` | −40, −28, −40 | 3 × 1 × 4 | 340, 621 | ear edge |
| `ear_r_1` | 37, −28, −40 | 3 × 1 × 4 | 354, 621 | ear edge |
| `ear_l_2` | −39, −27, −40 | 4 × 1 × 4 | 368, 621 | ear row |
| `ear_r_2` | 35, −27, −40 | 4 × 1 × 4 | 384, 621 | ear row |
| `ear_l_3` | −39, −26, −40 | 6 × 1 × 4 | 400, 621 | ear row |
| `ear_r_3` | 33, −26, −40 | 6 × 1 × 4 | 420, 621 | ear row |
| `ear_l_4` | −39, −25, −40 | 7 × 1 × 4 | 440, 621 | ear row |
| `ear_r_4` | 32, −25, −40 | 7 × 1 × 4 | 462, 621 | ear row |
| `ear_l_5` | −38, −24, −40 | 8 × 1 × 4 | 484, 621 | ear row |
| `ear_r_5` | 30, −24, −40 | 8 × 1 × 4 | 0, 639 | ear row |
| `ear_l_6` | −38, −23, −40 | 10 × 1 × 4 | 24, 639 | ear row |
| `ear_r_6` | 28, −23, −40 | 10 × 1 × 4 | 52, 639 | ear row |
| `ear_l_7` | −38, −22, −40 | 12 × 1 × 4 | 80, 639 | ear row |
| `ear_r_7` | 26, −22, −40 | 12 × 1 × 4 | 112, 639 | ear row |
| `ear_l_8` | −37, −21, −40 | 12 × 1 × 4 | 144, 639 | ear row |
| `ear_r_8` | 25, −21, −40 | 12 × 1 × 4 | 176, 639 | ear row |
| `ear_l_9` | −37, −20, −40 | 11 × 1 × 4 | 208, 639 | ear row |
| `ear_r_9` | 26, −20, −40 | 11 × 1 × 4 | 238, 639 | ear row |
| `ear_l_10` | −37, −19, −40 | 10 × 1 × 4 | 268, 639 | ear row |
| `ear_r_10` | 27, −19, −40 | 10 × 1 × 4 | 296, 639 | ear row |
| `ear_l_11` | −36, −18, −40 | 8 × 1 × 4 | 324, 639 | ear row |
| `ear_r_11` | 28, −18, −40 | 8 × 1 × 4 | 348, 639 | ear row |
| `ear_l_12` | −36, −17, −40 | 7 × 1 × 4 | 372, 639 | ear row |
| `ear_r_12` | 29, −17, −40 | 7 × 1 × 4 | 394, 639 | ear row |
| `ear_l_13` | −36, −16, −40 | 6 × 1 × 4 | 416, 639 | ear row |
| `ear_r_13` | 30, −16, −40 | 6 × 1 × 4 | 436, 639 | ear row |
| `ear_l_14` | −35, −15, −40 | 5 × 1 × 4 | 456, 639 | ear row |
| `ear_r_14` | 30, −15, −40 | 5 × 1 × 4 | 474, 639 | ear row |
| `ear_l_15` | −35, −14, −40 | 4 × 1 × 4 | 492, 639 | ear row |
| `ear_r_15` | 31, −14, −40 | 4 × 1 × 4 | 0, 644 | ear row |
| `ear_l_16` | −35, −13, −40 | 3 × 1 × 4 | 16, 644 | ear row |
| `ear_r_16` | 32, −13, −40 | 3 × 1 × 4 | 30, 644 | ear row |
| `ear_l_17` | −34, −12, −40 | 1 × 1 × 4 | 44, 644 | ear edge |
| `ear_r_17` | 33, −12, −40 | 1 × 1 × 4 | 54, 644 | ear edge |

### Texture styles

"Stripes a/b, p, s" means vertical stripes in the texture: in every p columns, the first s have colour b and the rest colour a.

| Style | Front face | Other faces |
|---|---|---|
| yellow, dark, floor, seat, black, pink | One colour: Yellow, Dark grey, Floor, Seat, Black, Pink | The same |
| side | Yellow | Stripes Yellow/Brown, 9, 3 |
| roof, tail | Stripes Yellow/Brown, 7, 3 | The same |
| back | Dark yellow | Stripes Yellow/Brown, 7, 3 |
| forehead | Stripes Brown/Dark brown, 4, 1 | The same |
| face lower | The face, below | Yellow |
| eye | Eye colour, a 1 px Black border, and a Black upright oval pupil in the middle: radius 14% of the width and 38% of the height | Eye colour |
| carpet | Carpet | Cream border of 1 px, Carpet inside, with a Dark carpet dot every 3 px from 3 px in. Only the border if a face is 2 px or thinner |
| ear edge | Yellow | Yellow |
| ear row | Yellow, with Pink inside from 2 px of each end if the row is wider than 4 px | Yellow |
| paw | Yellow with Pink pads, below | Yellow with one 2 px Brown band halfway between front and back, over the top, bottom and both sides. The back is plain Yellow |

**Paw pads** are Pink ovals on the front face. Sizes are fractions of its width and height: a big one centred at (0.5, 0.68) with radii 0.26 and 0.22, and three toes centred at x 0.22, 0.5 and 0.78 and y 0.28, with radii 0.10 and 0.13 but at least 1 px. Ovals have noise of ±4.

**The face** is 68 × 38 px (w × h), measured from its top left corner, with its middle at cx = 34. Paint it in this order:

1. **Fur:** all Yellow. Then the top 4 rows are Stripes Brown/Dark brown, 4, 1.
2. **Forehead patch:** rows 0 to 14, as wide as 9 px either side of the middle at the top, narrowing evenly to 5 px. Every third column (x divisible by 3) is Dark brown, the rest Brown, with noise of ±5.
3. **Muzzle:** a Cream oval centred at (cx, 0.74 h) with radii 0.36 w and 0.27 h.
4. **Grin:** the lower half of an oval centred at (cx, t), t = 0.56 h, with radii 0.32 w and 0.36 h. Let e = (dx ÷ radius)² + (dy ÷ radius)². There's no noise.
   - Black outline: where e > 0.78, or less than 1.2 px below t, or more than 95% of the radius to the side.
   - Dark pink gaps between the teeth: every fifth column (x divisible by 5), and the row within 0.6 px of t + 0.17 h.
   - White teeth: the rest.
5. **Whiskers:** three Black lines on each side, without noise, in columns 2 to 9 from the edge, in rows ⌊0.60 h⌋, ⌊0.69 h⌋ and ⌊0.78 h⌋. In the outer part (columns 2 to 5) the top line is 1 px higher and the bottom line 1 px lower.

The eyes and nose are separate boxes in front of the face. The middle of the grin, at model y = 6.1, is where rockets start ([RKT-7](05-rockets.md#firing)).

## Wireframe

The wireframe in immersive view has 227 lines, in the same coordinates as the model. It isn't every edge of every box, which would be a tangle. It consists of:

- **The body:** all 12 edges of the box x ±34, y −22 to 20, z ±38.
- **The roof:** all 12 edges of the box x ±34, y −46 to −42, z ±38.
- **Lower windows,** on both sides: lines along the bus at y = −16 and y = 4, from z = −38 to 38.
- **Posts,** on both sides: upright lines from y = −22 to −42 at z = −38, −10, 13 and 38, and from y = 4 to −16 at z = −10 and 13.
- **Paws and tail:** all 12 edges of each of the 13 boxes.
- **Eyes and nose:** the outline of each front face, at z = −40.
- **Ears:** the outline of each triangle, at z = −40.
- **The grin:** at z = −38, the lower half of an oval centred at (0, −0.72) with radii 21.76 and 13.68, as 12 straight lines, closed by a line across the top.

## The rocket model

![The FB Rocket from six sides, with dimensions](images/fb-rocket.svg)

The rocket is 17 boxes with a 64 × 64 texture. It is 21 px long, centred on the origin, with the toes facing −z and the pads underneath (y down).

| Part | From (x, y, z) | Size (x, y, z) | Texture (u, v) | Style |
|---|---|---|---|---|
| `palm` | −5, −3, −7 | 10 × 6 × 8 | 0, 0 | fur |
| `knuckles` | −4, −4, −6 | 8 × 1 × 7 | 32, 14 | fur |
| `toe_0` | −5.5, −2, −9 | 2 × 5 × 2 | 36, 28 | toe |
| `toe_1` | −3.5, −2, −10 | 3 × 5 × 3 | 0, 28 | toe |
| `toe_2` | 0.5, −2, −10 | 3 × 5 × 3 | 12, 28 | toe |
| `toe_3` | 3.5, −2, −9 | 2 × 5 × 2 | 44, 28 | toe |
| `bean_0` | −5.5, 3, −8 | 2 × 1 × 2 | 18, 42 | pink |
| `bean_1` | −3, 3, −9.5 | 2 × 1 × 2 | 26, 42 | pink |
| `bean_2` | 1, 3, −9.5 | 2 × 1 × 2 | 34, 42 | pink |
| `bean_3` | 3.5, 3, −8 | 2 × 1 × 2 | 42, 42 | pink |
| `pad_front` | −2, 3, −5 | 4 × 1 × 1 | 50, 42 | pink |
| `pad_back` | −3, 3, −4 | 6 × 1 × 3 | 0, 42 | pink |
| `leg` | −4, −3, 1 | 8 × 6 × 8 | 0, 14 | leg |
| `nozzle` | −3, −2, 9 | 6 × 4 × 2 | 0, 36 | nozzle |
| `fin_l` | −7, −0.5, 5 | 3 × 1 × 5 | 16, 36 | brown |
| `fin_r` | 4, −0.5, 5 | 3 × 1 × 5 | 32, 36 | brown |
| `fin_top` | −0.5, −6, 5 | 1 × 3 × 5 | 24, 28 | brown |

- **fur, toe, leg** are Yellow; **pink** is Pink; **nozzle** is Dark grey; **brown** is Brown.
- **Toes:** the lowest 2 rows of the front face are Pink, so the pad wraps round the tip.
- **Leg:** two Brown rings, each 2 px wide, on the top, bottom and both sides, starting 1 px and 4 px from the leg's front end.
- **Nozzle:** the back face has Flame inside a 1 px border, and Light flame in the middle, 1 px narrower on the left and right.

## Item icons

`.` is transparent; the other letters are listed under each icon. The pictures are enlarged 8 times.

### Floating Base

![Floating Base icon](images/icons/fb.png)

```
.A............A.
ABA..........ABA
ABBAAAAAAAAAABBA
ABBCADADDADACBBA
ACCCCDDDDDDCCCCA
ACEEECCDDCCEEECA
AEFEFECDDCEFEFEA
AEFEFECCCCEFEFEA
ACEEECCCCCCEEECA
ACCCCCGBBGCCCCCA
AEEGGGGGGGGGGEEA
ACEEEEEEEEEEEECA
AHEIIJIIIIJIIEHA
AHGEIIJIIJIIEGHA
AHGGEEEEEEEEGGHA
.AAAAAAAAAAAAAA.
```

A `#5C3416`, B `#E88484`, C `#F0B038`, D `#7C4A22`, E `#221E1C`, F `#FAF4CC`, G `#F8E8C4`, H `#D69428`, I `#F6F6F0`, J `#C86468`

### FB Fuel

![FB Fuel icon](images/icons/fb_fuel.png)

```
......AAAA......
......AAAA......
...AAAAAAAAAA...
...ABBBBBBBBA...
...ACCCCCCCCA...
...ADEEEEEEEA...
...AFFFFFGGGA...
...AHHHIIIIIA...
...AJKKKKKKKA...
...ALLLLLMMMA...
...ANNNNNNNNA...
...AOOOOOOOOA...
...APPPPPPPPA...
...AQQQQQQQQA...
...ARRRRRRRRA...
...AAAAAAAAAA...
```

A `#69E9B2`, B `#5050FA`, C `#5353FA`, D `#5A5AFA`, E `#5959FA`, F `#6262FA`, G `#6161FA`, H `#6C6CFA`, I `#6B6BFA`, J `#7777FA`, K `#7676FA`, L `#8282FA`, M `#8181FA`, N `#8D8DFA`, O `#9898FA`, P `#A2A2FA`, Q `#AAAAFA`, R `#B1B1FA`

### FB Shrink Ray

![FB Shrink Ray icon](images/icons/fb_shrink_ray.png)

```
......AABBCCC...
......AABCCCCCC.
......BBBCCCCCC.
......BBBBCCCCCC
.......BBBBCCCCC
.......DBAABCCCC
......DDBAABBCCB
.....EDDDBBBBBBB
....EDDDDDDBBBAA
....DDDDDD..BBAA
...DDDDDD.......
..DDDDDD........
.FDDDD..........
FFFDD...........
FFFF............
FFF.............
```

A `#CAEAAC`, B `#5DC2EB`, C `#ACD8EA`, D `#FFFF00`, E `#FF0000`, F `#FFD200`

### FB Ticket

![FB Ticket icon](images/icons/fb_ticket.png)

```
................
................
................
.AAAAAAAAAAAAAA.
.ABBBBBBBBBACCA.
.ADDDDDDDDDCCEA.
.ADDFDDDFDDAECA.
..ADFDDDFDDCCA..
..ADDDGDDDDACE..
.ADDFHHHFDDCECA.
.ADDFFFFFDDACCA.
.ADDDDDDDDDCCEA.
.AAAAAAAAAAAAAA.
................
................
................
```

A `#5C3416`, B `#FACE60`, C `#F8E8C4`, D `#F0B038`, E `#7C4A22`, F `#221E1C`, G `#E88484`, H `#F6F6F0`

### FB Rocket

![FB Rocket icon](images/icons/fb_rocket.png)

```
....AA....AA....
...ABBA..ABBA...
.AAACCA..ACCAAA.
ABBACCAAAACCABBA
ACCABBBBBBBBACCA
ACCBBBBBBBBBBCCA
ABBBBBCCCCBBBBBA
.ABBBCCCCCCBBBA.
.ABBCCCCCCCCBBA.
.ADBCCCBBCCCBDA.
..ADBBBBBBBBDA..
...AEEEEEEEEA...
...ABBBBBBBBA...
....AEEEEEEA....
.....FGGGGF.....
......FGGF......
```

A `#5C3416`, B `#F0B038`, C `#E88484`, D `#D69428`, E `#7C4A22`, F `#69B26E`, G `#99EB99`

### FB Sight

![FB Sight icon](images/icons/fb_sight.png)

```
..AA.......AA...
.ABBA.....ABBA..
.ABCAAAAAAABCA..
.ABCDDDDDDDBCA..
.AADDEEFEEDDAA..
.ADDGEEFEEEDDA..
.ADGEEEEEEEEHA..
.ADEEEEEEEEEHA..
.ADFFEEFEEFFHA..
.ADEEEEEEEEEHA..
.ADEEEEEEEIIHA..
.ADHEEEFEIIHHA..
..AHHIIFIIHHA...
...AAHHHHHAA....
...AJJKKLJMA....
...AAAAAAAAA....
```

A `#3A2A1E`, B `#E07A58`, C `#A65238`, D `#FAD64A`, E `#6EECE0`, F `#243C42`, G `#E2FFFC`, H `#D69428`, I `#3EBAB6`, J `#D8D8D8`, K `#D62012`, L `#921008`, M `#969696`

## Aiming crosshair

`#` is white, the rest transparent. The picture is enlarged 6 times, on grey so that the white shows.

![Aiming crosshair](images/icons/aim_crosshair.png)

```
..........#..........
..........#..........
..........#..........
........#####........
......##..#..##......
.....#....#....#.....
....#.....#.....#....
....#...........#....
...#.............#...
...#.............#...
#######...#...#######
...#.............#...
...#.............#...
....#...........#....
....#.....#.....#....
.....#....#....#.....
......##..#..##......
........#####........
..........#..........
..........#..........
..........#..........
```

## Mod icon

The mod icon is 240 × 240 and is made from two 16 × 16 icons:

![Mod icon](images/icons/mod_icon.png)

1. Scale the Floating Base icon up 3 times, to 48 × 48.
2. Put ts-common's TS icon on top at its own size, in the top right corner, without its empty top row. Transparent pixels leave the cat visible.
3. Scale the result up 5 times. Never smooth it when scaling.

![TS icon](images/icons/ts.png)

The TS icon:

```
................
AAAAAAAAAAAAAAA.
ABBBBBBBAABBBBAA
ACCCCCCCABCCCCBA
ADADDDADADDAADDA
AAADDDAAADDAAAAA
..ADDDA.ADDBBAA.
..AEEEA.AAEEEBAA
..AEEEA..AAAEEBA
..AEEEA.AAAAAEEA
..AEEEA.ABBAAEEA
.AAFFFAAAFFBBFFA
.ABFFFBAAAFFFFAA
.AAAAAAA.AAAAAA.
................
................
```

A `#18380C`, B `#E2FFA0`, C `#BAFA52`, D `#94E42C`, E `#70C41C`, F `#509C14`
