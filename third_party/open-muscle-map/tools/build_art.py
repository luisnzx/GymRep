#!/usr/bin/env python3
"""Convert Open Muscle Map SVG data into normalized per-view path data.

Source: https://github.com/PerspicaciousGuy/Open-Muscle-Map (MIT, 2026)
The JSON keeps each panel's path in a local coordinate system plus an affine
transform. This script bakes the transform into the path and normalizes each
(sex, view) into a 100 x 178 box so Compose can draw it with one scale.
"""
import json
import re
import sys
from collections import defaultdict

SRC = "muscle-map"


def parse_transform(t):
    tx = ty = 0.0
    sx = sy = 1.0
    for name, args in re.findall(r"(translate|scale|matrix)\(([^)]*)\)", t):
        vals = [float(v) for v in re.split(r"[ ,]+", args.strip()) if v]
        if name == "translate":
            tx, ty = (vals + [0, 0])[:2]
        elif name == "scale":
            if len(vals) == 1:
                sx = sy = vals[0]
            else:
                sx, sy = vals[:2]
        elif name == "matrix":
            a, b, c, d, e, f = vals[:6]
            sx, sy = a, d
            tx, ty = e, f
    return tx, ty, sx, sy


def parse_d(d):
    tokens = re.findall(r"[MCZ]|-?\d+(?:\.\d+)?(?:[eE][-+]?\d+)?", d)
    subs, cur, i, cmd = [], [], 0, None
    while i < len(tokens):
        t = tokens[i]
        if t in "MCZ":
            cmd = t
            i += 1
            if cmd == "Z":
                cur.append(("Z",))
                continue
            if cmd == "M":
                if cur:
                    subs.append(cur)
                cur = [("M", float(tokens[i]), float(tokens[i + 1]))]
                i += 2
            else:
                cur.append(
                    ("C", float(tokens[i]), float(tokens[i + 1]),
                     float(tokens[i + 2]), float(tokens[i + 3]),
                     float(tokens[i + 4]), float(tokens[i + 5])))
                i += 6
        else:
            if cmd != "C":
                raise ValueError("unexpected token " + t)
            cur.append(
                ("C", float(tokens[i]), float(tokens[i + 1]),
                 float(tokens[i + 2]), float(tokens[i + 3]),
                 float(tokens[i + 4]), float(tokens[i + 5])))
            i += 6
    if cur:
        subs.append(cur)
    return subs


def apply(sub, tx, ty, sx, sy):
    out = []
    for p in sub:
        if p[0] == "Z":
            out.append(p)
        elif p[0] == "M":
            out.append(("M", tx + sx * p[1], ty + sy * p[2]))
        elif p[0] == "C":
            out.append(("C", tx + sx * p[1], ty + sy * p[2],
                        tx + sx * p[3], ty + sy * p[4],
                        tx + sx * p[5], ty + sy * p[6]))
    return out


def path_data(subs):
    parts = []
    for sub in subs:
        for p in sub:
            if p[0] == "Z":
                parts.append("Z")
            elif p[0] == "M":
                parts.append(f"M{p[1]:.3f} {p[2]:.3f}")
            else:
                parts.append(
                    f"C{p[1]:.3f} {p[2]:.3f} {p[3]:.3f} {p[4]:.3f} {p[5]:.3f} {p[6]:.3f}")
    return "".join(parts)


def flatten(sub, steps=10):
    pts = []
    for p in sub:
        if p[0] == "M":
            pts.append((p[1], p[2]))
        elif p[0] == "C":
            x0, y0 = pts[-1]
            c1x, c1y, c2x, c2y, x, y = p[1:]
            for i in range(1, steps + 1):
                t = i / steps
                u = 1 - t
                pts.append((
                    u*u*u*x0 + 3*u*u*t*c1x + 3*u*t*t*c2x + t*t*t*x,
                    u*u*u*y0 + 3*u*u*t*c1y + 3*u*t*t*c2y + t*t*t*y,
                ))
    return pts


def shape_polys(s):
    tx, ty, sx, sy = parse_transform(s["transform"])
    polys = []
    for p in s["paths"]:
        for sub in parse_d(p["d"]):
            pts = flatten(apply(sub, tx, ty, sx, sy))
            if len(pts) >= 3:
                polys.append(pts)
    return polys


def load(fname):
    with open(fname, encoding="utf-8") as fh:
        return json.load(fh)


def main():
    sex = sys.argv[1] if len(sys.argv) > 1 else "male"
    data = load(f"{SRC}/{sex}-map-data.json")
    shapes = data["shapes"]

    for view in ("front", "rear"):
        vs = [s for s in shapes if s.get("view") == view]
        if not vs:
            continue
        xs, ys = [], []
        for s in vs:
            for poly in shape_polys(s):
                xs += [p[0] for p in poly]
                ys += [p[1] for p in poly]
        print(f"{sex}-{view}: shapes={len(vs)} bounds x={min(xs):.1f}..{max(xs):.1f} "
              f"y={min(ys):.1f}..{max(ys):.1f}")

        sil = [s for s in vs if "silhouette" in s["id"]]
        if sil:
            xs2, ys2 = [], []
            for s in sil:
                for poly in shape_polys(s):
                    xs2 += [p[0] for p in poly]
                    ys2 += [p[1] for p in poly]
            print(f"  silhouette bounds x={min(xs2):.1f}..{max(xs2):.1f} "
                  f"y={min(ys2):.1f}..{max(ys2):.1f}")


if __name__ == "__main__":
    main()