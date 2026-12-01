#!/usr/bin/env python3
"""
Generador de la geometría anatómica 2D de DXN Body.

Define cada estructura (órgano, hueso, músculo, vaso, nervio...) como puntos de control
en un lienzo de 400 x 900 unidades y genera:
  1) app/src/main/java/pe/confluencia/dxnbody/body/BodyGeometryData.kt  (trazados SVG)
  2) tools/out/body_front.svg y tools/out/body_back.svg                 (vista previa)

Uso:  python3 tools/body_geometry.py
Para pasar a 3D en el futuro basta con implementar otro BodyRenderer; los IDs se mantienen.
"""
import math, os

W, H = 400, 900
CX = 200


def fmt(v):
    s = f"{v:.1f}"
    return s[:-2] if s.endswith(".0") else s


def smooth_closed(pts, t=0.5):
    """Catmull-Rom cerrado -> Bezier cúbico."""
    n = len(pts)
    d = f"M{fmt(pts[0][0])} {fmt(pts[0][1])}"
    for i in range(n):
        p0, p1, p2, p3 = pts[(i - 1) % n], pts[i], pts[(i + 1) % n], pts[(i + 2) % n]
        c1 = (p1[0] + (p2[0] - p0[0]) * t / 3, p1[1] + (p2[1] - p0[1]) * t / 3)
        c2 = (p2[0] - (p3[0] - p1[0]) * t / 3, p2[1] - (p3[1] - p1[1]) * t / 3)
        d += f"C{fmt(c1[0])} {fmt(c1[1])} {fmt(c2[0])} {fmt(c2[1])} {fmt(p2[0])} {fmt(p2[1])}"
    return d + "Z"


def smooth_open(pts, t=0.5):
    n = len(pts)
    d = f"M{fmt(pts[0][0])} {fmt(pts[0][1])}"
    for i in range(n - 1):
        p0 = pts[i - 1] if i > 0 else pts[i]
        p1, p2 = pts[i], pts[i + 1]
        p3 = pts[i + 2] if i + 2 < n else pts[i + 1]
        c1 = (p1[0] + (p2[0] - p0[0]) * t / 3, p1[1] + (p2[1] - p0[1]) * t / 3)
        c2 = (p2[0] - (p3[0] - p1[0]) * t / 3, p2[1] - (p3[1] - p1[1]) * t / 3)
        d += f"C{fmt(c1[0])} {fmt(c1[1])} {fmt(c2[0])} {fmt(c2[1])} {fmt(p2[0])} {fmt(p2[1])}"
    return d


def mirror(pts):
    return [(2 * CX - x, y) for x, y in pts]


def ellipse(cx, cy, rx, ry, n=16, rot=0.0):
    out = []
    for i in range(n):
        a = 2 * math.pi * i / n
        x, y = rx * math.cos(a), ry * math.sin(a)
        r = math.radians(rot)
        out.append((cx + x * math.cos(r) - y * math.sin(r), cy + x * math.sin(r) + y * math.cos(r)))
    return out


def circle_d(cx, cy, r):
    return smooth_closed(ellipse(cx, cy, r, r, 8))


# ---------------------------------------------------------------- silueta
RIGHT = [  # mitad derecha del lienzo, de arriba (cabeza) hacia abajo (entrepierna)
    (200, 12), (226, 17), (243, 36), (249, 64), (245, 94), (236, 116), (222, 131),
    (219, 146), (238, 156), (270, 163), (296, 172), (311, 192), (317, 228), (321, 272),
    (326, 318), (333, 362), (340, 408), (345, 452), (350, 490), (358, 512), (362, 542),
    (356, 572), (344, 588), (333, 580), (330, 556), (329, 522), (322, 494), (310, 452),
    (300, 404), (292, 356), (284, 300), (276, 248), (271, 232), (272, 280), (268, 336),
    (262, 384), (268, 424), (280, 470), (284, 520), (283, 572), (278, 632), (270, 690),
    (266, 712), (272, 760), (268, 812), (256, 852), (262, 872), (258, 888), (236, 892),
    (216, 888), (214, 862), (214, 830), (210, 770), (212, 714), (214, 690), (212, 630),
    (206, 586),
]
SILHOUETTE = RIGHT + [(200, 566)] + list(reversed(mirror(RIGHT)))[:-1]

