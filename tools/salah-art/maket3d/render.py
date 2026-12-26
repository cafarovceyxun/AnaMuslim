# blender -b --factory-startup --python render.py -- <obj> <png> <hündürlük> <nümunə sayı> [blend çıxışı]
import bpy,sys,math,mathutils
a=sys.argv[sys.argv.index('--')+1:]; obj,out,H,N=a[0],a[1],int(a[2]),int(a[3]); V=mathutils.Vector
bpy.ops.wm.read_factory_settings(use_empty=True); bpy.ops.wm.obj_import(filepath=obj,forward_axis='Y',up_axis='Z',use_split_objects=True)
sc=bpy.context.scene
def lin(h): return tuple((c/12.92 if c<=.04045 else ((c+.055)/1.055)**2.4) for c in (int(h[i:i+2],16)/255 for i in (0,2,4)))+(1,)
def mat(n,col,rough=.6,sss=0,sheen=0,bump=None,coat=0,trans=0,alpha=1):
    m=bpy.data.materials.get(n) or bpy.data.materials.new(n); m.use_nodes=True; nt=m.node_tree; nt.nodes.clear(); b=nt.nodes.new('ShaderNodeBsdfPrincipled'); o=nt.nodes.new('ShaderNodeOutputMaterial'); nt.links.new(b.outputs[0],o.inputs[0])
    b.inputs['Base Color'].default_value=lin(col); b.inputs['Roughness'].default_value=rough; b.inputs['Subsurface Weight'].default_value=sss; b.inputs['Subsurface Radius'].default_value=(.12,.045,.025); b.inputs['Subsurface Scale'].default_value=.8; b.inputs['Sheen Weight'].default_value=sheen; b.inputs['Coat Weight'].default_value=coat; b.inputs['Transmission Weight'].default_value=trans; b.inputs['Alpha'].default_value=alpha; b.inputs['IOR'].default_value=1.33 if trans else 1.45
    if bump:
        tc=nt.nodes.new('ShaderNodeTexCoord'); w=nt.nodes.new('ShaderNodeTexNoise'); w.inputs['Scale'].default_value=bump[0]; w.inputs['Detail'].default_value=3; bp=nt.nodes.new('ShaderNodeBump'); bp.inputs['Strength'].default_value=bump[1]; bp.inputs['Distance'].default_value=.01; nt.links.new(tc.outputs['Object'],w.inputs['Vector']); nt.links.new(w.outputs[0],bp.inputs['Height']); nt.links.new(bp.outputs[0],b.inputs['Normal'])
    return m
mat('skin','EFA06C',.46,.18); mat('hair','3A2419',.42,0,.15,(14,.12),.15)
cl=dict(rough=.86,sheen=.35,bump=(95,.10)); 
for n,c in(('shirt','F6D6A6'),('pants','EDCB98'),('cuff','E9C891'),('pcuff','E2BF87'),('collar','EACA95'),('placket','EACA95')): mat(n,c,**cl)
mat('button','CDB68F',.35); mat('water','9FD4F2',.05,trans=.75); mat('drop','6FBEEB',.05,trans=.45); mat('puddle','A9D8F0',.08,trans=.5); mat('surf','9CD2EE',.05,trans=.4); mat('earth','C89B6A',.95,bump=(9,.7)); mat('stool','A9754A',.55,bump=(6,.1)); mat('tap','B9C0C6',.25); mat('rosette','B9C0C6',.25); mat('basin','7FA6B8',.35)
for o in list(bpy.data.objects):
    if o.type=='MESH': o.data.polygons.foreach_set('use_smooth',[True]*len(o.data.polygons))
