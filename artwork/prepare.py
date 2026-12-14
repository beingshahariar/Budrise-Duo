from PIL import Image, ImageFilter
from collections import deque
from pathlib import Path

def cutout(src, dst):
    im=Image.open(src).convert("RGBA")
    w,h=im.size
    pix=im.load()
    seen=set()
    threshold=75 if src.stem=="earbuds" else 145
    chroma=24 if src.stem=="earbuds" else 30
    for y in range(h):
        for x in range(w):
            if (x,y) in seen: continue
            r,g,b,a=pix[x,y]
            if min(r,g,b)<threshold or max(r,g,b)-min(r,g,b)>chroma: continue
            q=deque([(x,y)]);seen.add((x,y));part=[];border=False
            while q:
                u,v=q.popleft();part.append((u,v));border |= u in (0,w-1) or v in (0,h-1)
                for i,j in ((u-1,v),(u+1,v),(u,v-1),(u,v+1)):
                    if not (0<=i<w and 0<=j<h) or (i,j) in seen: continue
                    r,g,b,a=pix[i,j]
                    if min(r,g,b)>=threshold and max(r,g,b)-min(r,g,b)<=chroma:
                        seen.add((i,j));q.append((i,j))
            # Exterior background and substantial enclosed white area (watch strap opening).
            bright=sum(1 for u,v in part if min(pix[u,v][:3])>=225)
            if border or (len(part)>w*h*.012 and bright>len(part)*.7):
                for u,v in part: pix[u,v]=(0,0,0,0)
    alpha=im.getchannel("A")
    assert alpha.getextrema()==(0,255), "Artwork must have genuine transparency"
    box=alpha.getbbox()
    assert box, "No product remaining"
    im=im.crop(box)
    size=max(im.size)
    canvas=Image.new("RGBA",(size+16,size+16),(0,0,0,0))
    canvas.alpha_composite(im,((canvas.width-im.width)//2,(canvas.height-im.height)//2))
    # Resample the existing cutout with Lanczos and lightly refine edges.
    # Do not invent new product details or change colors.
    canvas=canvas.resize((640,640),Image.Resampling.LANCZOS)
    alpha=canvas.getchannel("A")
    refined=canvas.convert("RGB").filter(ImageFilter.UnsharpMask(radius=0.7,percent=45,threshold=4))
    refined.putalpha(alpha)
    refined.save(dst)
    assert Image.open(dst).mode=="RGBA"

dest=Path("app/src/main/assets");dest.mkdir(parents=True,exist_ok=True)
for name in ("earbuds","watch"):
    cutout(Path("artwork")/(name+".webp"),dest/(name+".png"))