structures = []  # dict(id, view, layer, target, fill, stroke, width, d, color)


def add(id, d, view="front", layer="organs", target=None, kind="fill", width=0, color="#888"):
    structures.append(dict(id=id, view=view, layer=layer, target=target or f"organ:{id}",
                           kind=kind, width=width, d=d, color=color))


# ---------------------------------------------------------------- ÓRGANOS (vista frontal)
brain_pts = [(200, 26), (220, 28), (234, 38), (240, 54), (238, 72), (228, 84), (214, 88),
             (200, 86), (186, 88), (172, 84), (162, 72), (160, 54), (166, 38), (180, 28)]
add("brain", smooth_closed(brain_pts), view="front", color="#F2A7B5")
# cerebro vista posterior: hemisferios + cerebelo
add("brain", smooth_closed([(200, 22), (222, 25), (238, 38), (244, 58), (240, 78), (226, 90),
                            (200, 92), (174, 90), (160, 78), (156, 58), (162, 38), (178, 25)]),
    view="back", color="#F2A7B5")
add("brain", smooth_closed(ellipse(200, 100, 26, 12, 12)), view="back", color="#E58FA3")

# pulmones (persona derecha = izquierda del lienzo)
lung_r = [(176, 176), (164, 180), (150, 196), (139, 222), (133, 256), (131, 290), (136, 318),
          (154, 316), (172, 310), (186, 302), (190, 270), (188, 230), (184, 196)]
lung_l = mirror([(176, 176), (164, 180), (150, 196), (139, 222), (133, 256), (131, 290),
                 (136, 318), (152, 312), (166, 302), (176, 296), (184, 290), (188, 272),
                 (190, 240), (188, 210), (184, 192)])
add("lungs", smooth_closed(lung_r), color="#F4A9A0")
add("lungs", smooth_closed(lung_l), color="#F4A9A0")
add("lungs", smooth_open([(200, 132), (200, 186)]), kind="stroke", width=8, color="#E9C9C0")
add("lungs", smooth_open([(200, 184), (192, 196), (182, 206)]), kind="stroke", width=6, color="#E9C9C0")
add("lungs", smooth_open([(200, 184), (208, 196), (218, 206)]), kind="stroke", width=6, color="#E9C9C0")
# pulmones vista posterior
add("lungs", smooth_closed([(178, 178), (162, 184), (146, 204), (136, 240), (132, 284), (136, 330),
                            (160, 334), (184, 324), (190, 280), (190, 220), (186, 190)]),
    view="back", color="#F4A9A0")
add("lungs", smooth_closed(mirror([(178, 178), (162, 184), (146, 204), (136, 240), (132, 284),
                                   (136, 330), (160, 334), (184, 324), (190, 280), (190, 220),
                                   (186, 190)])), view="back", color="#F4A9A0")

heart = [(198, 242), (210, 234), (224, 236), (236, 246), (242, 262), (238, 282), (228, 298),
         (216, 308), (206, 300), (196, 286), (190, 268), (191, 252)]
add("heart", smooth_closed(heart), color="#D63447")

liver = [(134, 330), (150, 322), (176, 320), (204, 322), (228, 326), (246, 332), (240, 342),
         (222, 350), (198, 358), (174, 372), (152, 378), (138, 368), (132, 350)]
add("liver", smooth_closed(liver), color="#A0412D")

stomach = [(224, 334), (238, 330), (254, 334), (266, 346), (270, 364), (264, 382), (248, 394),
           (226, 396), (208, 392), (200, 384), (210, 376), (228, 374), (240, 364), (236, 350)]
add("stomach", smooth_closed(stomach), color="#E8A47C")
add("stomach", smooth_open([(214, 300), (220, 318), (226, 334)]), kind="stroke", width=6,
    color="#E8A47C")

