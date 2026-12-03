"""Build the camp NPC geometry and texture atlases. Run with Python (Pillow).
Run the same file with Blender -b -t 6 -P to save the editable lineup and render it.
"""
from pathlib import Path
import math
import random

ROOT = Path(__file__).resolve().parents[1]
ROLES = ('prisoner', 'shtefanov', 'camp_vendor', 'warden_guard')
SWATCHES = ('coat', 'shade', 'quilt', 'fur', 'leather', 'boot', 'steel', 'brass', 'red', 'canvas', 'trim', 'skin')
PALETTES = (
    ('555946','383d32','646651','302f29','4e3b2c','292923','737875','a28a56','74453a','8f8264','ad9b72','ad866b'),
    ('494950','302f38','5e5d65','262732','533d33','302c31','707d7d','988360','594036','726052','b1a080','b88c72'),
    ('686453','494538','776d5b','383227','604936','2d2924','777d75','b39455','773c34','aa9473','c1ad86','b98c70'),
    ('474d45','282d2b','53594f','26292b','372a23','1d201f','828580','ae9056','82312b','5b5546','916747','a57c63'),
)
PIVOTS = {'head':(0,0,0), 'body':(0,0,0), 'right_arm':(-5,2,0), 'left_arm':(5,2,0),
          'right_leg':(-1.9,12,0), 'left_leg':(1.9,12,0)}

