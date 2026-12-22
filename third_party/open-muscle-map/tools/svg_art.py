#!/usr/bin/env python3
"""Read Open Muscle Map SVGs, including nested path transforms.

The SVG stores each panel as <g transform="..."><path transform="..."/></g>.
The JSON export only keeps the group transform, which shifts the silhouette;
this module composes both transforms so panels and outline line up.
"""
import re
import defusedxml.ElementTree as ET

SVG_NS = "{http://www.w3.org/2000/svg}"


def parse_transform_list(text):
    """Return a 2x3 matrix (a,b,c,d,e,f) for an SVG transform list."""
    m = (1.0, 0.0, 0.0, 1.0, 0.0, 0.0)
    for name, args in re.findall(r"(translate|scale|matrix|rotate)\(([^)]*)\)", text or ""):
        vals = [float(v) for v in re.split(r"[ ,]+", args.strip()) if v]
        if name == "translate":
            tx, ty = (vals + [0, 0])[:2]
            cur = (1, 0, 0, 1, tx, ty)
        elif name == "scale":
            sx, sy = (vals[:2] if len(vals) > 1 else [vals[0], vals[0]])
            cur = (sx, 0, 0, sy, 0, 0)
        elif name == "matrix":
            cur = tuple(vals[:6])
        elif name == "rotate":
            a = vals[0]
            import math
            ca, sa = math.cos(math.radians(a)), math.sin(math.radians(a))
            if len(vals) >= 3:
                cx, cy = vals[1], vals[2]
                cur = (ca, sa, -sa, ca, cx - ca * cx + sa * cy, cy - sa * cx - ca * cy)
            else:
                cur = (ca, sa, -sa, ca, 0, 0)
        else:
            continue
        m = compose(cur, m)
    return m


def compose(m2, m1):
    """Apply m1 first, then m2."""
    a1, b1, c1, d1, e1, f1 = m1
    a2, b2, c2, d2, e2, f2 = m2
    return (
        a2 * a1 + c2 * b1,
        b2 * a1 + d2 * b1,
        a2 * c1 + c2 * d1,
        b2 * c1 + d2 * d1,
        a2 * e1 + c2 * f1 + e2,
        b2 * e1 + d2 * f1 + f2,
    )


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


def apply(sub, m):
    a, b, c, d, e, f = m
    out = []
    for p in sub:
        if p[0] == "Z":
            out.append(p)
        elif p[0] == "M":
            out.append(("M", a * p[1] + c * p[2] + e, b * p[1] + d * p[2] + f))
        elif p[0] == "C":
            out.append(("C",
                        a * p[1] + c * p[2] + e, b * p[1] + d * p[2] + f,
                        a * p[3] + c * p[4] + e, b * p[3] + d * p[4] + f,
                        a * p[5] + c * p[6] + e, b * p[5] + d * p[6] + f))
    return out


def shape_polys(subs, m, steps=10):
    a, b, c, d, e, f = m
    polys = []
    for sub in subs:
        pts = []
        for p in apply(sub, m):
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
        if len(pts) >= 3:
            polys.append(pts)
    return polys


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
        path_el = g.find(SVG_NS + "path")
        if path_el is None:
            continue
        path_m = parse_transform_list(path_el.attrib.get("transform"))
        m = compose(path_m, group_m)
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


def bounds(shapes):
    xs, ys = [], []
    for s in shapes:
        for poly in shape_polys(s["subs"], s["matrix"], steps=6):
            xs += [p[0] for p in poly]
            ys += [p[1] for p in poly]
    return min(xs), min(ys), max(xs), max(ys)


if __name__ == "__main__":
    import sys
    for sex in ("male", "female"):
        for view in ("front", "rear"):
            shapes = read_svg(f"muscle-map/{sex}-muscle-map.svg")
            # The SVG contains both views side by side; filter by data-view.
            shapes = [s for s in shapes if s["view"] == view]
            if not shapes:
                continue
            print(sex, view, "shapes", len(shapes), "bounds", tuple(round(v, 1) for v in bounds(shapes)))
            sil = [s for s in shapes if "silhouette" in s["id"]]
            if sil:
                print("  silhouette", tuple(round(v, 1) for v in bounds(sil)))