pancreas = [(176, 404), (190, 398), (212, 400), (236, 398), (258, 396), (268, 402), (260, 410),
            (236, 412), (212, 414), (190, 414), (178, 412)]
add("pancreas", smooth_closed(pancreas), color="#F3CF7A")

# intestino grueso: marco (trazo grueso)
colon = [(150, 500), (146, 470), (146, 440), (152, 424), (176, 420), (200, 422), (224, 420),
         (248, 422), (256, 436), (256, 466), (254, 494), (240, 508), (220, 506), (206, 512),
         (200, 528)]
add("large_intestine", smooth_open(colon), kind="stroke", width=17, color="#C98B5E")
add("large_intestine", smooth_closed(ellipse(152, 506, 10, 9, 8)), color="#C98B5E")  # ciego

small = [(166, 440), (186, 436), (206, 438), (226, 436), (242, 442), (244, 462), (238, 484),
         (222, 494), (200, 496), (180, 494), (166, 484), (160, 462)]
add("small_intestine", smooth_closed(small), color="#F0B99A")

add("bladder", smooth_closed([(200, 512), (214, 516), (220, 528), (214, 540), (200, 544),
                              (186, 540), (180, 528), (186, 516)]), color="#F2D16B")

# reproductor masculino (esquemático)
add("male_reproductive", smooth_closed(ellipse(200, 550, 7, 6, 8)), color="#7FA7D9")
add("male_reproductive", smooth_closed(ellipse(191, 574, 7, 9, 10)), color="#7FA7D9")
add("male_reproductive", smooth_closed(ellipse(209, 574, 7, 9, 10)), color="#7FA7D9")
add("male_reproductive", smooth_open([(191, 566), (184, 540), (192, 520), (200, 548)]),
    kind="stroke", width=3, color="#7FA7D9")
add("male_reproductive", smooth_open([(209, 566), (216, 540), (208, 520), (200, 548)]),
    kind="stroke", width=3, color="#7FA7D9")
# reproductor femenino (esquemático)
add("female_reproductive", smooth_closed([(188, 486), (212, 486), (216, 494), (208, 506),
                                          (203, 520), (197, 520), (192, 506), (184, 494)]),
    color="#E48BB7")
add("female_reproductive", smooth_closed(ellipse(170, 498, 7, 5, 8)), color="#E48BB7")
add("female_reproductive", smooth_closed(ellipse(230, 498, 7, 5, 8)), color="#E48BB7")
add("female_reproductive", smooth_open([(186, 490), (176, 484), (168, 490)]), kind="stroke",
    width=3, color="#E48BB7")
add("female_reproductive", smooth_open([(214, 490), (224, 484), (232, 490)]), kind="stroke",
    width=3, color="#E48BB7")

# tiroides (sistema endocrino)
add("thyroid", smooth_closed([(200, 140), (210, 136), (216, 142), (212, 150), (200, 148),
                              (188, 150), (184, 142), (190, 136)]),
    target="system:endocrine", color="#B58CE0")

# ---------------------------------------------------------------- vista posterior: riñones
kid_l = [(170, 398), (182, 400), (186, 414), (182, 430), (184, 444), (176, 452), (164, 448),
         (158, 430), (160, 410)]  # izquierda de la persona = izquierda del lienzo en vista posterior
add("kidneys", smooth_closed(kid_l), view="back", color="#B5473A")
add("kidneys", smooth_closed([(x + 60 - 2 * (x - 172), y + 10) for x, y in kid_l]), view="back",
    color="#B5473A")
add("thyroid", smooth_closed(ellipse(171, 394, 8, 5, 8)), view="back", target="system:endocrine",
    color="#B58CE0")  # suprarrenal
add("thyroid", smooth_closed(ellipse(229, 404, 8, 5, 8)), view="back", target="system:endocrine",
    color="#B58CE0")
