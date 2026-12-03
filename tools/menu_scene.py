# menyusun latar menu 320x180 (diperbesar 4x di game) dari potongan aset Debts in the Depths
# menu_bg: langit, bulan darah, pegunungan, Benteng Hitam; menu_fg: tebing depan (transparan)
from PIL import Image, ImageDraw
import random, sys
D=sys.argv[1]; OUT=sys.argv[2]
random.seed(7)
W,H=320,180
def strip(name,n):
    im=Image.open(D+name).convert('RGBA'); fw=im.width//n
    return [im.crop((i*fw,0,(i+1)*fw,im.height)) for i in range(n)]
brick=strip('Environment/sprBrick.png',3); rock=strip('Environment/sprRock.png',3)
brim=strip('Environment/sprBrimstone.png',3); spikes=strip('Environment/sprPropsInferno.png',3)
NIGHT=(26,31,46); DEEP=(47,25,62); PLUM=(78,26,73); WINE=(123,35,76); RED=(195,60,64); GOLD=(225,168,69); PALE=(239,243,124)
bg=Image.new('RGBA',(W,H),NIGHT+(255,)); d=ImageDraw.Draw(bg)
# langit bertingkat: malam di atas, merah membara di dekat cakrawala
bands=[(0,NIGHT),(46,(33,28,54)),(70,DEEP),(92,(62,26,68)),(108,PLUM),(120,(100,30,74)),(128,WINE)]
for i,(y,c) in enumerate(bands):
    y2=bands[i+1][0] if i+1<len(bands) else H
    d.rectangle((0,y,W,y2),fill=c)
    if i>0:  # dither di perbatasan pita supaya gradasinya halus
        pc=bands[i-1][1]
        for x in range(0,W,2):
            d.point((x+(y//2)%2,y-1),fill=c)
            if random.random()<.25: d.point((x+1,y),fill=pc)
for _ in range(28):
    x,y=random.randrange(W),random.randrange(80)
    d.point((x,y),fill=(196,198,184) if random.random()<.3 else (92,58,111))
# bulan darah
mx,my,mr=262,34,16
d.ellipse((mx-mr-3,my-mr-3,mx+mr+3,my+mr+3),fill=(62,26,68))
d.ellipse((mx-mr,my-mr,mx+mr,my+mr),fill=RED)
d.ellipse((mx-mr+4,my-mr+3,mx+mr-8,my+mr-9),fill=(214,92,80))
for (cx,cy,r) in [(mx+5,my+4,4),(mx-6,my+8,2),(mx+8,my-7,2)]: d.ellipse((cx-r,cy-r,cx+r,cy+r),fill=(160,48,62))
# pegunungan jauh
random.seed(5); pts=[(0,H)]; y=126
for x in range(0,W+6,6):
    y=max(114,min(132,y+random.randint(-6,6))); pts.append((x,y))
pts.append((W,H)); d.polygon(pts,fill=DEEP)
# Benteng Hitam: disusun dari bata ungu lalu digelapkan jadi siluet, jendela menyala
fort=Image.new('RGBA',(W,H),(0,0,0,0))
def tower(x,top,w,bottom=150):
    for yy in range(top,bottom,20):
        for xx in range(x,x+w,20):
            fort.alpha_composite(brick[(xx//20+yy//20)%3],(xx,yy))
    for xx in range(x,x+w,10):  # gerigi benteng
        fort.alpha_composite(brick[0].crop((0,0,6,6)),(xx+2,top-6))
tower(164,70,40); tower(244,62,40); tower(204,92,40); tower(144,104,20); tower(284,100,20)
tower(210,52,28)
fa=fort.load()
for y in range(H):
    for x in range(W):
        r,g,b,a=fa[x,y]
        if a: fa[x,y]=(int(r*.30)+6,int(g*.24)+4,int(b*.36)+10,255)
fd=ImageDraw.Draw(fort)
for (wx,wy) in [(180,84),(260,76),(220,108)]:
    fd.rectangle((wx,wy,wx+3,wy+6),fill=GOLD); fd.rectangle((wx,wy,wx+3,wy+1),fill=PALE)
fd.rectangle((217,128,231,150),fill=(26,10,22)); fd.ellipse((217,122,231,136),fill=(26,10,22))
fd.rectangle((220,132,228,150),fill=WINE)
bg.alpha_composite(fort)
bg.save(OUT+'menu_bg.png')
# tebing depan kiri dan kanan
fg=Image.new('RGBA',(W,H),(0,0,0,0))
def cliff(x0,x1,top):
    for yy in range(top,H,20):
        for xx in range(x0,x1,20):
            t=rock[(xx//20*7+yy//20*3)%3] if yy>top else brim[(xx//20)%3]
            fg.alpha_composite(t,(xx,yy))
cliff(-10,150,148); cliff(270,330,152)
for (x,y,i) in [(24,141,1),(300,146,0)]: fg.alpha_composite(spikes[i],(x,y))
fg.save(OUT+'menu_fg.png')
print('scene ok')
