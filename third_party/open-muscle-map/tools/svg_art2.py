#!/usr/bin/env python3
"""Read Open Muscle Map SVGs, including nested path transforms.

SVG structure per panel:
  <g transform="translate(x y) scale(s)" data-muscle-id="...">
    <path transform="translate(dx dy)" d="..."/>
  </g>

The rendered point is groupTransform(pathTransform(point)), so the matrices are
composed as group * path. The JSON export omits the child path transform, which
shifts the silhouette; this module reads the SVG directly.
"""
import math
import re
import defusedxml.ElementTree as ET

SVG_NS = "{http://www.w3.org/2000/svg}"

# Matrix layout: x' = a*x + c*y + e; y' = b*x + d*y + f
IDENTITY = (1.0, 0.0, 0.0, 1.0, 0.0, 0.0)


def multiply(a, b):
    """Return a * b (b is applied first)."""
    a1, b1, c1, d1, e1, f1 = a
    a2, b2, c2, d2, e2, f2 = b
    return (
        a1 * a2 + c1 * b2,
        b1 * a2 + d1 * b2,
        a1 * c2 + c1 * d2,
        b1 * c2 + d1 * d2,
        a1 * e2 + c1 * f2 + e1,
        b1 * e2 + d1 * f2 + f1,
    )


def _one(name, vals):
    if name == "translate":
        tx, ty = (vals + [0.0, 0.0])[:2]
        return (1.0, 0.0, 0.0, 1.0, tx, ty)
    if name == "scale":
        if len(vals) == 1:
            sx = sy = vals[0]
        else:
            sx, sy = vals[:2]
        return (sx, 0.0, 0.0, sy, 0.0, 0.0)
    if name == "matrix":
        return tuple(vals[:6])
    if name == "rotate":
        a = math.radians(vals[0])
        ca, sa = math.cos(a), math.sin(a)
        if len(vals) >= 3:
            cx, cy = vals[1], vals[2]
            return (ca, sa, -sa, ca,
                    cx - ca * cx + sa * cy,
                    cy - sa * cx - ca * cy)
        return (ca, sa, -sa, ca, 0.0, 0.0)
    raise ValueError(name)


def parse_transform_list(text):
    """Parse a transform list; SVG applies the rightmost transform first."""
    m = IDENTITY
    for name, args in re.findall(r"(translate|scale|matrix|rotate)\(([^)]*)\)", text or ""):
        vals = [float(v) for v in re.split(r"[ ,]+", args.strip()) if v]
        m = multiply(m, _one(name, vals))
    return m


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
                cur.append(("C", float(tokens[i]), float(tokens[i + 1]),
                            float(tokens[i + 2]), float(tokens[i + 3]),
                            float(tokens[i + 4]), float(tokens[i + 5])))
                i += 6
        else:
            if cmd != "C":
                raise ValueError("unexpected token " + t)
            cur.append(("C", float(tokens[i]), float(tokens[i + 1]),
                        float(tokens[i + 2]), float(tokens[i + 3]),
                        float(tokens[i + 4]), float(tokens[i + 5])))
            i += 6
    if cur:
        subs.append(cur)
    return subs


def apply_matrix(subs, m):
    a, b, c, d, e, f = m
    out = []
    for sub in subs:
        new = []
        for p in sub:
            if p[0] == "Z":
                new.append(p)
            elif p[0] == "M":
                new.append(("M", a * p[1] + c * p[2] + e, b * p[1] + d * p[2] + f))
            elif p[0] == "C":
                new.append(("C",
                            a * p[1] + c * p[2] + e, b * p[1] + d * p[2] + f,
                            a * p[3] + c * p[4] + e, b * p[3] + d * p[4] + f,
                            a * p[5] + c * p[6] + e, b * p[5] + d * p[6] + f))
        out.append(new)
    return out


def flatten(sub, m, steps=10):
    a, b, c, d, e, f = m
    pts = []
    for p in sub:
        if p[0] == "M":
            pts.append((a * p[1] + c * p[2] + e, b * p[1] + d * p[2] + f))
        elif p[0] == "C":
            x0, y0 = pts[-1]
            c1x, c1y, c2x, c2y, x, y = p[1:]
            c1x, c1y = a * c1x + c * c1y + e, b * c1x + d * c1y + f
            c2x, c2y = a * c2x + c * c2y + e, b * c2x + d * c2y + f
            x, y = a * x + c * y + e, b * x + d * y + f
            for i in range(1, steps + 1):
                t = i / steps
                u = 1 - t
                pts.append((
                    u*u*u*x0 + 3*u*u*t*c1x + 3*u*t*t*c2x + t*t*t*x,
                    u*u*u*y0 + 3*u*u*t*c1y + 3*u*t*t*c2y + t*t*t*y,
                ))
    return pts


def shape_polys(subs, m, steps=10):
    polys = []
    for sub in subs:
        pts = flatten(sub, m, steps)
        if len(pts) >= 3:
            polys.append(pts)
    return polys


def bounds(shapes):
    xs, ys = [], []
    for s in shapes:
        for poly in shape_polys(s["subs"], s["matrix"], steps=6):
            xs += [p[0] for p in poly]
            ys += [p[1] for p in poly]
    return min(xs), min(ys), max(xs), max(ys)


def read_svg(path):
    tree = ET.parse(path)
    root = tree.getroot()
    shapes = []
    for g in root.iter(SVG_NS + "g"):
        gid = g.attrib.get("id", "")
        muscle = g.attrib.get("data-muscle-id")
        if not muscle and "silhouette" not in gid:
            continue
        group_m = parse_transform_list(g.attrib.get("transform"))
        paths = list(g.findall(SVG_NS + "path"))
        if not paths:
            continue
        path_el = paths[0]
        path_m = parse_transform_list(path_el.attrib.get("transform"))
        m = multiply(group_m, path_m)
        subs = parse_d(path_el.attrib.get("d", ""))
        shapes.append({
            "id": gid,
            "muscleId": muscle,
            "view": g.attrib.get("data-view", ""),
            "side": g.attrib.get("data-side", ""),
            "subregion": g.attrib.get("data-subregion", "") or None,
            "matrix": m,
            "subs": subs,
        })
    return shapes


if __name__ == "__main__":
    shapes = read_svg("muscle-map/male-muscle-map.svg")
    pec = next(s for s in shapes if s["id"] == "male-front-left-pectoralis_major-01")
    print("pec matrix", pec["matrix"])
    print("pec origin", (pec["matrix"][4], pec["matrix"][5]))
    for sex in ("male", "female"):
        for view in ("front", "rear"):
            all_shapes = read_svg(f"muscle-map/{sex}-muscle-map.svg")
            sel = [s for s in all_shapes if s["view"] == view]
            sil = [s for s in all_shapes if "silhouette" in s["id"] and s["id"].startswith(sex + "-" + view)]
            print(sex, view, "panels", len(sel), "sil", len(sil),
                  "bounds", tuple(round(v, 1) for v in bounds(sel + sil)))