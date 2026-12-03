"""Paint the eight vanilla moon phases with one coherent relief map."""
from math import cos, hypot, pi, sin, sqrt
from pathlib import Path
from random import Random
from PIL import Image

rng = Random(211946)
tile = 128
atlas = Image.new("RGBA", (tile * 4, tile * 2))
craters = [(rng.uniform(-.88,.88),rng.uniform(-.88,.88),rng.uniform(.028,.17)) for _ in range(52)]
maria = [(-.48,-.35,.35,.86),(.27,-.3,.32,.68),(.48,.12,.24,.45),(-.18,.44,.22,.48)]
for i in range(8):
    angle = i*pi/4
    sun_x, sun_z = -sin(angle), cos(angle)
    for py in range(tile):
        y = (py+.5-tile/2)/(tile*.405)
        for px in range(tile):
            x = (px+.5-tile/2)/(tile*.405)
            r = hypot(x,y)
            if r > 1.016:
                continue
            z = sqrt(max(0,1-r*r))
            light = max(0,x*sun_x+z*sun_z)
            albedo = .79+.058*sin(x*18+y*13)+.028*sin(y*56-x*42)
            for mx,my,size,weight in maria:
                albedo -= weight*.31*max(0,1-hypot(x-mx,y-my)/size)**.55
            relief = 0
            for cx,cy,cr in craters:
                distance = hypot(x-cx,y-cy)/cr
                if distance < .83:
                    albedo -= .15*(1-distance*.7)
                    relief += (cx-x)/cr*.14*sun_x + (cy-y)/cr*.1*sun_z
                elif distance < 1.11:
                    albedo += .17*(1-abs(.97-distance)/.15)
            intensity = max(0,min(1,(max(0, light+relief)**.54)*albedo))
            if i == 4:
                intensity = 0
            edge = max(0,min(1,(1.014-r)*tile*.405))
            alpha = int(edge*min(1,intensity*5.5)*255)
            rgb = tuple(int(min(255,b+intensity*m)) for b,m in ((104,168),(118,157),(134,143)))
            atlas.putpixel((i%4*tile+px,i//4*tile+py), (*rgb,alpha))
atlas.save(Path(__file__).resolve().parents[1]/'src/main/resources/assets/minecraft/textures/environment/moon_phases.png')
