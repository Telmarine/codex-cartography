# Edge pin for teammates out of the minimap's range: white dot with a dark rim, tinted in game with the team color.
from PIL import Image, ImageDraw, ImageFont
WHITE=(235,240,245); EDGE=(10,12,14)
def pin(size):
    S=8; N=size*S; im=Image.new("RGBA",(N,N),(0,0,0,0)); d=ImageDraw.Draw(im); c=N/2
    r=N*0.40
    d.ellipse([c-r,c-r,c+r,c+r],fill=EDGE)
    d.ellipse([c-r+N*0.08,c-r+N*0.08,c+r-N*0.08,c+r-N*0.08],fill=WHITE)
    d.ellipse([c-r*0.30,c-r*0.30,c+r*0.30,c+r*0.30],fill=EDGE)
    return im.resize((size,size),Image.LANCZOS)
p16=pin(16); p16.save("arrow_mate_pin_16.png")
sheet=Image.new("RGBA",(300,140),(8,10,12,255))
sheet.alpha_composite(p16.resize((96,96),Image.NEAREST),(20,20))
for i,col in enumerate([(57,255,140),(85,255,255),(255,120,220)]):
    base=p16.copy(); px=base.load()
    for y in range(16):
        for x in range(16):
            r,g,b,a=px[x,y]
            if a: px[x,y]=(r*col[0]//255,g*col[1]//255,b*col[2]//255,a)
    sheet.alpha_composite(base.resize((32,32),Image.NEAREST),(140+i*44,52))
d=ImageDraw.Draw(sheet); f=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf",12)
d.text((20,120),"teammate edge pin (x6) · tinted",font=f,fill=(140,160,150))
sheet.convert("RGB").save("mates_preview.png"); print("ok")