def design(role):
    pieces = []
    def part(bone, name, mat, xyz, size, rotation=(0,0,0)):
        pieces.append((bone,name,mat,xyz,size,rotation))
    def head(*x): part('head',*x)
    def body(*x): part('body',*x)
    guard = role == 3
    width = 9.6 if guard else 8.4
    head('face', 'portrait', (-4,-8,-4),(8,8,8))
    if role != 1:
        head('nose','skin',(-.53,-4.38,-4.05),(1.06,1.66,.64))
        for side in (-1,1):
            head('ear_'+str(side),'skin',(side*4-.38,-4.48,-.7),(.76,1.7,1.4))
    if guard:
        head('cap_band','leather',(-4.4,-8.6,-4.3),(8.8,2,8.6))
        head('cap_crown','coat',(-5,-10.4,-4.8),(10,2.1,9.7))
        head('cap_welt','red',(-4.8,-8.9,-4.65),(9.6,.4,9.3))
        head('visor','boot',(-4.15,-7.5,-7),(8.3,.55,3.3),(12,0,0))
        head('cockade','brass',(-.65,-9.35,-4.95),(1.3,1.35,.45))
        head('cockade_center','red',(-.27,-9.05,-5.03),(.54,.69,.16))
        head('visor_lip','leather',(-3.7,-6.93,-6.77),(7.4,.28,1.15),(12,0,0))
        head('turned_collar','fur',(-4.5,-1.7,2.6),(9,2.4,2))
        head('jaw','skin',(-3.2,-1.8,-3.86),(6.4,2.05,6.3))
        head('scarf','fur',(-3.6,-.68,-3.2),(7.2,1.95,6.4))
        for side in (-1,1):
            head('visor_hinge_'+str(side),'brass',(side*4.33-.25,-7.72,-3.25),(.5,.52,.62))
            head('temple_'+str(side),'shade',(side*3.7-.32,-6.37,-3.32),(.64,2.42,1.57))
    else:
        head('cap_crown','fur',(-4.35,-9.6,-4.35),(8.7,2.7,8.7))
        head('cap_fold','shade',(-4.2,-8.35,-4.6),(8.4,1.4,.8))
        if role == 0:
            head('fur_flap','quilt',(-3.6,-8.6,-4.85),(7.2,2.1,1.4))
            for side in (-1,1):
                head('ear_flap_'+str(side),'fur',(side*4.25-.65,-7.2,-3.1),(1.3,5,5.8),(0,0,side*9))
                head('tie_'+str(side),'trim',(side*4.55-.23,-2.9,-2.65),(.46,3.4,.45),(8,0,side*8))
        elif role == 1:
            for i in range(9):
                head('knit_rib_'+str(i),'quilt',(-3.7+.87*i,-8.3,-4.64),(.28,1.2,.25))
        else:
            head('headscarf_knot','canvas',(2.8,-5,3.8),(2.3,2.25,1.8),(8,0,30))
            head('scarf_tail','canvas',(3.0,-3.95,4.0),(1.7,4.8,.8),(20,0,-22))
    body('padded_torso','coat',(-width/2,0,-2.6),(width,8.6,5.2))
    body('coat_skirt_front','shade',(-width/2-.2,8.1,-2.8),(width+.4,4.0 if guard else 3.5,1.45))
    body('coat_skirt_back','coat',(-width/2-.2,8.1,1.3),(width+.4,4.0 if guard else 3.5,1.5))
    for side in (-1,1):
        x = side*2.55
        body('collar_'+str(side),'fur',(x-1.45,-.45,-3.02),(2.9,2.2,1.4),(0,0,side*18))
        body('patch_pocket_'+str(side),'shade',(x-1.28,5.3,-2.98),(2.55,2.75,.64))
        body('pocket_flap_'+str(side),'quilt',(x-1.37,5.1,-3.2),(2.75,.7,.67))
        for i in range(3):
            body('quilt_'+str(side)+'_'+str(i),'quilt',(side*(1.05+i*1.07)-.11,2,-2.7),(.22,3,.25))
    body('placket','shade',(-.35,1.75,-2.87),(.7,8,.49))
    for i in range(4):
        body('button_'+str(i),'brass' if guard else 'trim',(-.13,2.6+1.62*i,-3.17),(.38,.38,.32))
    if role in (0,1):
        body('registration_patch','canvas',(1.14,2.48,-3.04),(2.25,1.3,.41))
        for i in range(3):
            body('number_mark_'+str(i),'shade',(1.42+.53*i,2.72,-3.54),(.24,.75,.17))
    if role == 1:
        body('satchel','leather',(2.7,6.3,-.35),(3,4.8,3.05))
        body('satchel_flap','trim',(2.65,6.16,-.63),(3.1,1.25,3.48))
    if guard or role == 1:
        body('diagonal_strap','leather',(-.54,.9,-3.37),(1.08,9.2,.47),(0,0,-33))
    if guard:
        body('belt','leather',(-5,7.6,-2.96),(10,1.2,5.92))
        body('buckle','brass',(-.9,7.55,-3.38),(1.8,1.25,.55))
        body('belt_pouch','shade',(-5.8,7.55,-.55),(2.15,3.55,3.0))
        body('pouch_flap','leather',(-5.89,7.53,-.78),(2.32,.82,3.4))
        body('pouch_stud','brass',(-5.11,8.15,-.99),(.53,.49,.3))
        body('back_yoke','quilt',(-4.5,.65,2.53),(9,2.25,.67))
        body('back_belt','shade',(-2.5,6.25,2.62),(5,1.17,.76))
        for side in (-1,1):
            body('greatcoat_tail_'+str(side),'coat',(side*2.38-2.2,10.4,1.45),(4.4,4.5,1.43),(-10,0,side*3))
            body('turned_lapel_'+str(side),'fur',(side*1.39-.64,1.17,-3.25),(1.28,4.45,.76),(0,0,side*29))
            body('belt_loop_'+str(side),'steel',(side*3.13-.18,7.34,-3.06),(.36,1.68,.37))
        body('keys_top','brass',(3.63,8.2,-3.05),(1.15,.38,.55))
        for i in range(3):
            body('key_'+str(i),'steel',(3.73+.36*i,8.55,-3.1),(.21,1.65-i*.24,.31),(0,0,(i-1)*9))
    if role == 2:
        body('apron_bib','canvas',(-2.85,2.7,-3.36),(5.7,4.7,.55))
        body('apron_skirt','canvas',(-3.95,7.1,-3.52),(7.9,5.3,.67),(-5,0,0))
        body('apron_pocket','trim',(-2.2,8.3,-3.94),(4.4,2.1,.48))
    for side,label in ((-1,'right'),(1,'left')):
        arm = label+'_arm'
        x = side*.87
        sleeve = 4.3 if guard else 3.85
        part(arm,'shoulder','coat',(x-sleeve/2,-2.12,-2.3),(sleeve,6.4,4.6))
        part(arm,'forearm','quilt',(x-1.72,3.8,-2.02),(3.44,4.2,4.04))
        part(arm,'cuff','leather',(x-1.82,7.75,-2.1),(3.64,1.25,4.2))
        part(arm,'glove','fur',(x-1.53,8.78,-1.73),(3.06,2.4,3.46))
        part(arm,'thumb','leather',(x-side*1.47-.45,8.8,-2),(.9,1.51,1.17))
        part(arm,'elbow_patch','shade',(x-1.26,3.1,1.7),(2.52,2.6,.58))
        if guard:
            part(arm,'epaulette','red',(x-1.52,-2.42,-1.7),(3.04,.58,3.4))
            part(arm,'rank_pip','brass',(x-.35,-2.68,-.46),(.7,.4,.85))
            part(arm,'sleeve_braid','red',(x-1.83,7.45,-2.16),(3.66,.45,4.32))
            part(arm,'glove_plate','leather',(x-1.22,9.13,1.4),(2.44,1.28,.56))
            part(arm,'cuff_button','brass',(x-.31,8.15,-2.28),(.62,.62,.32))
        leg = label+'_leg'
        part(leg,'trousers','shade',(-1.97,0,-2),(3.94,8.25,4))
        part(leg,'knee','coat',(-1.68,4.5,-2.26),(3.36,2.25,.56))
        part(leg,'boot_shaft','boot',(-2.02,7.15,-2.02),(4.04,3.55,4.04))
        part(leg,'boot_toe','leather',(-2.07,9.68,-3.31),(4.14,1.88,5.62))
        part(leg,'sole','boot',(-2.17,11.47,-3.45),(4.34,.53,5.86))
        if guard:
            part(leg,'boot_gaiter','boot',(-2.06,5.95,-2.07),(4.12,1.8,4.14))
            part(leg,'ankle_strap','leather',(-2.13,8.02,-2.15),(4.26,.81,4.3))
            part(leg,'ankle_buckle','brass',(1.82,8,-1.7),(.45,.88,.99))
        for i in range(3):
            part(leg,'lace_'+str(i),'trim',(-.98,8.08+i*.57,-2.19),(1.96,.16,.22))
    return pieces

