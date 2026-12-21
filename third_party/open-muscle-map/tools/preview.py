#!/usr/bin/env python3
"""ASCII/PNG preview of one Open Muscle Map view, for layout checks."""
import json
import sys
from collections import defaultdict
from PIL import Image, ImageDraw

sys.path.insert(0, "tools")
import build_art as b


def render(sex, view, out_png):
    data = b.load(f"muscle-map/{sex}-map-data.json")
    shapes = [s for s in data["shapes"] if s.get("view") == view]
    # content bounds from the silhouette plus every panel
    xs, ys = [], []
    for s in shapes:
        for poly in b.shape_polys(s):
            xs += [p[0] for p in poly]
            ys += [p[1] for p in poly]
    minx, maxx, miny, maxy = min(xs), max(xs), min(ys), max(ys)
    pad = 20
    W = int(maxx - minx + pad * 2)
    H = int(maxy - miny + pad * 2)
    img = Image.new("RGB", (W, H), (0, 0, 0))
    dr = ImageDraw.Draw(img)

    def draw_shape(s, fill, outline=None):
        for poly in b.shape_polys(s):
            dr.polygon([(x - minx + pad, y - miny + pad) for x, y in poly],
                       fill=fill, outline=outline)

    for s in shapes:
        if "silhouette" in s["id"]:
            draw_shape(s, (55, 58, 52), (140, 145, 130))

    groups = defaultdict(list)
    for s in shapes:
        r = s.get("region")
        if r:
            groups[r["muscleId"]].append(s)
    palette = [
        (220, 90, 80), (90, 150, 220), (110, 190, 110), (230, 180, 70),
        (180, 120, 220), (240, 220, 120), (110, 210, 210), (230, 120, 180),
        (160, 200, 120), (220, 140, 90), (140, 140, 220), (200, 200, 200),
    ]
    for i, (muscle, panels) in enumerate(sorted(groups.items())):
        col = palette[i % len(palette)]
        for s in panels:
            draw_shape(s, col)
    img.save(out_png)
    print(f"{sex}-{view}: canvas {W}x{H} content {minx:.0f},{miny:.0f}..{maxx:.0f},{maxy:.0f}")
    print(f"  muscle groups: {len(groups)}")
    for muscle, panels in sorted(groups.items()):
        print(f"   {muscle:32s} panels={len(panels)}")


def ascii_png(path, width=64):
    im = Image.open(path).convert("L")
    h = int(im.height / im.width * width * 0.48)
    im = im.resize((width, h))
    chars = " .:-=+*#%@"
    p = im.load()
    for y in range(h):
        print("".join(chars[min(9, p[x, y] * 10 // 256)] for x in range(width)))


if __name__ == "__main__":
    sex = sys.argv[1]
    view = sys.argv[2]
    out = f"preview_{sex}_{view}.png"
    render(sex, view, out)
    ascii_png(out)