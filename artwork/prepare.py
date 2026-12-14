from PIL import Image
from pathlib import Path

# Use the three user-selected uploads, not regenerated illustrations.
assets=Path("app/src/main/assets")
assets.mkdir(parents=True,exist_ok=True)
for name in ("earbuds","watch"):
    with Image.open(Path("artwork/approved")/(name+".webp")) as source:
        im=source.convert("RGBA")
        assert im.size==(1254,1254)
        assert im.getchannel("A").getextrema()==(0,255)
        im.save(assets/(name+".png"),optimize=True)
# Android adaptive icon layers use a 108dp viewport. Keep the approved art
# square and centered within the central 72dp mask region, without stretching.
with Image.open("artwork/approved/launcher.webp") as source:
    im=source.convert("RGBA")
    assert im.size==(1254,1254)
    bounds=im.getchannel("A").point(lambda x:255 if x>128 else 0).getbbox()
    assert bounds
    im=im.crop(bounds)
    im.thumbnail((288,288),Image.Resampling.LANCZOS)
    canvas=Image.new("RGBA",(432,432),(15,31,45,255))
    canvas.alpha_composite(im,((432-im.width)//2,(432-im.height)//2))
    out=Path("app/src/main/res/drawable-nodpi")
    out.mkdir(parents=True,exist_ok=True)
    canvas.save(out/"launcher_color.png",optimize=True)
print("Approved product PNGs: 1254x1254; adaptive launcher: 432x432.")
