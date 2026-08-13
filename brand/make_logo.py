"""
Flowra brand mark renderer.

Draws the exact same "momentum cascade + spark" mark used by the adaptive
vector icon, but as crisp anti-aliased PNGs. Everything is rendered at 4x and
downscaled with LANCZOS for smooth edges.

No external assets, fully reproducible. Outputs:
  - brand/flowra_logo.png            (1024, full mark on rounded gradient tile)
  - brand/flowra_logo_transparent.png(1024, mark only, transparent bg)
  - brand/play_store_icon.png        (512,  Play Store listing icon)
  - app/.../mipmap-*/ic_launcher.png + ic_launcher_round.png (all densities)
"""
import math
import os
import numpy as np
from PIL import Image, ImageDraw

SS = 4  # supersampling factor

# ---- palette ---------------------------------------------------------------
GRAD_START = (109, 93, 246)   # #6D5DF6 indigo
GRAD_END = (155, 107, 255)    # #9B6BFF violet
WHITE = (255, 255, 255)
SOFT_WHITE = (234, 230, 255)  # #EAE6FF
ACCENT = (46, 230, 206)       # #2EE6CE teal spark


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def diagonal_gradient(size, c0, c1):
    """Linear gradient along the top-left -> bottom-right diagonal."""
    arr = np.zeros((size, size, 3), dtype=np.float32)
    ys = np.linspace(0, 1, size).reshape(-1, 1)
    xs = np.linspace(0, 1, size).reshape(1, -1)
    t = (xs + ys) / 2.0
    for i in range(3):
        arr[:, :, i] = c0[i] + (c1[i] - c0[i]) * t
    return Image.fromarray(arr.astype(np.uint8), "RGB")


def rounded_mask(size, radius):
    m = Image.new("L", (size, size), 0)
    d = ImageDraw.Draw(m)
    d.rounded_rectangle([0, 0, size - 1, size - 1], radius=radius, fill=255)
    return m


def radial_highlight(size, cx, cy, radius, max_alpha):
    """Soft radial white glow for depth (top-left)."""
    yy, xx = np.mgrid[0:size, 0:size]
    dist = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2)
    a = np.clip(1.0 - dist / radius, 0.0, 1.0) ** 1.6
    alpha = (a * max_alpha).astype(np.uint8)
    glow = Image.new("RGBA", (size, size), (255, 255, 255, 0))
    glow.putalpha(Image.fromarray(alpha, "L"))
    rgb = Image.new("RGB", (size, size), WHITE)
    glow = Image.merge("RGBA", (*rgb.split(), Image.fromarray(alpha, "L")))
    return glow


def draw_mark(draw, s):
    """Draw the mark on a canvas scaled so the 108-unit viewport maps to s px.
    Mirrors ic_launcher_foreground.xml exactly."""
    k = s / 108.0

    def P(x, y):
        return (x * k, y * k)

    # leading accent spark (teal dot)
    cx, cy, r = 32 * k, 36 * k, 7 * k
    draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=ACCENT)

    w = 12 * k  # stroke width
    # capsule = rounded line. PIL: line + round joints via width and round caps
    def capsule(x1, y1, x2, y2, color):
        draw.line([P(x1, y1), P(x2, y2)], fill=color, width=int(round(w)))
        rr = w / 2.0
        for (x, y) in (P(x1, y1), P(x2, y2)):
            draw.ellipse([x - rr, y - rr, x + rr, y + rr], fill=color)

    capsule(46, 36, 80, 36, WHITE)      # top bar (longest)
    capsule(40, 55, 74, 55, WHITE)      # middle bar
    capsule(48, 74, 68, 74, SOFT_WHITE) # bottom bar (shortest)


def make_tile(size, corner_ratio=0.225, with_glow=True):
    """Full mark on a rounded gradient tile."""
    big = size * SS
    grad = diagonal_gradient(big, GRAD_START, GRAD_END).convert("RGBA")
    if with_glow:
        glow = radial_highlight(big, big * 0.28, big * 0.26, big * 0.85, 60)
        grad = Image.alpha_composite(grad, glow)
    # draw mark
    draw = ImageDraw.Draw(grad)
    draw_mark(draw, big)
    # rounded corners (squircle-ish)
    mask = rounded_mask(big, int(big * corner_ratio))
    out = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    out.paste(grad, (0, 0), mask)
    return out.resize((size, size), Image.LANCZOS)


def make_transparent(size):
    big = size * SS
    img = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    draw_mark(draw, big)
    return img.resize((size, size), Image.LANCZOS)


def make_round(size):
    big = size * SS
    grad = diagonal_gradient(big, GRAD_START, GRAD_END).convert("RGBA")
    glow = radial_highlight(big, big * 0.28, big * 0.26, big * 0.85, 60)
    grad = Image.alpha_composite(grad, glow)
    draw = ImageDraw.Draw(grad)
    draw_mark(draw, big)
    mask = Image.new("L", (big, big), 0)
    ImageDraw.Draw(mask).ellipse([0, 0, big - 1, big - 1], fill=255)
    out = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    out.paste(grad, (0, 0), mask)
    return out.resize((size, size), Image.LANCZOS)


ROOT = os.path.dirname(os.path.abspath(__file__))
PROJ = os.path.dirname(ROOT)
RES = os.path.join(PROJ, "app", "src", "main", "res")

# Brand deliverables
make_tile(1024).save(os.path.join(ROOT, "flowra_logo.png"))
make_transparent(1024).save(os.path.join(ROOT, "flowra_logo_transparent.png"))
make_tile(512).save(os.path.join(ROOT, "play_store_icon.png"))
make_tile(192).save(os.path.join(ROOT, "flowra_icon_192.png"))

# Launcher PNG fallbacks (pre-API 26). Square + round.
densities = {
    "mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192,
}
for d, px in densities.items():
    folder = os.path.join(RES, f"mipmap-{d}")
    os.makedirs(folder, exist_ok=True)
    make_tile(px).save(os.path.join(folder, "ic_launcher.png"))
    make_round(px).save(os.path.join(folder, "ic_launcher_round.png"))

print("Logo + icons generated.")
