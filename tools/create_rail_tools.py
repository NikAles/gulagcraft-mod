"""Create 1.21.1 model, recipe and language assets for the track tools."""
import json
from pathlib import Path

root = Path(__file__).resolve().parents[1] / 'src/main/resources'
assets = root / 'assets/gulagcraft'
faces = ('north', 'south', 'east', 'west', 'up', 'down')
def box(a, b, tex):
    return {'from': a, 'to': b, 'faces': {f: {'texture': '#' + tex} for f in faces}}

display = {'gui': {'rotation':[25,35,0], 'scale':[0.85,0.85,0.85]},
           'thirdperson_righthand': {'rotation':[0,0,0], 'translation':[0,2,1], 'scale':[0.8,0.8,0.8]},
           'firstperson_righthand': {'rotation':[0,-20,8], 'translation':[1,3,0], 'scale':[0.8,0.8,0.8]},
           'ground': {'translation':[0,3,0], 'scale':[0.5,0.5,0.5]}}
models = {
  'track_hammer': [box([7,0,7],[9,11,9],'wood'), box([6.7,1,6.7],[9.3,3,9.3],'dark'),
                   box([3,10,6],[13,13,10],'steel'), box([2,10.5,6.5],[3,12.5,9.5],'dark'),
                   box([13,10.5,6.5],[14,12.5,9.5],'dark'), box([6.6,10,5.8],[9.4,13,10.2],'dark')],
  'track_wrench': [box([7,1,7],[9,11,9],'steel'), box([6.5,1,6.5],[9.5,3,9.5],'dark'),
                   box([6,10,6.5],[10,12,9.5],'steel'), box([4,11,6.5],[6,15,9.5],'steel'),
                   box([10,11,6.5],[12,15,9.5],'steel'), box([4,10,6.5],[12,11,9.5],'steel')],
}
for name, elements in models.items():
    model = {'textures': {'wood':'minecraft:block/stripped_spruce_log','steel':'minecraft:block/iron_block',
                          'dark':'minecraft:block/deepslate_tiles','particle':'minecraft:block/iron_block'},
             'elements':elements,'display':display}
    (assets / 'models/item' / (name + '.json')).write_text(json.dumps(model, indent=2)+'\n', encoding='utf-8')
    recipe = {'type':'minecraft:crafting_shaped','pattern':[' I ',' S '],
              'key':{'I':{'item':'minecraft:iron_ingot'},'S':{'item':'minecraft:stick'}},
              'result':{'id':'gulagcraft:'+name,'count':1}}
    if name == 'track_wrench': recipe['pattern'] = ['I I',' I ',' S ']
    else: recipe['pattern'] = ['III',' S ',' S ']
    dest = root / 'data/gulagcraft/recipe' / (name + '.json')
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(json.dumps(recipe, indent=2)+'\n', encoding='utf-8')
for lang, names in {'ru_ru':('Путевой молоток','Путевой ключ'), 'en_us':('Track hammer','Track wrench')}.items():
    path=assets/'lang'/f'{lang}.json'
    data=json.loads(path.read_text(encoding='utf-8'))
    data['item.gulagcraft.track_hammer'], data['item.gulagcraft.track_wrench'] = names
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