add("bladder", smooth_closed(ellipse(200, 526, 14, 11, 10)), view="back", color="#F2D16B")
add("large_intestine", smooth_open([(200, 530), (200, 500), (190, 484), (176, 482)]),
    view="back", kind="stroke", width=12, color="#C98B5E")
add("liver", smooth_closed([(222, 346), (250, 338), (266, 352), (262, 372), (236, 378),
                            (218, 370)]), view="back", color="#A0412D")

# ---------------------------------------------------------------- ESQUELETO
BONE = "#EDE6D3"
def bones(view):
    L = "skeleton"; tg = "organ:bones"
    # cráneo
    add("bones", smooth_closed([(200, 18), (226, 24), (240, 44), (242, 70), (234, 92), (224, 106),
                                (214, 118), (200, 122), (186, 118), (176, 106), (166, 92),
                                (158, 70), (160, 44), (174, 24)]),
        view=view, layer=L, target=tg, kind="stroke", width=5, color=BONE)
    # columna
    for i in range(22):
        y = 132 + i * 18
        add("bones", smooth_closed(ellipse(200, y, 7 if i < 7 else 9, 6, 8)), view=view, layer=L,
            target=tg, color=BONE)
    # costillas
    for i in range(9):
        y = 186 + i * 15
        w = 52 + min(i, 4) * 8 - max(0, i - 6) * 6
        for s in (-1, 1):
            add("bones", smooth_open([(200 + s * 8, y), (200 + s * w * 0.7, y - 6),
                                      (200 + s * w, y + 10), (200 + s * (w - 6), y + 24)]),
                view=view, layer=L, target=tg, kind="stroke", width=4, color=BONE)
    # clavículas / escápulas
    for s in (-1, 1):
        if view == "front":
            add("bones", smooth_open([(200 + s * 10, 160), (200 + s * 50, 160), (200 + s * 92, 170)]),
                view=view, layer=L, target=tg, kind="stroke", width=6, color=BONE)
        else:
            add("bones", smooth_closed([(200 + s * 30, 178), (200 + s * 82, 176),
                                        (200 + s * 70, 210), (200 + s * 44, 260)]),
                view=view, layer=L, target=tg, kind="stroke", width=5, color=BONE)
        # húmero, radio/cúbito, fémur, tibia/peroné
        add("bones", smooth_open([(200 + s * 104, 186), (200 + s * 112, 260), (200 + s * 118, 326)]),
            view=view, layer=L, target=tg, kind="stroke", width=10, color=BONE)
        add("bones", smooth_open([(200 + s * 118, 330), (200 + s * 128, 410), (200 + s * 136, 492)]),
            view=view, layer=L, target=tg, kind="stroke", width=5, color=BONE)
        add("bones", smooth_open([(200 + s * 112, 332), (200 + s * 118, 412), (200 + s * 124, 494)]),
            view=view, layer=L, target=tg, kind="stroke", width=5, color=BONE)
        add("bones", smooth_open([(200 + s * 56, 500), (200 + s * 50, 600), (200 + s * 42, 696)]),
            view=view, layer=L, target=tg, kind="stroke", width=12, color=BONE)
        add("bones", smooth_open([(200 + s * 40, 716), (200 + s * 36, 790), (200 + s * 32, 852)]),
            view=view, layer=L, target=tg, kind="stroke", width=8, color=BONE)
        add("bones", smooth_open([(200 + s * 52, 718), (200 + s * 50, 790), (200 + s * 44, 850)]),
            view=view, layer=L, target=tg, kind="stroke", width=4, color=BONE)
        # mano y pie
        add("bones", smooth_closed(ellipse(200 + s * 138, 530, 9, 22, 10, rot=-s * 8)), view=view,
            layer=L, target=tg, kind="stroke", width=3, color=BONE)
        add("bones", smooth_closed(ellipse(200 + s * 38, 874, 12, 9, 10)), view=view, layer=L,
            target=tg, kind="stroke", width=3, color=BONE)
    # pelvis
    add("bones", smooth_closed([(200, 462), (226, 456), (262, 462), (272, 484), (262, 506),
                                (232, 520), (216, 540), (200, 534), (184, 540), (168, 520),
                                (138, 506), (128, 484), (138, 462), (174, 456)]),
        view=view, layer=L, target=tg, kind="stroke", width=6, color=BONE)


