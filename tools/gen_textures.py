import math
import os
import random

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "Common", "src", "main", "resources", "assets", "homeostatic_heating", "textures")


def c(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def mul(col, f):
    return (max(0, min(255, int(col[0] * f))), max(0, min(255, int(col[1] * f))), max(0, min(255, int(col[2] * f))), col[3])


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(4))


IRON = [c("#1e2024"), c("#2b2e33"), c("#3d4046"), c("#50545b"), c("#6b7078"), c("#8a9099")]
COPPER = [c("#4a2412"), c("#7a3f1f"), c("#a85c30"), c("#cf7f48"), c("#e9a36a"), c("#f6c79a")]
BRASS = [c("#5a4a18"), c("#8a7424"), c("#b89a38"), c("#dcc152"), c("#f3e089")]
STEEL = [c("#25323d"), c("#364b5b"), c("#4b6a80"), c("#6489a2"), c("#8cb0c7"), c("#b4d0e0")]
FIRE = [c("#3a0e04"), c("#7a2208"), c("#c04a10"), c("#f08a1c"), c("#ffc247"), c("#fff1a6")]
PAINT = [c("#5f646b"), c("#8b9097"), c("#b4b8bd"), c("#d3d6da"), c("#eceef0"), c("#ffffff")]
WATER = [c("#143a6b"), c("#1f5aa0"), c("#2f7ad0"), c("#5aa0f0"), c("#9bd0ff")]