def uv(mat):
    if mat == 'portrait': return (0,0)
    idx = SWATCHES.index(mat)
    return (idx%6*42, 64 + idx//6*32)

def export_game():
    from PIL import Image
    assets = ROOT/'src/main/resources/assets/gulagcraft/textures/entity'
    java = ROOT/'src/client/java/com/gulagcraft/client/render/CampNpcGeometry.java'
    lines = ['package com.gulagcraft.client.render;', '',
             'import net.minecraft.client.model.*;', '',
             '// Generated from tools/create_npc_models.py.',
             'final class CampNpcGeometry {',
             '    private CampNpcGeometry() {}', '',
             '    static TexturedModelData bake(int kind) {',
             '        ModelData data = new ModelData();',
             '        ModelPartData root = data.getRoot();']
    def fs(values): return ', '.join(f'{float(n):.6g}f' for n in values)
    for bone,pivot in PIVOTS.items():
        lines.append(f'        root.addChild("{bone}", ModelPartBuilder.create(), ModelTransform.pivot({fs(pivot)}));')
    lines += ['        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);',
              '        switch (kind) {']
    for i in range(4): lines.append(f'            case {i} -> role{i}(root);')
    lines += ['            default -> throw new IllegalArgumentException("Unknown camp NPC: " + kind);',
              '        }', '        return TexturedModelData.of(data, 256, 128);', '    }']
    for i,role in enumerate(ROLES):
        lines += ['',f'    private static void role{i}(ModelPartData root) {{']
        for bone,name,mat,xyz,size,rot in design(i):
            u,v = uv(mat)
            transform = 'ModelTransform.NONE' if not any(rot) else f'ModelTransform.of({fs((*xyz,*map(math.radians,rot)))})'
            origin = xyz if not any(rot) else (0,0,0)
            if i == 1 and mat == 'portrait':
                origin = tuple(x*4 for x in origin)
                size = tuple(x*4 for x in size)
            lines.append(f'        root.getChild("{bone}").addChild("{name}", ModelPartBuilder.create().uv({u}, {v})'
                         f'.cuboid({fs((*origin,*size))}), {transform});')
        lines.append('    }')
        source = Image.open(assets/f'{role}.png').convert('RGBA')
        canvas = Image.new('RGBA',(256,128))
        canvas.paste(source.crop((0,0,128 if i == 1 else 64,64)),(0,0))
        rng = random.Random(1717+i)
        for mat,color in zip(SWATCHES,PALETTES[i]):
            u,v = uv(mat)
            rgb = bytes.fromhex(color)
            for x in range(42):
                for y in range(32):
                    wear = rng.choice((-9,-5,-3,0,1,3,5,9)) + (3 if y%4==0 else 0)
                    canvas.putpixel((u+x,v+y),(*[max(0,min(255,c+wear)) for c in rgb],255))
        canvas.save(assets/f'{role}_sculpt.png')
    java.write_text('\n'.join(lines+['}','']),encoding='utf-8')

def export_blender():
    import bpy
    from mathutils import Matrix, Euler, Vector
    bpy.ops.wm.read_factory_settings(use_empty=True)
    output = ROOT/'build/npc-models'
    output.mkdir(parents=True,exist_ok=True)
    basis = Matrix(((1,0,0),(0,0,-1),(0,-1,0)))
    for i,role in enumerate(ROLES):
        collection = bpy.data.collections.new(role)
        bpy.context.scene.collection.children.link(collection)
        group = bpy.data.objects.new(role,None)
        collection.objects.link(group)
        group.location = ((3-i)*1.48,0,0)
        palette = {}
        for mat,color in zip(SWATCHES,PALETTES[i]):
            material=bpy.data.materials.new(role+' / '+mat)
            material.diffuse_color=tuple((c/255)**2.0 for c in bytes.fromhex(color))+(1,)
            palette[mat]=material
        for bone,name,mat,xyz,size,rot in design(i):
            bpy.ops.mesh.primitive_cube_add(size=1)
            obj=bpy.context.object
            obj.name=role+' / '+bone+' / '+name
            for old in list(obj.users_collection): old.objects.unlink(obj)
            collection.objects.link(obj)
            obj.parent=group
            offset=Vector(tuple(d/2 for d in size))
            rotation=Euler(tuple(map(math.radians,rot))).to_matrix()
            obj.location=basis@(Vector(PIVOTS[bone])+Vector(xyz)+rotation@offset)/16+Vector((0,0,1.5))
            obj.rotation_euler=(basis@rotation@basis.inverted()).to_euler()
            obj.scale=(size[0]/16,size[2]/16,size[1]/16)
            obj.data.materials.append(palette['skin'] if mat == 'portrait' else palette[mat])
            if mat == 'portrait':
                image = bpy.data.images.load(str(ROOT/f'src/main/resources/assets/gulagcraft/textures/entity/{role}.png'))
                image.pack()
                face_material = palette['skin'].copy()
                obj.data.materials[0] = face_material
                face_material.use_nodes = True
                texture = face_material.node_tree.nodes.new('ShaderNodeTexImage')
                texture.image = image
                texture.interpolation = 'Closest'
                face_material.node_tree.nodes.active = texture
                width, height = image.size
                for poly in obj.data.polygons:
                    for loop in poly.loop_indices:
                        vertex = obj.data.vertices[obj.data.loops[loop].vertex_index].co
                        # The front of the Minecraft head occupies (8,8) through (16,16).
                        u = 8 + (vertex.x+.5)*8
                        v = 8 + (.5-vertex.z)*8
                        obj.data.uv_layers.active.data[loop].uv = (u*(4 if i == 1 else 1)/width, 1-v*(4 if i == 1 else 1)/height)
    bpy.ops.object.camera_add(location=(4.2,8,3.25))
    camera=bpy.context.object
    camera.rotation_euler=(Vector((2.16,0,1.02))-camera.location).to_track_quat('-Z','Y').to_euler()
    camera.data.type='ORTHO'
    camera.data.ortho_scale=6.1
    scene=bpy.context.scene
    scene.camera=camera
    scene.render.engine='BLENDER_WORKBENCH'
    scene.display.shading.light='STUDIO'
    scene.display.shading.show_cavity=True
    scene.display.shading.cavity_type='BOTH'
    scene.display.shading.color_type='TEXTURE'
    scene.render.resolution_x=1440
    scene.render.resolution_y=660
    scene.render.resolution_percentage=100
    scene.render.filepath=str(output/'camp-lineup.png')
    bpy.ops.wm.save_as_mainfile(filepath=str(output/'camp-lineup.blend'))
    bpy.ops.render.render(write_still=True)

if __name__=='__main__':
    import sys
    if 'bpy' in sys.modules:
        export_blender()
    else:
        export_game()
