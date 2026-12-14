"""Draws the launcher icon, store icon and feature graphic. Run from the Piano folder."""
from PIL import Image, ImageDraw, ImageFont
import os
R='app/src/main/res/'; S=4
def grad(w,h,a=(10,62,96),b=(3,18,31)):
    i=Image.new('RGB',(1,h)); [i.putpixel((0,y),tuple(int(p+(q-p)*y/h) for p,q in zip(a,b))) for y in range(h)]; return i.resize((w,h))
def keys(w,h,n,lit=()):
    i=Image.new('RGBA',(w*S,h*S)); d=ImageDraw.Draw(i); k=w*S/n; r=int(k*.12)
    def rr(x0,y0,x1,y1,c): d.rectangle([x0,y0,x1,y1-r],fill=c); d.rectangle([x0+r,y1-2*r,x1-r,y1],fill=c); d.pieslice([x0,y1-2*r,x0+2*r,y1],90,180,fill=c); d.pieslice([x1-2*r,y1-2*r,x1,y1],0,90,fill=c)
    for j in range(n): rr(j*k+k*.03,0,(j+1)*k-k*.03,h*S,lit[j] if j in lit else (255,255,255,255))
    for j in range(n-1):
        if j%7 not in (2,6): rr((j+1)*k-k*.3,0,(j+1)*k+k*.3,h*S*.6,(20,24,28,255))
    return i.resize((w,h),Image.LANCZOS)
lit={0:(255,182,39,255),2:(31,162,184,255)}
bg=grad(432,432); bg.save(R+'drawable-nodpi/ic_bg.png')
fg=Image.new('RGBA',(432,432)); fg.alpha_composite(keys(196,168,4,lit),(118,132)); fg.save(R+'drawable-nodpi/ic_fg.png')
ic=grad(512,512).convert('RGBA'); ic.alpha_composite(keys(392,340,4,lit),(60,90)); os.makedirs('store',exist_ok=True); ic.convert('RGB').save('store/icon.png')
for n,s in dict(mdpi=48,hdpi=72,xhdpi=96,xxhdpi=144,xxxhdpi=192).items(): os.makedirs(R+'mipmap-'+n,exist_ok=True); ic.resize((s,s),Image.LANCZOS).convert('RGB').save(R+f'mipmap-{n}/ic_launcher.png')
g=grad(1024,500).convert('RGBA'); g.alpha_composite(keys(1024,270,11,{1:lit[0],4:lit[2],6:lit[0]}),(0,230)); g=g.convert('RGB'); d=ImageDraw.Draw(g); g2=g.transpose(Image.FLIP_TOP_BOTTOM)
f='../FourPicOneWord/app/src/main/res/font/roboto_bold.ttf'
for t,z,y,c in (('Piano Play',104,38,'white'),('Play freely. Learn songs.',42,160,(185,217,232))):
    F=ImageFont.truetype(f,z); w=d.textsize(t,font=F)[0]; d.text(((1024-w)/2,y),t,font=F,fill=c)
g.save('store/feature.png')