class Canvas:

    def __init__(self, w=16, h=16, fill=(0, 0, 0, 0)):
        self.img = Image.new("RGBA", (w, h), fill)
        self.w = w
        self.h = h

    def set(self, x, y, col):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.img.putpixel((x, y), col)

    def get(self, x, y):
        return self.img.getpixel((x, y))

    def rect(self, x0, y0, x1, y1, col):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, col)

    def frame(self, x0, y0, x1, y1, col):
        for x in range(x0, x1 + 1):
            self.set(x, y0, col)
            self.set(x, y1, col)
        for y in range(y0, y1 + 1):
            self.set(x0, y, col)
            self.set(x1, y, col)

    def bevel(self, x0, y0, x1, y1, light, dark):
        for x in range(x0, x1 + 1):
            self.set(x, y0, light)
            self.set(x, y1, dark)
        for y in range(y0, y1 + 1):
            self.set(x0, y, light)
            self.set(x1, y, dark)
        self.set(x1, y0, mix(light, dark, 0.5))
        self.set(x0, y1, mix(light, dark, 0.5))

    def disc(self, cx, cy, r, col):
        for y in range(int(cy - r - 1), int(cy + r + 2)):
            for x in range(int(cx - r - 1), int(cx + r + 2)):
                if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r:
                    self.set(x, y, col)

    def ring(self, cx, cy, r0, r1, col):
        for y in range(int(cy - r1 - 1), int(cy + r1 + 2)):
            for x in range(int(cx - r1 - 1), int(cx + r1 + 2)):
                d = (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2
                if r0 * r0 <= d <= r1 * r1:
                    self.set(x, y, col)

    def noise(self, seed, amount, x0=0, y0=0, x1=None, y1=None):
        rng = random.Random(seed)
        x1 = self.w - 1 if x1 is None else x1
        y1 = self.h - 1 if y1 is None else y1

        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                p = self.get(x, y)

                if p[3] == 0:
                    continue

                self.set(x, y, mul(p, 1.0 + (rng.random() - 0.5) * amount))

    def rivet(self, x, y, light, dark):
        self.set(x, y, light)
        self.set(x + 1, y + 1, dark)

    def save(self, path):
        full = os.path.join(ROOT, path)

        os.makedirs(os.path.dirname(full), exist_ok=True)
        self.img.save(full)


def plate(cv, base, light, dark, seed, grain=0.10):
    cv.rect(0, 0, cv.w - 1, cv.h - 1, base)
    cv.noise(seed, grain)
    cv.bevel(0, 0, cv.w - 1, cv.h - 1, light, dark)


def boiler_side():
    cv = Canvas()

    plate(cv, IRON[3], IRON[4], IRON[1], 11)
    cv.rect(1, 7, 14, 7, IRON[1])
    cv.rect(1, 8, 14, 8, IRON[4])

    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        cv.rivet(x, y, IRON[5], IRON[1])

    for x in (4, 8, 12):
        cv.set(x, 9, IRON[2])
        cv.set(x, 6, IRON[2])

    cv.save("block/boiler_side.png")


def boiler_front(lit):
    cv = Canvas()

    plate(cv, IRON[3], IRON[4], IRON[1], 21)

    cv.disc(4.5, 4.0, 3.0, BRASS[1])
    cv.disc(4.5, 4.0, 2.2, BRASS[3])
    cv.disc(4.5, 4.0, 1.6, c("#ece7d2"))
    cv.set(4, 4, c("#c0281c"))
    cv.set(5, 3, c("#c0281c"))
    cv.set(3, 5, IRON[1])
    cv.set(6, 5, IRON[1])

    cv.rect(9, 2, 13, 4, BRASS[1])
    cv.rect(10, 3, 12, 3, BRASS[4])
    cv.frame(9, 2, 13, 4, BRASS[0])

    cv.rect(2, 6, 13, 14, IRON[1])
    cv.frame(2, 6, 13, 14, IRON[0])
    cv.rect(3, 7, 12, 13, c("#120d0b"))

    if lit:
        for y in range(7, 14):
            for x in range(3, 13):
                heat = 1.0 - abs(y - 11) / 5.0
                heat = max(0.0, min(1.0, heat - abs(x - 7.5) / 12.0 + 0.25))
                idx = int(heat * (len(FIRE) - 1))
                cv.set(x, y, FIRE[max(0, min(len(FIRE) - 1, idx))])

        for x in (4, 6, 8, 10):
            cv.rect(x, 7, x, 13, c("#2a0e05"))

        cv.rect(3, 13, 12, 13, FIRE[1])
    else:
        for x in (4, 6, 8, 10):
            cv.rect(x, 7, x, 13, IRON[2])

        cv.rect(3, 13, 12, 13, IRON[1])

    cv.rect(12, 9, 12, 11, BRASS[3])
    cv.set(12, 9, BRASS[4])
    cv.rivet(2, 2, IRON[5], IRON[1])
    cv.rivet(13, 14, IRON[5], IRON[1])

    cv.save("block/boiler_front_lit.png" if lit else "block/boiler_front.png")


def boiler_top():
    cv = Canvas()

    plate(cv, IRON[3], IRON[4], IRON[1], 31)
    cv.rect(4, 4, 11, 11, IRON[1])
    cv.rect(5, 5, 10, 10, IRON[3])
    cv.rect(5, 5, 10, 5, IRON[5])
    cv.rect(5, 10, 10, 10, IRON[2])
    cv.rect(7, 7, 8, 8, BRASS[3])
    cv.set(7, 7, BRASS[4])

    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        cv.rivet(x, y, IRON[5], IRON[1])

    cv.save("block/boiler_top.png")


def tank_side():
    cv = Canvas()

    for x in range(16):
        t = 1.0 - abs(x - 6.5) / 9.5
        shade = 0.62 + 0.55 * max(0.0, t)

        for y in range(16):
            cv.set(x, y, mul(STEEL[2], shade))

    cv.noise(41, 0.07)

    for y in (3, 12):
        for x in range(16):
            p = cv.get(x, y)
            cv.set(x, y, mul(p, 0.62))
            cv.set(x, y + 1, mul(cv.get(x, y + 1), 1.25))

    for y in (2, 13):
        for x in range(1, 16, 3):
            cv.rivet(x, y, STEEL[5], STEEL[0])

    cv.save("block/tank_side.png")


def tank_top():
    cv = Canvas()

    plate(cv, STEEL[2], STEEL[4], STEEL[0], 51)
    cv.disc(8, 8, 6.0, STEEL[1])
    cv.disc(8, 8, 5.2, STEEL[3])
    cv.disc(7.5, 7.5, 3.4, STEEL[4])
    cv.disc(8, 8, 2.2, c("#a02a22"))
    cv.disc(7.5, 7.5, 1.4, c("#d8493a"))
    cv.rect(7, 8, 8, 8, c("#6e1712"))
    cv.save("block/tank_top.png")


def tank_gauge(level):
    cv = Canvas(4, 16, IRON[1])

    cv.frame(0, 0, 3, 15, IRON[0])
    cv.rect(1, 1, 2, 14, c("#bcd6e6"))
    cv.rect(1, 1, 1, 14, c("#e2f0f8"))

    fill = level * 3

    if fill > 0:
        top = 14 - fill + 1

        for y in range(top, 15):
            cv.set(1, y, WATER[3])
            cv.set(2, y, WATER[2])

        cv.set(1, top, WATER[4])
        cv.set(2, top, WATER[3])

    for y in (3, 6, 9, 12):
        cv.set(0, y, IRON[4])
        cv.set(3, y, IRON[4])

    cv.save("block/tank_gauge_%d.png" % level)


def radiator(lit):
    cv = Canvas()
    base = PAINT[3]

    cv.rect(0, 0, 15, 15, IRON[2])
    cv.rect(0, 2, 15, 13, base)

    for x in range(1, 15):
        phase = (x - 1) % 4
        tone = (PAINT[4], PAINT[3], PAINT[2], PAINT[1])[phase]

        if lit:
            tone = mix(tone, FIRE[3], 0.35 + 0.1 * (3 - phase))

        for y in range(3, 13):
            cv.set(x, y, tone)

    for x in range(1, 15, 4):
        cv.rect(x, 3, x, 12, mix(PAINT[5], FIRE[4], 0.4) if lit else PAINT[5])

    cv.rect(0, 2, 15, 2, PAINT[0])
    cv.rect(0, 13, 15, 13, PAINT[0])
    cv.rect(0, 1, 15, 1, IRON[3])
    cv.rect(0, 14, 15, 14, IRON[1])
    cv.rect(0, 0, 15, 0, IRON[4])
    cv.rect(0, 15, 15, 15, IRON[0])
    cv.rect(0, 3, 0, 12, IRON[2])
    cv.rect(15, 3, 15, 12, IRON[1])

    if lit:
        for x in range(1, 15):
            cv.set(x, 3, mix(cv.get(x, 3), FIRE[4], 0.5))
            cv.set(x, 12, mix(cv.get(x, 12), FIRE[2], 0.4))

    cv.noise(61 + int(lit), 0.05, 1, 3, 14, 12)
    cv.save("block/radiator_on.png" if lit else "block/radiator.png")


def radiator_side():
    cv = Canvas()

    plate(cv, IRON[3], IRON[4], IRON[1], 71)
    cv.rect(2, 2, 13, 13, IRON[2])
    cv.rect(3, 3, 12, 12, IRON[3])
    cv.rect(3, 3, 12, 3, IRON[5])
    cv.rect(3, 12, 12, 12, IRON[1])
    for x, y in ((3, 3), (11, 3), (3, 11), (11, 11)):
        cv.rivet(x, y, IRON[5], IRON[1])
    cv.save("block/radiator_side.png")


def radiator_back():
    cv = Canvas()

    plate(cv, IRON[2], IRON[3], IRON[0], 72)
    cv.save("block/radiator_back.png")


def thermostat(face):
    cv = Canvas()

    if face == "front":
        plate(cv, PAINT[3], PAINT[5], PAINT[0], 81, 0.05)
        cv.rect(2, 2, 13, 9, IRON[0])
        cv.frame(2, 2, 13, 9, IRON[2])
        cv.rect(3, 3, 12, 8, c("#6f8a6a"))
        cv.rect(3, 3, 12, 3, c("#7f9b79"))

        digits = {
            "2": ("###", "..#", "###", "#..", "###"),
            "0": ("###", "#.#", "#.#", "#.#", "###"),
        }

        for i, ch in enumerate("20"):
            ox = 4 + i * 4

            for ry, row in enumerate(digits[ch]):
                for rx, v in enumerate(row):
                    if v == "#":
                        cv.set(ox + rx, 3 + ry, c("#1a2a1a"))

        cv.set(12, 8, c("#1a2a1a"))
        cv.rect(4, 11, 5, 12, IRON[1])
        cv.rect(7, 11, 8, 12, IRON[1])
        cv.rect(10, 11, 11, 12, c("#d8541c"))
        cv.set(10, 11, c("#ff9a52"))
        cv.set(4, 11, IRON[3])
        cv.set(7, 11, IRON[3])
    else:
        plate(cv, PAINT[2], PAINT[4], PAINT[0], 82, 0.05)

    cv.save("block/thermostat_%s.png" % face)


def item_pipe():
    cv = Canvas()

    for i in range(-1, 15):
        x = 1 + i
        y = 14 - i

        for off in range(-1, 2):
            tone = (COPPER[4], COPPER[3], COPPER[1])[off + 1]
            cv.set(x + off, y, tone)
            cv.set(x + off + 1, y, tone)

    for i in (3, 10):
        x = 1 + i
        y = 14 - i
        cv.set(x - 1, y - 1, BRASS[3])
        cv.set(x + 1, y + 1, BRASS[1])
        cv.set(x + 2, y, BRASS[2])
        cv.set(x - 1, y, BRASS[3])
        cv.set(x, y - 1, BRASS[4])
        cv.set(x + 1, y, BRASS[2])

    cv.save("item/pipe.png")


def item_sleeve():
    cv = Canvas()

    cv.disc(8, 8, 6.5, BRASS[1])
    cv.disc(8, 8, 5.6, BRASS[3])
    cv.disc(7.5, 7.5, 4.0, BRASS[4])
    cv.disc(8, 8, 3.2, IRON[0])
    cv.disc(8, 8, 2.4, c("#0b0b0d"))
    cv.ring(8, 8, 5.0, 5.8, BRASS[2])

    for a in (0, 90, 180, 270):
        x = 8 + int(round(math.cos(math.radians(a)) * 5.6))
        y = 8 + int(round(math.sin(math.radians(a)) * 5.6))
        cv.set(x - (1 if x > 8 else 0), y - (1 if y > 8 else 0), IRON[1])

    cv.save("item/pipe_sleeve.png")


def item_screwdriver():
    cv = Canvas()

    for i in range(0, 8):
        cv.set(13 - i, 2 + i, IRON[5])
        cv.set(12 - i, 2 + i, IRON[4])
        cv.set(14 - i, 2 + i, IRON[2])

    cv.set(14, 1, IRON[4])
    cv.set(15, 1, IRON[2])
    cv.set(15, 2, IRON[3])

    for i in range(0, 5):
        x = 5 - i
        y = 10 + i

        cv.set(x, y, c("#d83a22"))
        cv.set(x - 1, y, c("#a82616"))
        cv.set(x + 1, y, c("#f06a4a"))

    cv.set(1, 14, c("#7a1a0e"))
    cv.set(2, 14, c("#7a1a0e"))
    cv.set(7, 8, BRASS[3])
    cv.set(6, 9, BRASS[2])
    cv.set(8, 8, BRASS[1])
    cv.save("item/screwdriver.png")


def gui_base(cv, x0, y0, x1, y1):
    cv.rect(x0, y0, x1, y1, c("#c6c6c6"))
    cv.rect(x0, y0, x1 - 1, y0, c("#ffffff"))
    cv.rect(x0, y0, x0, y1 - 1, c("#ffffff"))
    cv.rect(x0 + 1, y1, x1, y1, c("#555555"))
    cv.rect(x1, y0 + 1, x1, y1, c("#555555"))
    cv.set(x0, y0, c("#c6c6c6"))
    cv.set(x1, y1, c("#c6c6c6"))


def slot(cv, x, y):
    cv.rect(x, y, x + 17, y + 17, c("#8b8b8b"))
    cv.rect(x, y, x + 16, y, c("#373737"))
    cv.rect(x, y, x, y + 16, c("#373737"))
    cv.rect(x + 1, y + 17, x + 17, y + 17, c("#ffffff"))
    cv.rect(x + 17, y + 1, x + 17, y + 17, c("#ffffff"))


def inset(cv, x0, y0, x1, y1, fill):
    cv.rect(x0, y0, x1, y1, fill)
    cv.rect(x0, y0, x1, y0, c("#373737"))
    cv.rect(x0, y0, x0, y1, c("#373737"))
    cv.rect(x0, y1, x1, y1, c("#ffffff"))
    cv.rect(x1, y0, x1, y1, c("#ffffff"))


def gui_boiler():
    cv = Canvas(256, 256)

    gui_base(cv, 0, 0, 175, 165)

    for row in range(3):
        for col in range(9):
            slot(cv, 7 + col * 18, 83 + row * 18)

    for col in range(9):
        slot(cv, 7 + col * 18, 141)

    slot(cv, 25, 47)
    inset(cv, 50, 17, 134, 66, c("#3a3d42"))
    cv.rect(51, 18, 133, 65, c("#2a2d31"))

    for y in range(19, 65, 4):
        cv.rect(52, y, 132, y, c("#303338"))

    inset(cv, 139, 17, 156, 70, c("#1c1e22"))

    for i in range(1, 8):
        y = 18 + i * 6

        cv.rect(139, y, 141, y, c("#6b7078"))

    flame = [
        "......#.......",
        ".....##.......",
        ".....###..#...",
        "....####..##..",
        "...#####.###..",
        "...##########.",
        "..###########.",
        "..############",
        ".#############",
        ".#############",
        ".#############",
        "..###########.",
        "...#########..",
        "....#######...",
    ]

    for y, row in enumerate(flame):
        for x, ch in enumerate(row):
            if ch == "#":
                cv.set(26 + x, 30 + y, c("#4a4d52"))

    for y, row in enumerate(flame):
        for x, ch in enumerate(row):
            if ch == "#":
                t = y / 13.0
                cv.set(176 + x, y, mix(FIRE[5], FIRE[2], t) if y < 9 else mix(FIRE[3], FIRE[1], (y - 9) / 5.0))

    for y in range(52):
        for x in range(16):
            shade = 0.85 + 0.3 * (1.0 - y / 51.0)
            col = mul(WATER[2], shade)

            if x in (0, 15):
                col = mul(col, 0.8)

            if y % 13 == 0:
                col = mul(col, 1.18)

            cv.set(190 + x, y, col)

    cv.save("gui/boiler.png")


def gui_thermostat():
    cv = Canvas(256, 256)

    gui_base(cv, 0, 0, 175, 107)
    inset(cv, 8, 16, 167, 72, c("#2e3b2c"))
    cv.rect(9, 17, 166, 71, c("#6f8a6a"))
    cv.rect(9, 17, 166, 19, c("#7f9b79"))
    cv.save("gui/thermostat.png")


def icon():
    import math

    cv = Canvas(128, 128)
    corner = 16.0

    for y in range(128):
        for x in range(128):
            dx = max(corner - x - 0.5, x + 0.5 - (127 - corner), 0.0)
            dy = max(corner - y - 0.5, y + 0.5 - (127 - corner), 0.0)

            if dx * dx + dy * dy > corner * corner:
                continue

            base = mix(c("#1b2230"), c("#2c3a4d"), y / 127.0)
            glow = max(0.0, 1.0 - math.hypot(x - 64, (y - 104) * 1.4) / 78.0)

            cv.set(x, y, mix(base, c("#d9631a"), glow * 0.55))

    def cylinder(x0, y0, x1, y1, light, dark, vertical=True):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                t = (y - y0) / max(1, y1 - y0) if vertical else (x - x0) / max(1, x1 - x0)
                f = math.sin(math.pi * min(1.0, max(0.0, t * 0.9 + 0.05)))
                cv.set(x, y, mix(dark, light, f ** 1.3))

    cylinder(8, 54, 24, 66, COPPER[4], COPPER[0])
    cylinder(8, 20, 20, 62, COPPER[4], COPPER[0], vertical=False)
    cylinder(104, 54, 120, 66, COPPER[4], COPPER[0])
    cylinder(108, 20, 120, 62, COPPER[4], COPPER[0], vertical=False)

    for y in (28, 44):
        cv.rect(6, y, 22, y + 3, BRASS[3])
        cv.rect(6, y, 22, y, BRASS[4])
        cv.rect(6, y + 3, 22, y + 3, BRASS[0])
        cv.rect(106, y, 122, y + 3, BRASS[3])
        cv.rect(106, y, 122, y, BRASS[4])
        cv.rect(106, y + 3, 122, y + 3, BRASS[0])

    cylinder(22, 40, 106, 100, IRON[5], IRON[1])
    cv.frame(22, 40, 106, 100, IRON[0])

    for x in (40, 88):
        cylinder(x, 40, x + 5, 100, BRASS[4], BRASS[0], vertical=False)
        cv.frame(x, 40, x + 5, 100, BRASS[0])

    for y in (46, 94):
        for x in (28, 34, 94, 100):
            cv.disc(x, y, 1.6, IRON[5])
            cv.set(x - 1, y - 1, PAINT[5])

    cv.rect(50, 66, 78, 96, IRON[0])
    cv.frame(50, 66, 78, 96, BRASS[1])
    cv.frame(51, 67, 77, 95, BRASS[3])
    cv.rect(53, 69, 75, 93, c("#140b08"))

    for y in range(69, 94):
        for x in range(53, 76):
            heat = 1.0 - abs(y - 87) / 18.0 - abs(x - 64) / 22.0 + 0.35
            heat = max(0.0, min(1.0, heat))

            if heat > 0.08:
                cv.set(x, y, FIRE[min(len(FIRE) - 1, int(heat * (len(FIRE) - 1) + 0.5))])

    for x in (58, 64, 70):
        cv.rect(x, 69, x, 93, c("#24100a"))

    cv.rect(53, 90, 75, 93, FIRE[1])
    cv.rect(61, 74, 67, 76, BRASS[4])

    cv.rect(56, 22, 72, 40, IRON[2])
    cylinder(58, 26, 70, 40, IRON[5], IRON[1], vertical=False)
    cv.disc(64, 24, 13.0, BRASS[1])
    cv.disc(64, 24, 11.5, BRASS[3])
    cv.ring(64, 24, 11.0, 12.0, BRASS[4])
    cv.disc(64, 24, 9.5, c("#f3efe0"))
    cv.ring(64, 24, 9.0, 9.8, IRON[1])

    for i in range(11):
        angle = math.radians(210 - i * 24)
        x0 = 64 + math.cos(angle) * 7.0
        y0 = 24 - math.sin(angle) * 7.0
        x1 = 64 + math.cos(angle) * 9.0
        y1 = 24 - math.sin(angle) * 9.0
        steps = 6

        for k in range(steps + 1):
            cv.set(int(x0 + (x1 - x0) * k / steps), int(y0 + (y1 - y0) * k / steps), c("#c0281c") if i >= 9 else IRON[1])

    needle = math.radians(60)

    for k in range(0, 9):
        cv.set(int(64 + math.cos(needle) * k), int(24 - math.sin(needle) * k), c("#c0281c"))

    cv.disc(64, 24, 1.6, IRON[0])

    cv.rect(30, 100, 44, 108, IRON[1])
    cv.rect(84, 100, 98, 108, IRON[1])
    cv.rect(30, 100, 44, 101, IRON[3])
    cv.rect(84, 100, 98, 101, IRON[3])

    cv.save("../../../homeostatic_heating_icon.png")


def pipe_port():
    cv = Canvas()

    cv.disc(8, 8, 7.6, BRASS[0])
    cv.disc(8, 8, 7.0, BRASS[2])
    cv.ring(8, 8, 5.2, 7.0, BRASS[3])
    cv.ring(8, 8, 6.4, 7.0, BRASS[4])
    cv.disc(8, 8, 5.2, COPPER[1])
    cv.disc(8, 8, 4.6, COPPER[3])
    cv.disc(7.6, 7.6, 3.0, COPPER[4])
    cv.disc(8, 8, 3.0, COPPER[2])
    cv.disc(8, 8, 2.0, IRON[0])

    for i in range(8):
        a = i * 3.14159 / 4.0
        cv.set(int(8 + 6.0 * math.cos(a)), int(8 + 6.0 * math.sin(a)), IRON[1])

    cv.save("block/pipe_port.png")


def main():
    boiler_side()
    boiler_front(False)
    boiler_front(True)
    boiler_top()
    tank_side()
    tank_top()

    for level in range(5):
        tank_gauge(level)

    radiator(False)
    radiator(True)
    radiator_side()
    radiator_back()
    pipe_port()
    thermostat("front")
    thermostat("side")
    item_pipe()
    item_sleeve()
    item_screwdriver()
    gui_boiler()
    gui_thermostat()
    icon()


main()
