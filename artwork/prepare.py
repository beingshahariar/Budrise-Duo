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
# Remove only empty transparent margins for the earbuds popup. Never resample
# the source: the original 1254px image remains bundled for Home and reset.
with Image.open(assets/"earbuds.png") as im:
    alpha=im.getchannel("A")
    bounds=alpha.point(lambda x:255 if x>=8 else 0).getbbox()
    assert bounds
    left,top,right,bottom=bounds
    pad=16
    box=(max(0,left-pad),max(0,top-pad),min(im.width,right+pad),min(im.height,bottom+pad))
    crop=im.crop(box)
    assert crop.size==(905,1028),crop.size
    crop.save(assets/"earbuds_popup.png",optimize=True)
    print("Popup earbuds native crop:",crop.size,"original unchanged:",im.size)