def joints(view):
    L = "skeleton"; tg = "organ:bones"
    for s in (-1, 1):
        for (x, y, r) in [(104, 180, 9), (118, 328, 7), (134, 496, 6), (56, 496, 9), (42, 706, 9),
                          (36, 856, 6)]:
            add("joints", circle_d(200 + s * x, y, r), view=view, layer=L, target=tg,
                color="#D4A64A")


bones("front"); bones("back"); joints("front"); joints("back")

# ---------------------------------------------------------------- MÚSCULOS
MUS = "#C8505A"
def muscles(view):
    L = "muscles"; tg = "organ:muscles"
    for s in (-1, 1):
        m = (lambda pts: pts) if s == 1 else mirror
        if view == "front":
            add("muscles", smooth_closed(m([(206, 176), (240, 172), (272, 180), (276, 204),
                                            (258, 226), (226, 230), (206, 220)])),
                view=view, layer=L, target=tg, color=MUS)  # pectoral
            for row in range(3):
                y = 300 + row * 40
                add("muscles", smooth_closed(m([(204, y), (230, y + 2), (232, y + 32),
                                                (204, y + 34)])), view=view, layer=L,
                    target=tg, color=MUS)  # abdominales
            add("muscles", smooth_closed(m([(234, 236), (258, 240), (262, 300), (258, 370),
                                            (238, 380), (236, 300)])), view=view, layer=L,
                target=tg, color="#B8434E")  # oblicuo
            add("muscles", smooth_closed(m([(212, 520), (246, 492), (274, 520), (272, 600),
                                            (256, 670), (230, 676), (214, 620)])),
                view=view, layer=L, target=tg, color=MUS)  # cuádriceps
            add("muscles", smooth_closed(m([(232, 724), (252, 722), (258, 780), (246, 836),
                                            (236, 836), (230, 780)])), view=view, layer=L,
                target=tg, color="#B8434E")  # tibial
            add("muscles", smooth_closed(m([(300, 238), (316, 244), (320, 296), (308, 318),
                                            (294, 300), (290, 260)])), view=view, layer=L,
                target=tg, color="#B8434E")  # bíceps
        else:
            add("muscles", smooth_closed(m([(204, 150), (240, 158), (282, 174), (262, 200),
                                            (226, 236), (206, 320)])), view=view, layer=L,
                target=tg, color=MUS)  # trapecio
            add("muscles", smooth_closed(m([(208, 330), (262, 236), (272, 280), (264, 360),
                                            (236, 400), (210, 410)])), view=view, layer=L,
                target=tg, color="#B8434E")  # dorsal ancho
            add("muscles", smooth_closed(m([(204, 456), (250, 446), (280, 470), (282, 520),
                                            (256, 548), (220, 548), (204, 520)])), view=view,
                layer=L, target=tg, color=MUS)  # glúteo
            add("muscles", smooth_closed(m([(216, 570), (262, 566), (270, 620), (258, 680),
                                            (230, 684), (216, 630)])), view=view, layer=L,
                target=tg, color="#B8434E")  # isquiotibiales
            add("muscles", smooth_closed(m([(222, 722), (262, 718), (268, 770), (250, 820),
                                            (230, 816), (220, 770)])), view=view, layer=L,
                target=tg, color=MUS)  # gemelos
            add("muscles", smooth_closed(m([(298, 236), (318, 244), (322, 300), (306, 320),
                                            (292, 296)])), view=view, layer=L, target=tg,
                color=MUS)  # tríceps
        add("muscles", smooth_closed(m([(270, 166), (298, 174), (314, 200), (306, 232),
                                        (284, 214), (270, 190)])), view=view, layer=L,
            target=tg, color="#D25F68")  # deltoides
        add("muscles", smooth_closed(m([(310, 334), (330, 350), (338, 420), (330, 470),
                                        (316, 460), (306, 400)])), view=view, layer=L,
            target=tg, color="#D25F68")  # antebrazo


