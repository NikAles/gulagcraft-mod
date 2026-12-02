"""Generate a three-block-wide railway with visible work stages for 1.21.1."""
import json
from pathlib import Path

root = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/gulagcraft'
faces = ('north', 'south', 'east', 'west', 'up', 'down')

def cuboid(a, b, material):
    return {'from': a, 'to': b, 'faces': {face: {'texture': '#' + material, 'uv': [0, 0, 16, 16]} for face in faces}}

variants = {}
for part in range(3):
    for step in range(6):
        name = f'rail_work_{part}_{step}'
        variants[f'part={part},step={step}'] = {'model': 'gulagcraft:block/' + name}
        elements = []
        for z in (1, 10) if step >= 1 else ():
            # Sleeper, weathered inset, and metal bearing plates.
            elements += [cuboid([0, 0, z], [16, 2, z + 5], 'wood'),
                         cuboid([0, 2, z + 1], [16, 2.3, z + 4], 'wood_top')]
        if step == 0 and part == 1:
            elements.append(cuboid([5, 0, 5], [11, 0.5, 11], 'plate'))
        if step == 0 and part != 1:
            elements.append(cuboid([6, 0, 6], [10, 0.5, 10], 'wood'))
        if part != 1 and step >= 2:
            x = 7 if part == 0 else 7
            for z in (1, 10):
                elements.append(cuboid([x - 2, 2, z], [x + 4, 2.5, z + 5], 'plate'))
                if step >= 3:
                    for bx in (x - 1.5, x + 2.5):
                        elements.append(cuboid([bx, 2.5, z + 1], [bx + 1, 3.3, z + 2], 'bolt'))
                        elements.append(cuboid([bx, 2.5, z + 3], [bx + 1, 3.3, z + 4], 'bolt'))
                if step >= 4:
                    for bx in (x - 1.5, x + 2.5):
                        elements.append(cuboid([bx, 3.3, z + 1], [bx + 1, 3.8, z + 2], 'bolt'))
            # Web, broad base and worn head make each steel rail a profile.
            elements += [cuboid([x - 1, 2.3, 0], [x + 3, 3, 16], 'plate'),
                         cuboid([x, 3, 0], [x + 2, 4, 16], 'steel'),
                         cuboid([x - 0.5, 4, 0], [x + 2.5, 5, 16], 'steel')]
        model = {'textures': {'wood':'minecraft:block/spruce_log', 'wood_top':'minecraft:block/stripped_spruce_log',
                              'steel':'minecraft:block/iron_block', 'plate':'minecraft:block/deepslate_tiles',
                              'bolt':'minecraft:block/polished_blackstone', 'particle':'minecraft:block/spruce_log'},
                 'elements': elements}
        (root / 'models/block' / (name + '.json')).write_text(json.dumps(model, indent=2) + '\n', encoding='utf-8')
(root / 'blockstates/rail_work.json').write_text(json.dumps({'variants': variants}, indent=2) + '\n', encoding='utf-8')
