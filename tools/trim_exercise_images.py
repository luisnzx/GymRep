#!/usr/bin/env python3
"""Trim near-white borders from the exercise images in res/drawable.

The source images are 900x900 JPGs with a white mat/padding baked in. The
app already uses ContentScale.Crop, but the baked padding still shows as a
white frame in thumbnails. This script detects a uniform near-white outer
border and crops to the non-white content bbox. It is idempotent: images
without a white outer border are skipped.

Usage:
    python3 tools/trim_exercise_images.py
"""

from pathlib import Path

from PIL import Image, ImageChops

DRAWABLE_DIR = Path(__file__).resolve().parents[1] / "app" / "src" / "main" / "res" / "drawable"
THRESHOLD = 242
AGGRESSIVE_THRESHOLD = 225
MIN_MARGIN = 8
EDGE = 2


def is_near_white(rgb: tuple[int, int, int]) -> bool:
    r, g, b = rgb
    return r > THRESHOLD and g > THRESHOLD and b > THRESHOLD


def border_is_white(im: Image.Image) -> bool:
    """True when the outer EDGE-pixel frame is uniformly near-white."""
    w, h = im.size
    px = im.load()
    for y in range(h):
        for x in list(range(EDGE)) + list(range(max(EDGE, w - EDGE), w)):
            if not is_near_white(px[x, y]):
                return False
    for x in range(w):
        for y in list(range(EDGE)) + list(range(max(EDGE, h - EDGE), h)):
            if not is_near_white(px[x, y]):
                return False
    return True


def content_bbox(
    im: Image.Image, threshold: int = THRESHOLD
) -> tuple[int, int, int, int] | None:
    """Bounding box of pixels that are not near-white in any channel."""
    r, g, b = im.split()

    def white_channel(channel: Image.Image) -> Image.Image:
        return channel.point(lambda value: 255 if value > threshold else 0)

    white = ImageChops.multiply(
        ImageChops.multiply(white_channel(r), white_channel(g)),
        white_channel(b),
    )
    content = ImageChops.invert(white)
    return content.getbbox()


def main() -> None:
    files = sorted(DRAWABLE_DIR.glob("*.jpg")) + sorted(DRAWABLE_DIR.glob("*.png"))
    if not files:
        raise SystemExit(f"No images found in {DRAWABLE_DIR}")

    trimmed = 0
    skipped = 0
    for path in files:
        with Image.open(path) as opened:
            has_alpha = opened.mode in ("RGBA", "LA") or "transparency" in opened.info
            im = opened.convert("RGBA" if has_alpha else "RGB")
            if not border_is_white(im):
                print(f"SKIP  {path.name}: no near-white outer border")
                skipped += 1
                continue
            bbox = content_bbox(im)
            if bbox is None:
                print(f"SKIP  {path.name}: entirely white")
                skipped += 1
                continue
            if bbox == (0, 0, im.width, im.height):
                print(f"SKIP  {path.name}: no crop needed")
                skipped += 1
                continue
            cropped = im.crop(bbox)
            if path.suffix.lower() == ".png":
                cropped.save(path, optimize=True)
            else:
                cropped.save(path, quality=90, subsampling=2, optimize=True, progressive=True)
            trimmed += 1
            print(f"TRIM  {path.name}: {im.width}x{im.height} -> {cropped.width}x{cropped.height}")

    # Second pass: some images have a light-grey mat (below the strict
    # threshold) that is not a uniform 2px frame. Crop those with a large
    # margin so the thumbnail carries the exercise, not the empty background.
    aggressive = 0
    for path in files:
        with Image.open(path) as opened:
            has_alpha = opened.mode in ("RGBA", "LA") or "transparency" in opened.info
            im = opened.convert("RGBA" if has_alpha else "RGB")
            bbox = content_bbox(im, AGGRESSIVE_THRESHOLD)
            if bbox is None or bbox == (0, 0, im.width, im.height):
                continue
            margins = (
                bbox[0],
                bbox[1],
                im.width - bbox[2],
                im.height - bbox[3],
            )
            if min(margins) <= MIN_MARGIN:
                continue
            cropped = im.crop(bbox)
            if path.suffix.lower() == ".png":
                cropped.save(path, optimize=True)
            else:
                cropped.save(path, quality=90, subsampling=2, optimize=True, progressive=True)
            aggressive += 1
            print(f"CROP  {path.name}: {im.width}x{im.height} -> {cropped.width}x{cropped.height} (light mat)")

    # Verify no image still has a near-white outer frame (content may itself
    # be white at the edge, which is not padding; those are reported separately).
    remaining = []
    for path in files:
        with Image.open(path) as opened:
            im = opened.convert("RGBA" if opened.mode in ("RGBA", "LA") else "RGB")
            if border_is_white(im):
                remaining.append(path.name)
    # Re-encode every JPG at the delivery setting (q90 / 4:2:0), including
    # images that had no white border to trim. This keeps the folder near the
    # original ~6 MB size while preserving the trimmed crops.
    reencoded = 0
    for path in files:
        if path.suffix.lower() != ".jpg":
            continue
        with Image.open(path) as opened:
            has_alpha = opened.mode in ("RGBA", "LA") or "transparency" in opened.info
            im = opened.convert("RGBA" if has_alpha else "RGB")
            if has_alpha:
                # Flatten transparent edges onto the image's own background to
                # keep the JPEG deliverable simple; exercise photos are opaque.
                bg = Image.new("RGBA", im.size, (255, 255, 255, 255))
                im = Image.alpha_composite(bg, im).convert("RGB")
            else:
                im = im.convert("RGB")
            im.save(path, quality=90, subsampling=2, optimize=True, progressive=True)
            reencoded += 1

    print(f"\n{trimmed} trimmed, {aggressive} light-mat cropped, {skipped} skipped, {reencoded} JPEGs re-encoded at q90/4:2:0, {len(files)} total")
    if remaining:
        print("Still has a near-white outer frame (inspect; may be content, not padding):")
        for name in remaining:
            print(f"  {name}")
    else:
        print("Verified: no exercise image has a near-white outer frame.")


if __name__ == "__main__":
    main()