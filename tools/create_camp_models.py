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

# Objects are built from thin cuboids, with the authored icon kept on the front
# of paper items. These are 1.21.1 item models, not 1.21.4 item definitions.
models.update({
    'chifir': ({'cup': 'minecraft:block/iron_block', 'tea': 'minecraft:block/brown_concrete'}, [
        box([4, 1, 5], [12, 2, 11], 'cup'), box([4, 2, 5], [5, 9, 11], 'cup'),
        box([11, 2, 5], [12, 9, 11], 'cup'), box([5, 2, 5], [11, 9, 6], 'cup'),
        box([5, 2, 10], [11, 9, 11], 'cup'), box([5, 2, 6], [11, 7, 10], 'tea'),
        box([12, 4, 6], [14, 8, 7], 'cup'), box([13, 4, 7], [14, 5, 10], 'cup'), box([13, 7, 7], [14, 8, 10], 'cup')]),
    'handcuffs': ({'iron': 'minecraft:block/iron_block'}, [
        box([1, 3, 7], [6, 4, 9], 'iron'), box([1, 8, 7], [6, 9, 9], 'iron'),
        box([1, 4, 7], [2, 8, 9], 'iron'), box([5, 4, 7], [6, 8, 9], 'iron'),
        box([10, 3, 7], [15, 4, 9], 'iron'), box([10, 8, 7], [15, 9, 9], 'iron'),
        box([10, 4, 7], [11, 8, 9], 'iron'), box([14, 4, 7], [15, 8, 9], 'iron'),
        box([6, 5, 7.5], [10, 6, 8.5], 'iron')]),
    'ushanka_hat': ({'fur': 'minecraft:block/brown_terracotta', 'trim': 'minecraft:block/gray_wool'}, [
        box([3, 5, 4], [13, 11, 12], 'fur'), box([2, 3, 4], [4, 8, 12], 'trim'),
        box([12, 3, 4], [14, 8, 12], 'trim'), box([4, 7, 3], [12, 11, 5], 'trim')]),
    'prison_robe': ({'cloth': 'minecraft:block/gray_wool', 'belt': 'minecraft:block/brown_terracotta'}, [
        box([4, 4, 6], [12, 12, 10], 'cloth'), box([2, 5, 6], [4, 11, 10], 'cloth'),
        box([12, 5, 6], [14, 11, 10], 'cloth'), box([4, 5, 5.8], [12, 6, 10.2], 'belt')]),
    'red_star_medal': ({'metal': 'minecraft:block/gold_block', 'red': 'minecraft:block/red_terracotta'}, [
        box([6, 3, 7], [10, 11, 9], 'red'), box([3, 5, 7], [13, 9, 9], 'red'),
        box([5, 4, 7], [11, 10, 9], 'red'), box([7, 10, 7], [9, 13, 9], 'metal')]),
})

for name in ('collectivization_decree', 'food_coupon', 'labor_day', 'leaflet', 'vorkuta_ticket'):
    models[name] = ({'paper': 'gulagcraft:item/' + name}, [box([0, 0, 7.5], [16, 16, 8.5], 'paper')])

for name, (textures, elements) in models.items():
    textures['particle'] = next(iter(textures.values()))
    model = {'textures': textures, 'elements': elements, 'display': DISPLAY}
    (ROOT / (name + '.json')).write_text(json.dumps(model, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