muscles("front"); muscles("back")

# ---------------------------------------------------------------- CIRCULATORIO
ART, VEN = "#D62839", "#3D6FD8"
def vessels(view):
    L = "circulatory"; tg = "organ:circulatory"
    o = 0 if view == "front" else 0
    if view == "front":
        add("circulatory", smooth_closed(heart), view=view, layer=L, target="organ:heart",
            color="#D63447")
    art = [
        [(212, 246), (210, 222), (196, 214), (192, 240), (196, 300), (198, 400), (198, 470)],
        [(198, 470), (180, 500), (166, 560), (158, 660), (160, 760), (166, 850)],
        [(198, 470), (220, 500), (234, 560), (242, 660), (240, 760), (234, 850)],
        [(198, 220), (196, 160), (192, 120), (188, 80)],
        [(204, 220), (206, 160), (210, 120), (214, 80)],
        [(196, 214), (150, 186), (100, 196), (84, 270), (74, 380), (64, 500)],
        [(206, 214), (250, 186), (300, 196), (316, 270), (326, 380), (336, 500)],
    ]
    ven = [
        [(204, 250), (206, 300), (206, 400), (204, 470)],
        [(204, 470), (186, 500), (174, 560), (166, 660), (168, 760), (174, 850)],
        [(204, 470), (226, 500), (240, 560), (250, 660), (248, 760), (242, 850)],
        [(186, 128), (182, 90)], [(218, 128), (222, 90)],
        [(190, 200), (140, 192), (94, 206), (80, 280), (70, 390), (60, 500)],
        [(210, 200), (260, 192), (306, 206), (320, 280), (330, 390), (340, 500)],
    ]
    for a in art:
        add("circulatory", smooth_open(a), view=view, layer=L, target=tg, kind="stroke", width=4,
            color=ART)
    for v in ven:
        add("circulatory", smooth_open(v), view=view, layer=L, target=tg, kind="stroke", width=3,
            color=VEN)


vessels("front"); vessels("back")

# ---------------------------------------------------------------- NERVIOSO
NER = "#E8B530"
def nerves(view):
    L = "nervous"; tg = "organ:nervous"
    add("nervous", smooth_closed(brain_pts), view=view, layer=L, target="organ:brain",
        color="#F2A7B5")
    add("nervous", smooth_open([(200, 88), (200, 140), (200, 300), (200, 470)]), view=view,
        layer=L, target=tg, kind="stroke", width=6, color=NER)
    for s in (-1, 1):
        for pts in [
            [(200, 170), (200 + s * 60, 182), (200 + s * 108, 210), (200 + s * 120, 330),
             (200 + s * 134, 480), (200 + s * 140, 540)],
            [(200, 470), (200 + s * 20, 520), (200 + s * 40, 600), (200 + s * 40, 700),
             (200 + s * 36, 780), (200 + s * 34, 860)],
        ]:
            add("nervous", smooth_open(pts), view=view, layer=L, target=tg, kind="stroke",
                width=3, color=NER)
        for i in range(8):
            y = 220 + i * 30
            add("nervous", smooth_open([(200, y), (200 + s * 30, y + 8), (200 + s * 58, y + 20)]),
                view=view, layer=L, target=tg, kind="stroke", width=2, color=NER)


nerves("front"); nerves("back")

