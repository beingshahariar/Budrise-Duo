# Artwork sources

The current source files are `approved/earbuds.webp` and `approved/watch.webp`, both 1254 × 1254, verified by `SHA256SUMS`. `approved/launcher.webp` is the retained previous premium raster icon, not used for the v1.0.6 launcher. The smaller root WebP images are historical source assets.

Run `python3 artwork/prepare.py` from the repository root after verifying the checksums. It produces the two original-resolution PNGs and the native 905 × 1028 earbuds popup crop. The current launcher is vector XML in Android resources, not a generated raster.
