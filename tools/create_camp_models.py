"""Build the small, hand-authored cuboid models used by the camp props."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/gulagcraft/models/item'
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
DISPLAY = {
    'gui': {'rotation': [25, 35, 0], 'scale': [0.8, 0.8, 0.8]},
    'ground': {'translation': [0, 3, 0], 'scale': [0.5, 0.5, 0.5]},
    'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.65, 0.65, 0.65]},
    'firstperson_righthand': {'rotation': [0, -25, 0], 'translation': [1, 2, 0], 'scale': [0.65, 0.65, 0.65]},
}

def box(start, end, material):
    return {'from': start, 'to': end, 'faces': {f: {'texture': '#' + material} for f in FACES}}

models = {
    'balanda': ({'wood': 'minecraft:block/spruce_planks', 'soup': 'minecraft:block/brown_concrete'}, [
        box([4, 1, 4], [12, 2, 12], 'wood'), box([3, 2, 3], [4, 6, 13], 'wood'),
        box([12, 2, 3], [13, 6, 13], 'wood'), box([4, 2, 3], [12, 6, 4], 'wood'),
        box([4, 2, 12], [12, 6, 13], 'wood'), box([4, 2, 4], [12, 5, 12], 'soup')]),
    'canned_sprats': ({'metal': 'minecraft:block/iron_block', 'label': 'minecraft:block/blue_terracotta'}, [
        box([3, 2, 4], [13, 3, 12], 'metal'), box([3, 3, 4], [13, 7, 12], 'label'),
        box([3, 7, 4], [13, 8, 12], 'metal'), box([7, 8, 6], [9, 8.5, 10], 'metal')]),
    'belomor_pack': ({'paper': 'minecraft:block/white_terracotta', 'band': 'minecraft:block/blue_terracotta'}, [
        box([5, 2, 6], [11, 12, 10], 'paper'), box([5, 3, 5.9], [11, 5, 10.1], 'band'),
        box([5, 10, 5.9], [11, 11, 10.1], 'band')]),
}

for name, (textures, elements) in models.items():
    textures['particle'] = next(iter(textures.values()))
    model = {'textures': textures, 'elements': elements, 'display': DISPLAY}
    (ROOT / (name + '.json')).write_text(json.dumps(model, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