# ---------------------------------------------------------------- INMUNOLÓGICO
IMM = "#2EAD72"
def immune(view):
    L = "immune"; tg = "organ:immune"
    nodes = [(186, 132), (214, 132), (180, 146), (220, 146), (150, 210), (250, 210), (142, 224),
             (258, 224), (176, 432), (224, 432), (186, 452), (214, 452), (172, 540), (228, 540),
             (164, 556), (236, 556)]
    for x, y in nodes:
        add("immune", circle_d(x, y, 5), view=view, layer=L, target=tg, color=IMM)
    add("immune", smooth_open([(186, 132), (180, 146), (176, 180), (150, 210), (142, 224)]),
        view=view, layer=L, target=tg, kind="stroke", width=2, color=IMM)
    add("immune", smooth_open([(214, 132), (220, 146), (224, 180), (250, 210), (258, 224)]),
        view=view, layer=L, target=tg, kind="stroke", width=2, color=IMM)
    add("immune", smooth_open([(200, 200), (200, 430), (176, 432), (172, 540), (164, 556)]),
        view=view, layer=L, target=tg, kind="stroke", width=2, color=IMM)
    add("immune", smooth_open([(200, 430), (224, 432), (228, 540), (236, 556)]),
        view=view, layer=L, target=tg, kind="stroke", width=2, color=IMM)
    sx = 262 if view == "front" else 138
    add("immune", smooth_closed(ellipse(sx, 360, 11, 20, 12, rot=20 if view == "front" else -20)),
        view=view, layer=L, target=tg, color="#3FAE8A")  # bazo
    if view == "front":
        add("immune", smooth_closed([(200, 196), (212, 202), (210, 226), (200, 232), (190, 226),
                                     (188, 202)]), view=view, layer=L, target=tg,
            color="#5CC49A")  # timo


immune("front"); immune("back")


# ---------------------------------------------------------------- salida
def kotlin():
    lines = [
        "package pe.confluencia.dxnbody.body",
        "",
        "// ARCHIVO GENERADO por tools/body_geometry.py — no editar a mano.",
        "// Lienzo de referencia: 400 x 900 unidades.",
        "",
        "internal object BodyGeometryData {",
        "    const val CANVAS_WIDTH = 400f",
        "    const val CANVAS_HEIGHT = 900f",
        f'    const val SILHOUETTE = "{smooth_closed(SILHOUETTE)}"',
        "",
        "    val shapes: List<RawShape> = listOf(",
    ]
    for s in structures:
        lines.append(
            f'        RawShape("{s["id"]}", "{s["view"]}", "{s["layer"]}", "{s["target"]}", '
            f'{"true" if s["kind"] == "stroke" else "false"}, {s["width"]}f, 0xFF{s["color"][1:]}, '
            f'"{s["d"]}"),')
    lines += ["    )", "}", ""]
    return "\n".join(lines)


def svg(view, layers):
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">',
           '<rect width="100%" height="100%" fill="#0E1440"/>',
           f'<path d="{smooth_closed(SILHOUETTE)}" fill="#F3D9C8" fill-opacity="0.35" stroke="#9FB4FF" stroke-width="2"/>']
    for s in structures:
        if s["view"] != view or s["layer"] not in layers:
            continue
        if s["kind"] == "stroke":
            out.append(f'<path d="{s["d"]}" fill="none" stroke="{s["color"]}" stroke-width="{s["width"]}" stroke-linecap="round"/>')
        else:
            out.append(f'<path d="{s["d"]}" fill="{s["color"]}" stroke="#00000044"/>')
    out.append("</svg>")
    return "\n".join(out)


if __name__ == "__main__":
    root = os.path.dirname(os.path.abspath(__file__))
    kt = os.path.join(root, "..", "app", "src", "main", "java", "pe", "confluencia", "dxnbody",
                      "body", "BodyGeometryData.kt")
    os.makedirs(os.path.dirname(kt), exist_ok=True)
    open(kt, "w").write(kotlin())
    os.makedirs(os.path.join(root, "out"), exist_ok=True)
    for name, view, layers in [
        ("front_organs", "front", {"organs"}), ("back_organs", "back", {"organs"}),
        ("front_skeleton", "front", {"skeleton"}), ("back_muscles", "back", {"muscles"}),
        ("front_muscles", "front", {"muscles"}), ("front_circ", "front", {"circulatory"}),
        ("front_nervous", "front", {"nervous"}), ("front_immune", "front", {"immune"}),
    ]:
        open(os.path.join(root, "out", f"body_{name}.svg"), "w").write(svg(view, layers))
    print(len(structures), "estructuras")
