#!/usr/bin/env python3
"""Export Open Muscle Map SVG panels to a normalized Kotlin data file.

Each (sex, view) is normalized to a 100 x 178 box using the silhouette bounds,
so the muscle paths stay aligned with the body outline. Muscle IDs from the SVG
are mapped to the app's Muscle enum names; panels that share a muscle are
unioned into one path.
"""
import argparse
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import svg_art2 as svg

# App Muscle enum name -> Open Muscle Map panel IDs. FOREARM/ABDUCTORS are
# view-specific because the front and rear SVGs use different panel names.
BASE_MAP = {
    "CHEST": ["pectoralis_major"],
    "LAT": ["latissimus_dorsi"],
    "TRAP": ["trapezius"],
    "DELFRONT": ["anterior_deltoid"],
    "DELLAT": ["lateral_deltoid"],
    "DELREAR": ["posterior_deltoid"],
    "BICEPS": ["biceps_brachii", "brachialis"],
    "TRICEPS": ["triceps_brachii"],
    "QUAD": ["rectus_femoris", "vastus_lateralis", "vastus_medialis"],
    "HAM": ["biceps_femoris", "medial_hamstrings"],
    "GLUTES": ["gluteus_maximus"],
    "ADDUCTORS": ["hip_adductors"],
    "CALVES": ["gastrocnemius", "soleus"],
    "ABS": ["rectus_abdominis"],
    "OBLIQUES": ["external_oblique"],
    "LOWER_BACK": ["erector_spinae"],
}

VIEW_MAP = {
    "front": {
        "FOREARM": ["forearm_flexors"],
        "ABDUCTORS": ["tensor_fasciae_latae"],
    },
    "rear": {
        "FOREARM": ["forearm_extensors"],
        "ABDUCTORS": ["gluteus_medius"],
    },
}


def fmt(v: float) -> str:
    s = f"{v:.2f}".rstrip("0").rstrip(".")
    return "0" if s in ("-0", "") else s


def serialize(subs) -> str:
    parts = []
    for sub in subs:
        if not sub:
            continue
        parts.append("M" + fmt(sub[0][1]) + " " + fmt(sub[0][2]))
        for p in sub[1:]:
            if p[0] == "Z":
                parts.append("Z")
            else:
                parts.append("C" + " ".join(fmt(v) for v in p[1:]))
    return "".join(parts)


def transform_subs(subs, m):
    return svg.apply_matrix(subs, m)


def muscle_map(view: str):
    result = {k: list(v) for k, v in BASE_MAP.items()}
    result.update(VIEW_MAP[view])
    return result


def build_view(sex: str, view: str):
    shapes = svg.read_svg(f"muscle-map/{sex}-muscle-map.svg")
    sil = [s for s in shapes if "silhouette" in s["id"] and s["id"].startswith(f"{sex}-{view}")]
    panels = [s for s in shapes if s["muscleId"] and s["view"] == view]
    if len(sil) != 1:
        raise RuntimeError(f"{sex} {view}: expected 1 silhouette, got {len(sil)}")

    wanted = muscle_map(view)
    by_id: dict[str, list] = {}
    for s in panels:
        by_id.setdefault(s["muscleId"], []).append((s["subs"], s["matrix"]))

    muscles = {}
    missing = []
    for muscle, ids in wanted.items():
        subs = []
        for mid in ids:
            if mid not in by_id:
                missing.append(mid)
                continue
            for panel_subs, panel_m in by_id[mid]:
                subs.extend(svg.apply_matrix(panel_subs, panel_m))
        if subs:
            muscles[muscle] = subs

    # Normalize the silhouette plus every mapped panel to 100 x 178.
    all_shapes = [{"subs": sil[0]["subs"], "matrix": sil[0]["matrix"]}]
    for subs in muscles.values():
        all_shapes.append({"subs": subs, "matrix": (1, 0, 0, 1, 0, 0)})
    min_x, min_y, max_x, max_y = svg.bounds(all_shapes)
    width, height = max_x - min_x, max_y - min_y
    scale = min(96.0 / width, 176.0 / height)
    off_x = (100.0 - width * scale) / 2.0 - min_x * scale
    off_y = (178.0 - height * scale) / 2.0 - min_y * scale
    norm = (scale, 0.0, 0.0, scale, off_x, off_y)

    out_sil = serialize(transform_subs(sil[0]["subs"], svg.multiply(norm, sil[0]["matrix"])))
    out_muscles = {name: serialize(transform_subs(subs, norm)) for name, subs in muscles.items()}
    return out_sil, out_muscles, missing


