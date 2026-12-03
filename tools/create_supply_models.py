"""Geometry for the material rack, mine brace and individual carried parts."""
import json
from pathlib import Path

root = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/gulagcraft'
faces = ('north','south','east','west','up','down')
def box(a,b,tex):
    return {'from':a,'to':b,'faces':{f:{'texture':'#'+tex} for f in faces}}
textures = {'wood':'minecraft:block/stripped_spruce_log','dark':'minecraft:block/spruce_planks',
            'metal':'minecraft:block/iron_block','bolt':'minecraft:block/polished_blackstone',
            'particle':'minecraft:block/spruce_planks'}
models = {
 'supply_crate': [box([0,0,0],[16,1,16],'dark'), box([0,15,0],[16,16,16],'dark'),
   box([0,1,0],[1,15,16],'wood'),box([15,1,0],[16,15,16],'wood'),box([1,1,15],[15,15,16],'dark'),
   box([1,5,0],[15,6,15],'dark'),box([1,10,0],[15,11,15],'dark'),
   box([2,1,2],[14,3,6],'wood'),box([2,3,7],[14,5,11],'wood'),
   box([2,6,3],[14,8,5],'metal'),box([2,8,8],[14,10,10],'metal'),
   box([4,11,4],[12,14,11],'bolt'),box([6,14,6],[10,15,9],'metal')],
 'mine_support': [box([1,0,1],[4,16,4],'wood'),box([12,0,1],[15,16,4],'wood'),
   box([1,13,1],[15,16,4],'wood'),box([0,0,0],[5,2,5],'bolt'),box([11,0,0],[16,2,5],'bolt'),
   box([3,10,1],[6,13,4],'dark'),box([10,10,1],[13,13,4],'dark')],
}
shell = [box([0,0,0],[16,1,16],'dark'),box([0,15,0],[16,16,16],'dark'),
         box([0,1,0],[1,15,16],'wood'),box([15,1,0],[16,15,16],'wood'),box([1,1,15],[15,15,16],'dark')]
models['sleeper_crate'] = shell + [box([2,y,3],[14,y+2,12],'wood') for y in (2,5,8,11)]
models['rail_crate'] = shell + [box([2,y,3],[14,y+1,5],'metal') for y in (2,5,8,11)] + [box([2,y,9],[14,y+1,11],'metal') for y in (3,6,9,12)]
models['fastener_crate'] = shell + [box([2,2,2],[14,4,14],'bolt'),box([3,4,3],[13,11,13],'wood'),box([4,11,4],[12,14,12],'metal')]
for name, elements in models.items():
    (root/'models/block'/f'{name}.json').write_text(json.dumps({'textures':textures,'elements':elements},indent=2)+'\n')
    (root/'blockstates'/f'{name}.json').write_text(json.dumps({'variants':{'':{'model':'gulagcraft:block/'+name}}},indent=2)+'\n')
display={'gui':{'rotation':[25,35,0],'scale':[0.65,0.65,0.65]},
 'thirdperson_righthand':{'rotation':[0,0,65],'translation':[0,3,0],'scale':[0.75,0.75,0.75]},
 'firstperson_righthand':{'rotation':[0,-20,45],'translation':[1,3,0],'scale':[0.7,0.7,0.7]},
 'ground':{'translation':[0,3,0],'scale':[0.4,0.4,0.4]}}
items={
 'carry_sleeper':[box([-3,6,6],[19,10,10],'wood'),box([0,6,5.7],[2,10,10.3],'bolt'),box([14,6,5.7],[16,10,10.3],'bolt')],
 'carry_rail':[box([-4,6,6],[20,7,10],'metal'),box([-4,7,7],[20,9,9],'metal'),box([-4,9,6.5],[20,10,9.5],'metal')],
 'carry_nails':[box([3,2,4],[13,4,12],'wood'),box([3,4,4],[4,9,12],'wood'),box([12,4,4],[13,9,12],'wood'),
   box([4,4,4],[12,9,5],'wood'),box([4,4,11],[12,9,12],'wood'),box([5,5,6],[11,7,10],'bolt'),
   box([5,7,6],[11,7.5,7],'metal'),box([5,7,9],[11,7.5,10],'metal')],
}
for name, elements in items.items():
    (root/'models/item'/f'{name}.json').write_text(json.dumps({'textures':textures,'elements':elements,'display':display},indent=2)+'\n')
for lang, names in {'ru_ru':('Шпала','Рельс','Ящик креплений','Ящик снабжения','Шахтная крепь'),
                    'en_us':('Sleeper','Rail','Fasteners','Supply rack','Mine support')}.items():
    path=root/'lang'/f'{lang}.json'
    data=json.loads(path.read_text(encoding='utf-8'))
    for key,val in zip(('item.gulagcraft.carry_sleeper','item.gulagcraft.carry_rail','item.gulagcraft.carry_nails',
                        'block.gulagcraft.supply_crate','block.gulagcraft.mine_support'),names): data[key]=val
    path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