tx,ty,tz,yaw,pit,dist,h,asp=map(float,open(obj+'.cam').read().split())
cv=lambda x,y,z:V((x,y,z))
# OBJ olduğu kimi (y yuxarı) gəlir → bütöv səhnəni z-yuxarıya döndər
R=mathutils.Matrix.Rotation(math.radians(90),4,'X')
for o in bpy.data.objects: o.matrix_world=R@o.matrix_world
W=lambda x,y,z:R@V((x,y,z))
dist=16; y=math.radians(yaw);e=math.radians(pit); d=V((math.sin(y)*math.cos(e),math.sin(e),math.cos(y)*math.cos(e))); t=V((tx,ty,tz)); c=bpy.data.objects.new('cam',bpy.data.cameras.new('cam')); sc.collection.objects.link(c); c.location=W(*(t+d*dist)); c.rotation_euler=(-(R@d)).to_track_quat('-Z','Y').to_euler(); c.data.sensor_fit='VERTICAL'; c.data.angle=2*math.atan(h/2/dist); sc.camera=c
def area(p,en,size,col=(1,1,1),shadow=True):
    l=bpy.data.lights.new('l','AREA'); l.energy=en; l.size=size; l.color=col; l.use_shadow=shadow; o=bpy.data.objects.new('l',l); sc.collection.objects.link(o); o.location=p; o.rotation_euler=(W(tx,ty,tz)-o.location).to_track_quat('-Z','Y').to_euler()
rt=V((math.cos(y),0,-math.sin(y))); P=lambda r,u,f:W(*(t+rt*r+V((0,u,0))+d*f))
area(P(-2.4,5.2,3.4),480,3.0,(1,.965,.92)); area(P(4.0,1.2,3.6),95,4,(.92,.96,1),False); area(P(1.5,3.6,-4),240,2.2,(1,.97,.93),False)
w=bpy.data.worlds.new('w'); sc.world=w; w.use_nodes=True; w.node_tree.nodes['Background'].inputs[0].default_value=(.93,.95,1,1); w.node_tree.nodes['Background'].inputs[1].default_value=.38
# Kölgə: yalnız fiqurun yaxınlığında, işıqdan asılı deyil (işıqlı və tünd kartda eyni görünür)
bpy.ops.mesh.primitive_plane_add(size=30,location=(0,0,-.004)); fl=bpy.context.object
m=bpy.data.materials.new('floor'); m.use_nodes=True; nt=m.node_tree; nt.nodes.clear(); N_=nt.nodes.new; ao=N_('ShaderNodeAmbientOcclusion'); ao.samples=24; ao.inputs['Distance'].default_value=.75; mr=N_('ShaderNodeMapRange'); mr.inputs['From Min'].default_value=.12; mr.inputs['From Max'].default_value=.86; mr.inputs['To Min'].default_value=.62; mr.inputs['To Max'].default_value=0; mr.interpolation_type='SMOOTHSTEP'
tr=N_('ShaderNodeBsdfTransparent'); em=N_('ShaderNodeEmission'); em.inputs[0].default_value=(.10,.07,.05,1); em.inputs[1].default_value=.25; mx=N_('ShaderNodeMixShader'); ou=N_('ShaderNodeOutputMaterial'); L=nt.links.new; L(ao.outputs['AO'],mr.inputs['Value']); L(mr.outputs[0],mx.inputs[0]); L(tr.outputs[0],mx.inputs[1]); L(em.outputs[0],mx.inputs[2]); L(mx.outputs[0],ou.inputs[0]); fl.data.materials.append(m); fl.visible_diffuse=False; fl.visible_glossy=False; fl.visible_shadow=False
r=sc.render; r.engine='CYCLES'; sc.cycles.samples=N; sc.cycles.use_denoising=True; r.film_transparent=True; r.resolution_y=H; r.resolution_x=int(H*asp); r.image_settings.color_mode='RGBA'; sc.view_settings.view_transform='AgX'; sc.view_settings.look='AgX - High Contrast'; sc.view_settings.exposure=.05
try:
    pr=bpy.context.preferences.addons['cycles'].preferences; pr.compute_device_type='METAL'; pr.get_devices(); [setattr(x,'use',True) for x in pr.devices]; sc.cycles.device='GPU'
except Exception as ex: print('GPU yox',ex)
r.filepath=out; bpy.ops.render.render(write_still=True)
if len(a)>4:
    bpy.ops.wm.save_as_mainfile(filepath=a[4]); bpy.ops.object.select_all(action='DESELECT'); [o.select_set(o.type=='MESH' and o!=fl) for o in bpy.data.objects]
    bpy.ops.export_scene.gltf(filepath=a[4].replace('.blend','.glb'),export_format='GLB',use_selection=True,export_yup=True)