def kotlin_string(value: str, indent: str = "        ") -> str:
    chunks = [value[i:i + 1200] for i in range(0, len(value), 1200)]
    if len(chunks) == 1:
        return '"' + chunks[0] + '"'
    return "(\n" + indent + " +\n".join(indent + '"' + c + '"' for c in chunks) + "\n" + indent + ")"


def emit(sex: str, view: str, sil: str, muscles: dict, missing: list) -> str:
    lines = []
    lines.append(f"    internal val {sex}{view.capitalize()} = ViewArt(")
    lines.append("        silhouette = " + kotlin_string(sil) + ",")
    lines.append("        muscles = mapOf(")
    for name in sorted(muscles):
        lines.append(f"            \"{name}\" to " + kotlin_string(muscles[name], "                ") + ",")
    lines.append("        )")
    lines.append("    )")
    if missing:
        print(f"WARNING {sex} {view}: missing panels {missing}", file=sys.stderr)
    return "\n".join(lines)


HEADER = """package com.example.gymtracker.ui

/**
 * Anatomical muscle-map artwork.
 *
 * Derived from Open Muscle Map (https://github.com/PerspicaciousGuy/Open-Muscle-Map),
 * MIT License, Copyright (c) 2026 PerspicaciousGuy. The upstream SVG is split into
 * per-muscle panels; this file bakes the group and path transforms, unions panels
 * that belong to one app muscle, and normalizes each (sex, view) to 100 x 178 so
 * the silhouette and every region share one coordinate space. See
 * IMAGE_ATTRIBUTIONS.md for the full MIT notice.
 *
 * Path data uses M/C/Z commands only. Coordinates are normalized, not baked to
 * pixels, so the map stays crisp at any canvas size.
 */

internal object MuscleMapArt {
    data class ViewArt(
        val silhouette: String,
        val muscles: Map<String, String>
    )

"""

FOOTER = """}

internal fun muscleMapArt(sex: String, back: Boolean): MuscleMapArt.ViewArt? = when {
    sex == "female" && !back -> MuscleMapArt.femaleFront
    sex == "female" && back -> MuscleMapArt.femaleRear
    !back -> MuscleMapArt.maleFront
    else -> MuscleMapArt.maleRear
}
"""


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default=os.path.join(
        os.path.dirname(__file__), "..", "..", "..", "app",
        "src", "main_minimal", "java", "com", "example", "gymtracker", "ui",
        "MuscleMapArt.kt"))
    ap.add_argument("--check", action="store_true")
    args = ap.parse_args()

    blocks = []
    for sex in ("male", "female"):
        for view in ("front", "rear"):
            sil, muscles, missing = build_view(sex, view)
            print(f"{sex} {view}: silhouette={len(sil)} chars, muscles={len(muscles)}, "
                  f"path_chars={sum(len(v) for v in muscles.values())}, missing={missing}")
            blocks.append(emit(sex, view, sil, muscles, missing))

    if args.check:
        return

    text = HEADER + "\n".join(blocks) + "\n\n" + FOOTER
    os.makedirs(os.path.dirname(args.out), exist_ok=True)
    with open(args.out, "w", encoding="utf-8") as f:
        f.write(text)
    print(f"wrote {args.out} ({len(text)} bytes)")


if __name__ == "__main__":
    main()