"""
Builds a stylized faceless 3D character model (Qawmah standing posture)
matching Desktop/model.avif — strictly NO eyes, NO eyebrows, NO nose, NO mouth.

Outputs:
  - qawmah_boy.blend (packed textures + studio lighting + armature)
  - qawmah_boy.glb   (glTF 2.0 binary with embedded textures)
  - qawmah_boy.obj + .mtl
  - Multi-angle preview PNGs (if --render-dir is provided)
"""

import bpy
import bmesh
import math
import os
import sys
import numpy as np
from mathutils import Vector, Matrix, Euler


# ---------------------------------------------------------------------------
# Argument parsing (after "--")
# ---------------------------------------------------------------------------
argv = sys.argv
if "--" in argv:
    argv = argv[argv.index("--") + 1:]
else:
    argv = []

OUT_DIR = "/Users/macbook/Desktop/AnaMuslim/models/qawmah_boy"
RENDER_DIR = None
DO_EXPORT = True
RENDER_RES = 768
RENDER_SAMPLES = 36

i = 0
while i < len(argv):
    if argv[i] == "--out-dir" and i + 1 < len(argv):
        OUT_DIR = argv[i + 1]
        i += 2
    elif argv[i] == "--render-dir" and i + 1 < len(argv):
        RENDER_DIR = argv[i + 1]
        i += 2
    elif argv[i] == "--no-export":
        DO_EXPORT = False
        i += 1
    elif argv[i] == "--hq":
        RENDER_RES = 1024
        RENDER_SAMPLES = 64
        i += 1
    else:
        i += 1

TEX_DIR = os.path.join(OUT_DIR, "textures")
os.makedirs(OUT_DIR, exist_ok=True)
os.makedirs(TEX_DIR, exist_ok=True)
if RENDER_DIR:
    os.makedirs(RENDER_DIR, exist_ok=True)


# ---------------------------------------------------------------------------
# Color utility (sRGB hex/tuple -> Blender linear RGBA)
# ---------------------------------------------------------------------------
def srgb_to_linear(c):
    if c <= 0.04045:
        return c / 12.92
    return ((c + 0.055) / 1.055) ** 2.4


def hex_to_linear_rgba(hex_str, alpha=1.0):
    hex_str = hex_str.lstrip("#")
    r = int(hex_str[0:2], 16) / 255.0
    g = int(hex_str[2:4], 16) / 255.0
    b = int(hex_str[4:6], 16) / 255.0
    return (srgb_to_linear(r), srgb_to_linear(g), srgb_to_linear(b), alpha)


# ---------------------------------------------------------------------------
# Scene reset & helpers
# ---------------------------------------------------------------------------
def clear_scene():
    bpy.ops.wm.read_factory_settings(use_empty=True)


def get_or_create_collection(name, parent=None):
    if name in bpy.data.collections:
        return bpy.data.collections[name]
    col = bpy.data.collections.new(name)
    if parent is None:
        bpy.context.scene.collection.children.link(col)
    else:
        parent.children.link(col)
    return col


def link_to_collection(obj, col):
    for c in list(obj.users_collection):
        c.objects.unlink(obj)
    col.objects.link(obj)


def set_smooth(obj):
    if obj.type != 'MESH':
        return
    mesh = obj.data
    mesh.polygons.foreach_set("use_smooth", [True] * len(mesh.polygons))
    mesh.update()


def add_subsurf(obj, levels=2, render_levels=2):
    mod = obj.modifiers.new(name="Subsurf", type='SUBSURF')
    mod.levels = levels
    mod.render_levels = render_levels
    mod.uv_smooth = 'PRESERVE_BOUNDARIES'
    return mod


def assign_material(obj, mat):
    if obj.data.materials:
        obj.data.materials[0] = mat
    else:
        obj.data.materials.append(mat)


def create_mesh_object(name, bm, col, mat=None, subsurf=2):
    mesh = bpy.data.meshes.new(name)
    bm.normal_update()
    bm.to_mesh(mesh)
    bm.free()
    obj = bpy.data.objects.new(name, mesh)
    link_to_collection(obj, col)
    set_smooth(obj)
    if mat is not None:
        assign_material(obj, mat)
    if subsurf > 0:
        add_subsurf(obj, levels=subsurf, render_levels=subsurf)
    return obj


# ---------------------------------------------------------------------------
# Procedural Texture Generators (saved as PNG + packed so Cycles & GLB match)
# ---------------------------------------------------------------------------
def save_and_load_rgba_image(name, filename, rgba_array, is_non_color=False):
    """Save float32 (H, W, 4) [0..1] PNG to TEX_DIR and reload packed image cleanly."""
    h, w, _ = rgba_array.shape
    filepath = os.path.join(TEX_DIR, filename)

    img = bpy.data.images.new(name=name, width=w, height=h, alpha=True, float_buffer=False)
    img.pixels.foreach_set(rgba_array.ravel())
    img.filepath_raw = filepath
    img.file_format = 'PNG'
    img.save()

    # Reload from saved PNG so Cycles & glTF exporter always read crisp valid pixel data
    bpy.data.images.remove(img)
    loaded = bpy.data.images.load(filepath)
    loaded.name = name
    loaded.colorspace_settings.name = 'Non-Color' if is_non_color else 'sRGB'
    loaded.pack()
    return loaded


def height_to_normal_map(height, strength=3.0):
    """Convert 2D height field [0..1] (H, W) into tangent-space normal RGBA (H, W, 4)."""
    dy = np.roll(height, -1, axis=0) - np.roll(height, 1, axis=0)
    dx = np.roll(height, -1, axis=1) - np.roll(height, 1, axis=1)
    nx = -dx * strength
    ny = -dy * strength
    nz = np.ones_like(height)
    length = np.sqrt(nx * nx + ny * ny + nz * nz) + 1e-8
    nx /= length
    ny /= length
    nz /= length
    rgba = np.zeros((height.shape[0], height.shape[1], 4), dtype=np.float32)
    rgba[..., 0] = nx * 0.5 + 0.5
    rgba[..., 1] = ny * 0.5 + 0.5
    rgba[..., 2] = nz * 0.5 + 0.5
    rgba[..., 3] = 1.0
    return rgba


def generate_kufi_textures():
    """
    Generate authentic embroidered white Islamic kufi/taqiyah textures
    matching the delicate white eyelet & geometric ribbed knit pattern in model.avif.
    UV mapping: u = azimuth [0..1], v = latitude from rim (0.0) to crown (1.0).
    """
    W, H = 1024, 512
    u = np.linspace(0.0, 1.0, W, endpoint=False)[None, :]
    v = np.linspace(0.0, 1.0, H, endpoint=False)[:, None]

    # Base fine knit weave
    weave = 0.035 * np.sin(2 * np.pi * u * 160.0) * np.sin(2 * np.pi * v * 80.0)
    height = np.full((H, W), 0.58, dtype=np.float32) + weave.astype(np.float32)

    # 1. Bottom rolled trim & zigzag knit border (v in 0.00 .. 0.14)
    rim_band = (v >= 0.0) & (v < 0.14)
    rim_rib = 0.5 + 0.5 * np.cos(2 * np.pi * u * 72.0)
    rim_braid = 0.5 + 0.5 * np.sin(2 * np.pi * (u * 36.0 + v * 14.0))
    height = np.where(rim_band, 0.66 + 0.14 * rim_rib + 0.08 * rim_braid, height)

    # Horizontal stitched divider bands
    for v_line in (0.14, 0.46, 0.72):
        band = np.exp(-((v - v_line) / 0.015) ** 2)
        stitch = 0.5 + 0.5 * np.cos(2 * np.pi * u * 96.0)
        height += (0.20 + 0.08 * stitch) * band

    # 2. Main embroidered vertical ribbed arch/eyelet band (v in 0.16 .. 0.44) — prominent in model.avif!
    mid_mask = np.clip(1.0 - np.abs((v - 0.30) / 0.14) ** 6, 0.0, 1.0)
    col_wave = np.cos(2 * np.pi * u * 36.0)
    v_pill = np.sin(np.pi * np.clip((v - 0.17) / 0.25, 0.0, 1.0))
    rib_raise = 0.24 * np.clip(col_wave, 0.0, 1.0) * (0.45 + 0.55 * v_pill)
    eyelet_u = np.abs(np.sin(np.pi * u * 36.0 - np.pi / 2))
    eyelet_v = np.sin(2 * np.pi * (v - 0.16) / 0.28 * 1.5) ** 2
    eyelet_dip = -0.32 * (eyelet_u ** 4) * eyelet_v
    height += mid_mask * (rib_raise + eyelet_dip)

    # 3. Upper diamond lattice & floral stitch band (v in 0.48 .. 0.70)
    up_mask = np.clip(1.0 - np.abs((v - 0.59) / 0.11) ** 6, 0.0, 1.0)
    d1 = np.abs(np.sin(np.pi * (u * 24.0 + v * 8.0)))
    d2 = np.abs(np.sin(np.pi * (u * 24.0 - v * 8.0)))
    diamond_ridge = 0.22 * np.maximum(1.0 - d1 * 2.2, 0.0) + 0.22 * np.maximum(1.0 - d2 * 2.2, 0.0)
    diamond_hole = -0.26 * (d1 * d2) ** 2
    height += up_mask * (np.clip(diamond_ridge, 0.0, 0.25) + diamond_hole)

    # 4. Crown concentric geometric petal medallion (v in 0.74 .. 1.00)
    crown_mask = np.clip((v - 0.74) / 0.05, 0.0, 1.0)
    petals = 0.18 * np.cos(2 * np.pi * u * 16.0) * np.sin(np.pi * np.clip((v - 0.74) / 0.23, 0.0, 1.0))
    rings = 0.12 * np.cos(2 * np.pi * (v - 0.74) * 16.0)
    height += crown_mask * (petals + rings)

    height = np.clip(height, 0.0, 1.0)

    # Crisp ivory-white albedo with gentle crevice AO so embroidery reads clearly from every angle
    albedo = np.zeros((H, W, 4), dtype=np.float32)
    ao = 0.74 + 0.26 * height
    albedo[..., 0] = np.clip(0.97 * ao, 0.0, 1.0)
    albedo[..., 1] = np.clip(0.965 * ao, 0.0, 1.0)
    albedo[..., 2] = np.clip(0.955 * ao, 0.0, 1.0)
    albedo[..., 3] = 1.0

    normal_rgba = height_to_normal_map(height, strength=6.5)

    img_albedo = save_and_load_rgba_image("Kufi_Albedo", "kufi_albedo.png", albedo, is_non_color=False)
    img_normal = save_and_load_rgba_image("Kufi_Normal", "kufi_normal.png", normal_rgba, is_non_color=True)
    return img_albedo, img_normal


def generate_fabric_normal_texture():
    """Subtle fine woven cotton texture for the cream kurta & pants."""
    W, H = 512, 512
    u = np.linspace(0.0, 1.0, W, endpoint=False)[None, :]
    v = np.linspace(0.0, 1.0, H, endpoint=False)[:, None]
    rng = np.random.default_rng(42)
    noise = rng.normal(0.0, 0.035, (H, W)).astype(np.float32)
    warp = np.sin(2 * np.pi * u * 128.0)
    weft = np.sin(2 * np.pi * v * 128.0)
    height = 0.5 + 0.14 * (warp * weft) + 0.05 * warp + 0.05 * weft + noise
    height = np.clip(height, 0.0, 1.0)
    normal_rgba = height_to_normal_map(height, strength=1.1)
    return save_and_load_rgba_image("Fabric_Normal", "fabric_normal.png", normal_rgba, is_non_color=True)


# ---------------------------------------------------------------------------
# PBR Materials (exact warm palette sampled from model.avif)
# ---------------------------------------------------------------------------
def create_materials():
    fabric_normal_img = generate_fabric_normal_texture()

    mats = {}

    # 1. Warm Peach Child Skin (richer Pixar warmth matching model.avif)
    m_skin = bpy.data.materials.new("Mat_Skin")
    nt = m_skin.node_tree
    bsdf = nt.nodes["Principled BSDF"]
    bsdf.inputs["Base Color"].default_value = hex_to_linear_rgba("#EB9F73")
    bsdf.inputs["Roughness"].default_value = 0.48
    bsdf.inputs["Specular IOR Level"].default_value = 0.30
    if "Subsurface Weight" in bsdf.inputs:
        bsdf.inputs["Subsurface Weight"].default_value = 0.24
        bsdf.inputs["Subsurface Scale"].default_value = 0.012
        bsdf.inputs["Subsurface Radius"].default_value = (1.0, 0.42, 0.24)
    mats["skin"] = m_skin

    # 2. Rich Dark Espresso Brown Hair (soft satin-matte stylized hair)
    m_hair = bpy.data.materials.new("Mat_Hair")
    nt = m_hair.node_tree
    bsdf = nt.nodes["Principled BSDF"]
    bsdf.inputs["Base Color"].default_value = hex_to_linear_rgba("#321B0F")
    bsdf.inputs["Roughness"].default_value = 0.46
    bsdf.inputs["Specular IOR Level"].default_value = 0.30
    mats["hair"] = m_hair

    # 3. Warm Cream/Sand Kurta & Pants (sampled from model.avif: #EDE0C8 / #E6D7BC)
    def make_cloth_mat(name, hex_col, roughness=0.80, uv_scale=6.0, norm_strength=0.25):
        m = bpy.data.materials.new(name)
        nt = m.node_tree
        bsdf = nt.nodes["Principled BSDF"]
        bsdf.inputs["Base Color"].default_value = hex_to_linear_rgba(hex_col)
        bsdf.inputs["Roughness"].default_value = roughness
        bsdf.inputs["Specular IOR Level"].default_value = 0.18
        if "Sheen Weight" in bsdf.inputs:
            bsdf.inputs["Sheen Weight"].default_value = 0.28
            bsdf.inputs["Sheen Roughness"].default_value = 0.65

        tc = nt.nodes.new("ShaderNodeTexCoord")
        mapping = nt.nodes.new("ShaderNodeMapping")
        mapping.inputs["Scale"].default_value = (uv_scale, uv_scale, uv_scale)
        tn = nt.nodes.new("ShaderNodeTexImage")
        tn.image = fabric_normal_img
        nm = nt.nodes.new("ShaderNodeNormalMap")
        nm.inputs["Strength"].default_value = norm_strength

        nt.links.new(tc.outputs["UV"], mapping.inputs["Vector"])
        nt.links.new(mapping.outputs["Vector"], tn.inputs["Vector"])
        nt.links.new(tn.outputs["Color"], nm.inputs["Color"])
        nt.links.new(nm.outputs["Normal"], bsdf.inputs["Normal"])
        return m

    mats["kurta"] = make_cloth_mat("Mat_Kurta", "#ECDAB9", roughness=0.78, uv_scale=6.0, norm_strength=0.26)
    mats["pants"] = make_cloth_mat("Mat_Pants", "#E5D2B0", roughness=0.80, uv_scale=5.0, norm_strength=0.26)

    # 5. Buttons (warm ivory-tan resin buttons clearly visible on placket)
    m_btn = bpy.data.materials.new("Mat_Button")
    nt = m_btn.node_tree
    bsdf = nt.nodes["Principled BSDF"]
    bsdf.inputs["Base Color"].default_value = hex_to_linear_rgba("#CBB189")
    bsdf.inputs["Roughness"].default_value = 0.30
    bsdf.inputs["Specular IOR Level"].default_value = 0.48
    mats["button"] = m_btn

    return mats


# ---------------------------------------------------------------------------
# Mesh Construction Helpers (Lofting with clean UVs and guaranteed outward normals)
# ---------------------------------------------------------------------------
def build_lofted_tube(rings, close_loop=True, cap_bottom=False, cap_top=False):
    bm = bmesh.new()
    uv_layer = bm.loops.layers.uv.new("UVMap")

    n_rings = len(rings)
    n_seg = len(rings[0])
    vert_rings = [[bm.verts.new(p) for p in r] for r in rings]
    bm.verts.ensure_lookup_table()

    for i in range(n_rings - 1):
        v0 = i / max(1, n_rings - 1)
        v1 = (i + 1) / max(1, n_rings - 1)
        seg_count = n_seg if close_loop else n_seg - 1
        for j in range(seg_count):
            jn = (j + 1) % n_seg
            u0 = j / n_seg
            u1 = (j + 1) / n_seg
            f = bm.faces.new((
                vert_rings[i][j],
                vert_rings[i][jn],
                vert_rings[i + 1][jn],
                vert_rings[i + 1][j],
            ))
            for loop, uv in zip(f.loops, [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]):
                loop[uv_layer].uv = uv

    if cap_bottom:
        center = sum(rings[0], Vector((0, 0, 0))) / n_seg
        vc = bm.verts.new(center)
        for j in range(n_seg):
            jn = (j + 1) % n_seg
            f = bm.faces.new((vert_rings[0][jn], vert_rings[0][j], vc))
            for loop in f.loops:
                loop[uv_layer].uv = (0.5, 0.0)

    if cap_top:
        center = sum(rings[-1], Vector((0, 0, 0))) / n_seg
        vc = bm.verts.new(center)
        for j in range(n_seg):
            jn = (j + 1) % n_seg
            f = bm.faces.new((vert_rings[-1][j], vert_rings[-1][jn], vc))
            for loop in f.loops:
                loop[uv_layer].uv = (0.5, 1.0)

    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    return bm


def make_curve_tube(name, points_radii, col, mat, bevel_res=6, res_u=14, subsurf=1, squash_x=1.0, squash_y=1.0):
    """Create a smooth tapered tube mesh from [(Vector, radius), ...]."""
    curve_data = bpy.data.curves.new(name + "_Curve", type='CURVE')
    curve_data.dimensions = '3D'
    curve_data.resolution_u = res_u
    curve_data.bevel_depth = 1.0
    curve_data.bevel_resolution = bevel_res
    curve_data.use_fill_caps = True

    spline = curve_data.splines.new('NURBS')
    spline.points.add(len(points_radii) - 1)
    for idx, (pt, rad) in enumerate(points_radii):
        spline.points[idx].co = (pt.x, pt.y, pt.z, 1.0)
        spline.points[idx].radius = rad
    spline.use_endpoint_u = True
    spline.order_u = min(4, len(points_radii))

    obj = bpy.data.objects.new(name, curve_data)
    link_to_collection(obj, col)

    depsgraph = bpy.context.evaluated_depsgraph_get()
    eval_obj = obj.evaluated_get(depsgraph)
    mesh = bpy.data.meshes.new_from_object(eval_obj)
    mesh.name = name
    bpy.data.objects.remove(obj, do_unlink=True)
    bpy.data.curves.remove(curve_data, do_unlink=True)

    mesh_obj = bpy.data.objects.new(name, mesh)
    link_to_collection(mesh_obj, col)
    set_smooth(mesh_obj)
    assign_material(mesh_obj, mat)
    if subsurf > 0:
        add_subsurf(mesh_obj, levels=subsurf, render_levels=subsurf)
    return mesh_obj


def make_ribbon_strand(name, points_radii, col, mat, flat_ratio=0.48, tilt_deg=0.0, res_u=16, subsurf=1):
    """
    Create a sleek flattened elliptical hair strand (like Pixar sculpted hair locks —
    never puffy round sausages!) using a custom elliptical bevel profile curve.
    """
    # Elliptical cross-section profile (wide along X, sleek/thin along Y)
    prof_data = bpy.data.curves.new(name + "_Prof", type='CURVE')
    prof_data.dimensions = '2D'
    prof_spline = prof_data.splines.new('POLY')
    n_p = 12
    prof_spline.points.add(n_p - 1)
    for k in range(n_p):
        ang = 2.0 * math.pi * k / n_p
        px = math.cos(ang) * 1.0
        py = math.sin(ang) * flat_ratio
        prof_spline.points[k].co = (px, py, 0.0, 1.0)
    prof_spline.use_cyclic_u = True
    prof_obj = bpy.data.objects.new(name + "_ProfObj", prof_data)
    link_to_collection(prof_obj, col)

    curve_data = bpy.data.curves.new(name + "_Curve", type='CURVE')
    curve_data.dimensions = '3D'
    curve_data.resolution_u = res_u
    curve_data.bevel_mode = 'OBJECT'
    curve_data.bevel_object = prof_obj
    curve_data.use_fill_caps = True
    curve_data.twist_mode = 'MINIMUM'

    spline = curve_data.splines.new('NURBS')
    spline.points.add(len(points_radii) - 1)
    for idx, (pt, rad) in enumerate(points_radii):
        spline.points[idx].co = (pt.x, pt.y, pt.z, 1.0)
        spline.points[idx].radius = rad
        spline.points[idx].tilt = math.radians(tilt_deg)
    spline.use_endpoint_u = True
    spline.order_u = min(4, len(points_radii))

    obj = bpy.data.objects.new(name, curve_data)
    link_to_collection(obj, col)

    depsgraph = bpy.context.evaluated_depsgraph_get()
    eval_obj = obj.evaluated_get(depsgraph)
    mesh = bpy.data.meshes.new_from_object(eval_obj)
    mesh.name = name

    bpy.data.objects.remove(obj, do_unlink=True)
    bpy.data.curves.remove(curve_data, do_unlink=True)
    bpy.data.objects.remove(prof_obj, do_unlink=True)
    bpy.data.curves.remove(prof_data, do_unlink=True)

    mesh_obj = bpy.data.objects.new(name, mesh)
    link_to_collection(mesh_obj, col)
    set_smooth(mesh_obj)
    assign_material(mesh_obj, mat)
    if subsurf > 0:
        add_subsurf(mesh_obj, levels=subsurf, render_levels=subsurf)
    return mesh_obj


# ---------------------------------------------------------------------------
# 1. HEAD (Strictly faceless — chubby Pixar chibi silhouette + ears + short neck)
# ---------------------------------------------------------------------------
def build_head_and_neck(col, mats):
    objs = []

    # Chibi Head: smooth UV sphere shaped to match model.avif's adorable chubby cheeks
    # Completely blank face: NO eyes, NO eyebrows, NO nose, NO mouth, NO blush!
    bm = bmesh.new()
    bmesh.ops.create_uvsphere(bm, u_segments=48, v_segments=32, radius=1.0)

    cx, cy, cz = 0.0, 0.0, 0.806
    rx, ry, rz = 0.128, 0.121, 0.130

    for v in bm.verts:
        x, y, z = v.co.x, v.co.y, v.co.z
        # Chubby lower cheeks around z ~ -0.28, soft rounded chin at bottom
        cheek_bulge = 1.0 + 0.095 * math.exp(-((z + 0.28) / 0.34) ** 2)
        chin_taper = 1.0 - 0.12 * max(0.0, -z - 0.38) ** 1.4
        cranium_round = 1.0 + 0.02 * max(0.0, z)

        px = x * rx * cheek_bulge * chin_taper * cranium_round
        front_factor = 0.97 if y < 0 else 1.04
        py = y * ry * front_factor * (1.0 + 0.055 * math.exp(-((z + 0.26) / 0.36) ** 2))
        if y < 0 and z < -0.35:
            py -= 0.009 * (-y) * ((-z - 0.35) / 0.65)
        pz = z * rz

        v.co = Vector((cx + px, cy + py, cz + pz))

    head = create_mesh_object("Head_Faceless", bm, col, mats["skin"], subsurf=2)
    objs.append(head)

    # Cute rounded chibi ears (slightly lower & rounder like model.avif)
    for side, sgn in (("L", 1.0), ("R", -1.0)):
        bm_e = bmesh.new()
        bmesh.ops.create_uvsphere(bm_e, u_segments=24, v_segments=16, radius=1.0)
        for v in bm_e.verts:
            x, y, z = v.co.x, v.co.y, v.co.z
            ex = x * 0.024
            ey = y * 0.016
            ez = z * 0.030
            if z < 0:
                ex *= 1.0 + 0.10 * z
            r_in = math.sqrt((x * 1.15) ** 2 + (z * 0.95) ** 2)
            if y < 0 and r_in < 0.72:
                ey += 0.011 * (1.0 - (r_in / 0.72) ** 2)
            v.co = Vector((ex, ey, ez))

        ear = create_mesh_object(f"Ear_{side}", bm_e, col, mats["skin"], subsurf=2)
        ear.location = (sgn * 0.130, 0.010, 0.764)
        ear.rotation_euler = Euler((math.radians(4), math.radians(sgn * -6), math.radians(sgn * -24)), 'XYZ')
        objs.append(ear)

    # Short slender child neck (tucked nicely under the chin, fitting snugly in collar)
    rings = []
    n_seg = 28
    neck_levels = [
        (0.614, 0.049, 0.047, 0.000),
        (0.638, 0.044, 0.043, 0.002),
        (0.665, 0.042, 0.041, 0.003),
        (0.696, 0.048, 0.046, 0.002),
    ]
    for z, r_x, r_y, y_off in neck_levels:
        ring = []
        for j in range(n_seg):
            ang = 2.0 * math.pi * j / n_seg
            ring.append(Vector((math.cos(ang) * r_x, y_off + math.sin(ang) * r_y, z)))
        rings.append(ring)
    bm_n = build_lofted_tube(rings, close_loop=True, cap_bottom=True, cap_top=True)
    neck = create_mesh_object("Neck", bm_n, col, mats["skin"], subsurf=2)
    objs.append(neck)

    return objs


# ---------------------------------------------------------------------------
# 2. STYLIZED HAIR (Balanced, neat Pixar boy haircut — fuller sides, sleek crown, zero lumps!)
# ---------------------------------------------------------------------------
def build_hair(col, mats):
    objs = []

    # A. Balanced smooth hair volume covering crown, sides (fuller around temples & above ears!),
    # and rounded back — sleek crown height so it NEVER looks bulky/lumpy from the front!
    n_u = 64
    n_v = 26
    cx, cy, cz = 0.0, 0.006, 0.814
    # Fuller side width (rx = 0.144 vs head 0.128 -> ~16mm neat side thickness on left & right!)
    # Sleek, natural crown height (rz = 0.135) so top is nicely rounded, not tall/bulky!
    rx, ry, rz = 0.144, 0.136, 0.135

    rings = []
    for iv in range(n_v):
        t = iv / (n_v - 1)  # 0 at lower hairline border, 1 at top crown
        ring = []
        for iu in range(n_u):
            ang = 2.0 * math.pi * iu / n_u
            ca = math.cos(ang)
            sa = math.sin(ang)

            front_w = max(0.0, -sa) ** 1.30
            back_w = max(0.0, sa) ** 1.15
            side_w = (abs(ca) ** 1.4) * (1.0 - 0.5 * front_w)

            # Neat natural hairline: gentle forehead arch, fuller sides framing temples/above ears,
            # clean rounded nape in back
            part_notch = 0.055 * math.exp(-((ca - 0.28) / 0.24) ** 2) * front_w
            phi_bot = -0.22 + 0.64 * front_w - 0.48 * back_w + part_notch

            phi_top = math.pi * 0.496
            phi = phi_bot + t * (phi_top - phi_bot)

            # Give soft natural side volume around temples/sides, smooth sleek crown on top
            side_fullness = 1.0 + 0.032 * side_w * math.sin(math.pi * (t ** 0.75))
            # Gentle subtle surface flow grooves (NOT bumpy)
            soft_flow = 1.0 + 0.008 * math.sin(ang * 10.0 + t * 1.8) * math.sin(math.pi * t)
            # Subtle side-part crease (very gentle)
            part_line = 1.0 - 0.015 * math.exp(-((ca - 0.30) / 0.14) ** 2) * (1.0 - 0.6 * back_w) * math.sin(math.pi * t)

            r_lat = math.cos(phi)
            z_lat = math.sin(phi)

            px = cx + ca * r_lat * rx * side_fullness * soft_flow * part_line
            py = cy + sa * r_lat * ry * soft_flow * part_line
            pz = cz + z_lat * rz * part_line
            ring.append(Vector((px, py, pz)))
        rings.append(ring)

    bm_cap = build_lofted_tube(rings, close_loop=True, cap_bottom=False, cap_top=True)
    hair_cap = create_mesh_object("Hair_BaseCap", bm_cap, col, mats["hair"], subsurf=2)
    sol = hair_cap.modifiers.new("Solidify", type='SOLIDIFY')
    sol.thickness = 0.012
    sol.offset = -0.82
    sol.use_rim = True
    objs.append(hair_cap)

    # B. Sleek, flattened ribbon-like hair locks hugging the forehead & temples neatly
    # Tapered smoothly to ~0.0015 at tips/roots -> zero blunt caps, zero overhang, zero side gaps!
    strands = [
        # Soft low-profile bangs hugging the forehead neatly (no visor overhang in side view)
        ("Hair_Fringe_1", [
            (Vector((0.044, -0.082, 0.910)), 0.002),
            (Vector((0.012, -0.112, 0.888)), 0.020),
            (Vector((-0.030, -0.113, 0.872)), 0.018),
            (Vector((-0.070, -0.100, 0.858)), 0.012),
            (Vector((-0.098, -0.084, 0.848)), 0.0015),
        ], 0.36, 10.0),
        ("Hair_Fringe_2", [
            (Vector((0.052, -0.078, 0.906)), 0.002),
            (Vector((0.036, -0.110, 0.880)), 0.018),
            (Vector((0.008, -0.117, 0.866)), 0.015),
            (Vector((-0.022, -0.112, 0.858)), 0.0015),
        ], 0.36, 8.0),
        # Soft sleek upper-front layering wave (hugs dome seamlessly)
        ("Hair_TopLayer_1", [
            (Vector((0.045, -0.030, 0.932)), 0.002),
            (Vector((0.004, -0.072, 0.918)), 0.020),
            (Vector((-0.052, -0.090, 0.892)), 0.019),
            (Vector((-0.100, -0.074, 0.860)), 0.013),
            (Vector((-0.124, -0.048, 0.828)), 0.0015),
        ], 0.34, 15.0),
        # Right-of-part neat side sweep (hugged tightly into Hair_BaseCap — zero gap!)
        ("Hair_SideSweep_L1", [
            (Vector((0.048, -0.070, 0.906)), 0.002),
            (Vector((0.080, -0.088, 0.878)), 0.019),
            (Vector((0.110, -0.068, 0.846)), 0.019),
            (Vector((0.124, -0.040, 0.812)), 0.015),
            (Vector((0.123, -0.018, 0.784)), 0.0015),
        ], 0.40, -14.0),
        ("Hair_SideSweep_L2", [
            (Vector((0.058, -0.024, 0.928)), 0.002),
            (Vector((0.098, -0.034, 0.898)), 0.020),
            (Vector((0.128, -0.022, 0.854)), 0.021),
            (Vector((0.133, 0.000, 0.810)), 0.018),
            (Vector((0.126, 0.024, 0.774)), 0.0015),
        ], 0.42, -10.0),
        # Matching fuller left-side sweep (character's right / viewer's left — symmetric balance!)
        ("Hair_SideSweep_R1", [
            (Vector((-0.054, -0.068, 0.904)), 0.002),
            (Vector((-0.092, -0.076, 0.872)), 0.020),
            (Vector((-0.120, -0.052, 0.840)), 0.020),
            (Vector((-0.130, -0.024, 0.806)), 0.016),
            (Vector((-0.126, -0.010, 0.778)), 0.0015),
        ], 0.40, 14.0),
        ("Hair_SideSweep_R2", [
            (Vector((-0.070, -0.020, 0.920)), 0.002),
            (Vector((-0.112, -0.022, 0.884)), 0.021),
            (Vector((-0.134, -0.006, 0.840)), 0.021),
            (Vector((-0.136, 0.016, 0.800)), 0.018),
            (Vector((-0.126, 0.038, 0.770)), 0.0015),
        ], 0.42, 10.0),
        # Soft sideburns framing just in front of both ears
        ("Hair_Sideburn_R", [
            (Vector((-0.126, -0.022, 0.812)), 0.003),
            (Vector((-0.131, -0.016, 0.786)), 0.011),
            (Vector((-0.125, -0.008, 0.764)), 0.0015),
        ], 0.46, 0.0),
        ("Hair_Sideburn_L", [
            (Vector((0.126, -0.022, 0.812)), 0.003),
            (Vector((0.131, -0.016, 0.786)), 0.011),
            (Vector((0.125, -0.008, 0.764)), 0.0015),
        ], 0.46, 0.0),
    ]

    for lname, pts, flat, tilt in strands:
        objs.append(make_ribbon_strand(lname, pts, col, mats["hair"], flat_ratio=flat, tilt_deg=tilt, res_u=16, subsurf=1))

    return objs


# ---------------------------------------------------------------------------
# 3. EMBROIDERED WHITE KUFI / TAQIYAH CAP (clean outward normals + crisp knit)
# ---------------------------------------------------------------------------
def build_kufi_cap(col, mats):
    """
    Hemispherical white embroidered dome cap sitting snugly on the upper crown,
    tilted gently back (~12 deg) matching model.avif, cleanly enveloping top of hair.
    """
    n_u = 64
    n_v = 28

    rings = []
    for iv in range(n_v):
        t = iv / (n_v - 1)  # 0 at rim, 1 at crown
        if t < 0.24:
            s = t / 0.24
            lip = 0.0032 * math.sin(math.pi * s)
            rad = 0.141 + lip - 0.002 * s
            z = 0.036 * s
        else:
            s = (t - 0.24) / 0.76
            phi = s * (math.pi * 0.5)
            rad = 0.139 * math.cos(phi)
            z = 0.036 + 0.098 * (math.sin(phi) ** 0.90)
            if iv == n_v - 1:
                rad = 0.0025

        ring = []
        for iu in range(n_u):
            ang = 2.0 * math.pi * iu / n_u
            px = math.cos(ang) * rad * 0.99
            py = math.sin(ang) * rad * 1.03
            ring.append(Vector((px, py, z)))
        rings.append(ring)

    bm = build_lofted_tube(rings, close_loop=True, cap_bottom=False, cap_top=True)

    # Guarantee normals point strictly outward from center (0, 0, 0.02)
    center = Vector((0.0, 0.0, 0.02))
    bm.normal_update()
    sample_f = bm.faces[len(bm.faces) // 2]
    out_dir = (sample_f.calc_center_median() - center).normalized()
    if sample_f.normal.dot(out_dir) < 0:
        bmesh.ops.reverse_faces(bm, faces=bm.faces)
        bm.normal_update()

    kufi = create_mesh_object("Kufi_Cap", bm, col, mats["kufi"], subsurf=2)

    sol = kufi.modifiers.new("Solidify", type='SOLIDIFY')
    sol.thickness = 0.009
    sol.offset = -1.0  # thicken strictly inward
    sol.use_rim = True

    kufi.location = (0.0, 0.010, 0.854)
    kufi.rotation_euler = Euler((math.radians(-12.5), 0.0, 0.0), 'XYZ')
    return kufi


# ---------------------------------------------------------------------------
# 4. KURTA / THOBE (smooth sloped shoulders, tailored drape, side slits, 2 buttons)
# ---------------------------------------------------------------------------
def build_kurta(col, mats):
    objs = []

    n_seg = 64
    n_z = 34
    z_bottom = 0.228
    z_top = 0.620
    z_slit = 0.304
    half = n_seg // 2

    def body_profile(t):
        # Smooth tailored A-line with soft rounded shoulders sloping into neck collar
        if t < 0.70:
            s = t / 0.70
            rx = 0.144 - 0.026 * (s ** 1.15)
            ry = 0.104 - 0.016 * (s ** 1.10)
            yc = 0.004 * (1.0 - s)
        elif t < 0.86:
            # Upper chest gently broadening slightly to shoulder cap
            s = (t - 0.70) / 0.16
            rx = 0.118 + 0.004 * math.sin(math.pi * s)
            ry = 0.088 - 0.010 * s
            yc = 0.0
        else:
            # Smooth rounded shoulder slope into mandarin collar base (r ~ 0.050)
            s = (t - 0.86) / 0.14
            smooth = s * s * (3.0 - 2.0 * s)
            rx = 0.118 * (1.0 - smooth) + 0.050 * smooth
            ry = 0.078 * (1.0 - smooth) + 0.049 * smooth
            yc = 0.0
        return rx, ry, yc

    def eval_point(ang, z, t, slit_offset_y=0.0):
        rx, ry, yc = body_profile(t)
        drape_env = max(0.0, 1.0 - (t / 0.76)) ** 1.25
        # Keep center front placket area smooth
        front_calm = 1.0 - 0.80 * math.exp(-((math.sin(ang) + 1.0) / 0.24) ** 2)
        fold = (
            0.0052 * math.sin(ang * 5.0 + 0.5)
            + 0.0028 * math.cos(ang * 9.0 - 0.3)
        ) * drape_env * front_calm

        c = math.cos(ang)
        s = math.sin(ang)
        px = c * (rx + fold)
        py = yc + s * (ry + fold) + slit_offset_y
        pz = z
        # Gentle anatomical shoulder drop on the sides (|c| near 1) near upper torso
        if t > 0.76:
            sh_w = ((t - 0.76) / 0.24) * (1.0 - ((t - 0.76) / 0.24) * 0.45)
            pz -= 0.012 * sh_w * (c * c)
        return Vector((px, py, pz))

    bm = bmesh.new()
    uv_layer = bm.loops.layers.uv.new("UVMap")
    back_rows = []
    front_rows = []

    for iz in range(n_z):
        t = iz / (n_z - 1)
        z = z_bottom + t * (z_top - z_bottom)
        is_slit = z < z_slit
        slit_frac = max(0.0, (z_slit - z) / (z_slit - z_bottom)) if is_slit else 0.0
        slit_gap = 0.015 * (slit_frac ** 1.15)

        b_row = []
        f_row = []
        for k in range(half + 1):
            ang_b = math.pi * k / half
            end_w = math.exp(-((min(k, half - k)) / 3.0) ** 2)
            b_row.append(bm.verts.new(eval_point(ang_b, z, t, slit_offset_y=+slit_gap * end_w)))

        for k in range(half + 1):
            ang_f = math.pi + math.pi * k / half
            end_w = math.exp(-((min(k, half - k)) / 3.0) ** 2)
            if not is_slit and k == 0:
                f_row.append(b_row[half])
            elif not is_slit and k == half:
                f_row.append(b_row[0])
            else:
                f_row.append(bm.verts.new(eval_point(ang_f, z, t, slit_offset_y=-slit_gap * end_w)))

        back_rows.append(b_row)
        front_rows.append(f_row)

    bm.verts.ensure_lookup_table()
    for iz in range(n_z - 1):
        v0 = iz / (n_z - 1)
        v1 = (iz + 1) / (n_z - 1)
        for k in range(half):
            u0 = 0.5 * k / half
            u1 = 0.5 * (k + 1) / half
            f = bm.faces.new((back_rows[iz][k], back_rows[iz][k + 1], back_rows[iz + 1][k + 1], back_rows[iz + 1][k]))
            for loop, uv in zip(f.loops, [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]):
                loop[uv_layer].uv = uv
        for k in range(half):
            u0 = 0.5 + 0.5 * k / half
            u1 = 0.5 + 0.5 * (k + 1) / half
            f = bm.faces.new((front_rows[iz][k], front_rows[iz][k + 1], front_rows[iz + 1][k + 1], front_rows[iz + 1][k]))
            for loop, uv in zip(f.loops, [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]):
                loop[uv_layer].uv = uv

    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    kurta_body = create_mesh_object("Kurta_Body", bm, col, mats["kurta"], subsurf=2)
    sol = kurta_body.modifiers.new("Solidify", type='SOLIDIFY')
    sol.thickness = 0.0068
    sol.offset = -0.85
    sol.use_rim = True
    objs.append(kurta_body)

    # B. Snug Mandarin / Band Collar (tight, neat fit around child's neck — no ugly gap!)
    n_c = 44
    n_cz = 8
    z_c0, z_c1 = 0.614, 0.648
    collar_rings = []
    gap_rad = math.radians(5.5)
    ang_start = -0.5 * math.pi + gap_rad
    ang_end = 1.5 * math.pi - gap_rad

    for iz in range(n_cz):
        t = iz / (n_cz - 1)
        z = z_c0 + t * (z_c1 - z_c0)
        r_x = 0.052 - 0.004 * t
        r_y = 0.050 - 0.004 * t
        ring = []
        for j in range(n_c):
            ang = ang_start + (ang_end - ang_start) * (j / (n_c - 1))
            ring.append(Vector((math.cos(ang) * r_x, 0.001 + math.sin(ang) * r_y, z)))
        collar_rings.append(ring)

    bm_col = build_lofted_tube(collar_rings, close_loop=False)
    collar = create_mesh_object("Kurta_Collar", bm_col, col, mats["kurta"], subsurf=2)
    sol_c = collar.modifiers.new("Solidify", type='SOLIDIFY')
    sol_c.thickness = 0.006
    sol_c.offset = 0.45
    sol_c.use_rim = True
    objs.append(collar)

    # C. Front Placket (cleanly hugs front chest curve, neat rounded bottom tab)
    bm_p = bmesh.new()
    uv_p = bm_p.loops.layers.uv.new("UVMap")
    p_rows = 18
    p_cols = 8
    z_p_top = 0.618
    z_p_bot = 0.474
    half_w = 0.015

    def placket_front_y(z):
        t_body = max(0.0, min(1.0, (z - z_bottom) / (z_top - z_bottom)))
        _, ry_b, yc_b = body_profile(t_body)
        return yc_b - ry_b - 0.0048

    p_grid = []
    for ir in range(p_rows):
        v_t = ir / (p_rows - 1)
        z = z_p_bot + v_t * (z_p_top - z_p_bot)
        t_body = max(0.0, min(1.0, (z - z_bottom) / (z_top - z_bottom)))
        rx_b, ry_b, yc_b = body_profile(t_body)
        w_scale = 1.0
        if v_t < 0.16:
            s = v_t / 0.16
            w_scale = math.sqrt(max(0.10, 1.0 - (1.0 - s) ** 2))

        row = []
        for ic in range(p_cols):
            u_t = ic / (p_cols - 1)
            x = (u_t * 2.0 - 1.0) * half_w * w_scale
            ell_y = yc_b - ry_b * math.sqrt(max(0.0, 1.0 - (x / max(0.02, rx_b)) ** 2))
            pillow = 0.0020 * math.sin(math.pi * u_t)
            y = ell_y - 0.0048 - pillow
            row.append(bm_p.verts.new(Vector((x, y, z))))
        p_grid.append(row)

    for ir in range(p_rows - 1):
        for ic in range(p_cols - 1):
            f = bm_p.faces.new((p_grid[ir][ic], p_grid[ir][ic + 1], p_grid[ir + 1][ic + 1], p_grid[ir + 1][ic]))
            for loop in f.loops:
                loop[uv_p].uv = (0.5, 0.5)

    bmesh.ops.recalc_face_normals(bm_p, faces=bm_p.faces)
    bm_p.normal_update()
    # Ensure placket normals point strictly outward toward front (-Y)
    if bm_p.faces[0].normal.y > 0:
        bmesh.ops.reverse_faces(bm_p, faces=bm_p.faces)
        bm_p.normal_update()

    placket = create_mesh_object("Kurta_Placket", bm_p, col, mats["kurta"], subsurf=2)
    sol_p = placket.modifiers.new("Solidify", type='SOLIDIFY')
    sol_p.thickness = 0.0065
    sol_p.offset = -1.0  # thicken strictly BACKWARD into chest (+Y), never swallowing buttons!
    sol_p.use_rim = True
    objs.append(placket)

    # D. Two Clearly Visible Kurta Buttons (sitting cleanly proud on the front of the placket!)
    for idx, z_btn in enumerate((0.588, 0.536), start=1):
        # Front surface of placket center is placket_front_y(z) - 0.0020 (pillow peak)
        y_surface = placket_front_y(z_btn) - 0.0020
        y_above = placket_front_y(z_btn + 0.008)
        y_below = placket_front_y(z_btn - 0.008)
        slope_rad = math.atan2(y_above - y_below, 0.016)

        bm_b = bmesh.new()
        bmesh.ops.create_uvsphere(bm_b, u_segments=24, v_segments=14, radius=1.0)
        for v in bm_b.verts:
            x, y, z = v.co.x, v.co.y, v.co.z
            bx = x * 0.0078
            bz = z * 0.0078
            by = y * 0.0038
            r2 = x * x + z * z
            # Crisp raised rim + gentle recessed dish on front face (-y)
            if y < 0 and r2 < 0.52:
                by += 0.0018 * (1.0 - r2 / 0.52)
            v.co = Vector((bx, by, bz))

        btn = create_mesh_object(f"Kurta_Button_{idx}", bm_b, col, mats["button"], subsurf=1)
        btn.location = (0.0, y_surface - 0.0026, z_btn)
        btn.rotation_euler = Euler((-slope_rad, 0.0, 0.0), 'XYZ')
        objs.append(btn)

    # E. Smooth Natural Draped Sleeves + Folded Cuffs (top tucked smoothly inside shoulder slope!)
    for side, sgn in (("L", 1.0), ("R", -1.0)):
        sleeve_rings_spec = [
            (0.088, 0.002, 0.572, 0.025, 0.036, 44.0),  # tucked smoothly inside torso (zero lip!)
            (0.107, 0.003, 0.566, 0.036, 0.042, 30.0),  # seamless shoulder transition
            (0.123, 0.004, 0.546, 0.042, 0.043, 18.0),  # upper arm
            (0.136, 0.005, 0.510, 0.041, 0.041, 12.0),  # mid upper arm
            (0.148, 0.006, 0.468, 0.039, 0.039, 9.0),   # elbow
            (0.158, 0.004, 0.422, 0.037, 0.037, 7.0),   # forearm
            (0.165, 0.000, 0.385, 0.035, 0.035, 5.0),   # wrist enter cuff
        ]

        n_sseg = 28
        s_rings = []
        for idx_s, (cx_s, cy_s, cz_s, rx_s, ry_s, tilt_deg) in enumerate(sleeve_rings_spec):
            center = Vector((sgn * cx_s, cy_s, cz_s))
            rot = Matrix.Rotation(math.radians(sgn * tilt_deg), 3, 'Y')
            ring = []
            for j in range(n_sseg):
                ang = 2.0 * math.pi * j / n_sseg
                crease = 1.0 + 0.022 * math.sin(ang * 3.0 + idx_s * 0.8) if 2 <= idx_s <= 5 else 1.0
                local_pt = Vector((math.cos(ang) * rx_s * crease, math.sin(ang) * ry_s * crease, 0.0))
                ring.append(center + (rot @ local_pt))
            s_rings.append(ring)

        bm_sl = build_lofted_tube(s_rings, close_loop=True, cap_bottom=True, cap_top=False)
        sleeve = create_mesh_object(f"Kurta_Sleeve_{side}", bm_sl, col, mats["kurta"], subsurf=2)
        sol_sl = sleeve.modifiers.new("Solidify", type='SOLIDIFY')
        sol_sl.thickness = 0.0055
        sol_sl.offset = -0.85
        sol_sl.use_rim = True
        objs.append(sleeve)

        # Distinct folded wrist cuff band
        cuff_spec = [
            (0.164, 0.001, 0.394, 0.037, 0.037, 5.0),
            (0.166, -0.001, 0.378, 0.039, 0.039, 4.0),
            (0.168, -0.003, 0.360, 0.038, 0.038, 3.0),
        ]
        c_rings = []
        for cx_c, cy_c, cz_c, rx_c, ry_c, tilt_deg in cuff_spec:
            center = Vector((sgn * cx_c, cy_c, cz_c))
            rot = Matrix.Rotation(math.radians(sgn * tilt_deg), 3, 'Y')
            ring = []
            for j in range(n_sseg):
                ang = 2.0 * math.pi * j / n_sseg
                local_pt = Vector((math.cos(ang) * rx_c, math.sin(ang) * ry_c, 0.0))
                ring.append(center + (rot @ local_pt))
            c_rings.append(ring)

        bm_cf = build_lofted_tube(c_rings, close_loop=True)
        cuff = create_mesh_object(f"Kurta_Cuff_{side}", bm_cf, col, mats["kurta"], subsurf=2)
        sol_cf = cuff.modifiers.new("Solidify", type='SOLIDIFY')
        sol_cf.thickness = 0.0065
        sol_cf.offset = -0.8
        sol_cf.use_rim = True
        objs.append(cuff)

    return objs


# ---------------------------------------------------------------------------
# 5. PANTS (Matching cream trousers with ankle cuffs)
# ---------------------------------------------------------------------------
def build_pants(col, mats):
    objs = []

    bm_pel = bmesh.new()
    bmesh.ops.create_uvsphere(bm_pel, u_segments=24, v_segments=14, radius=1.0)
    for v in bm_pel.verts:
        v.co = Vector((v.co.x * 0.114, v.co.y * 0.086, 0.310 + v.co.z * 0.068))
    pelvis = create_mesh_object("Pants_Pelvis", bm_pel, col, mats["pants"], subsurf=1)
    objs.append(pelvis)

    for side, sgn in (("L", 1.0), ("R", -1.0)):
        n_seg = 32
        levels = [
            (0.066, sgn * 0.066, -0.002, 0.043, 0.043),
            (0.086, sgn * 0.066, -0.001, 0.045, 0.045),
            (0.125, sgn * 0.068, 0.000, 0.051, 0.050),
            (0.175, sgn * 0.069, 0.002, 0.057, 0.055),
            (0.235, sgn * 0.069, 0.001, 0.063, 0.061),
            (0.310, sgn * 0.065, 0.000, 0.067, 0.065),
        ]
        rings = []
        for idx, (z, cx, cy, rx, ry) in enumerate(levels):
            ring = []
            for j in range(n_seg):
                ang = 2.0 * math.pi * j / n_seg
                wrinkle = 1.0 + 0.020 * math.sin(ang * 4.0 + idx * 1.1) if 1 <= idx <= 4 else 1.0
                ring.append(Vector((cx + math.cos(ang) * rx * wrinkle, cy + math.sin(ang) * ry * wrinkle, z)))
            rings.append(ring)

        bm_leg = build_lofted_tube(rings, close_loop=True, cap_bottom=False, cap_top=True)
        leg = create_mesh_object(f"Pants_Leg_{side}", bm_leg, col, mats["pants"], subsurf=2)
        sol = leg.modifiers.new("Solidify", type='SOLIDIFY')
        sol.thickness = 0.006
        sol.offset = -0.85
        sol.use_rim = True
        objs.append(leg)

        c_rings = []
        for z, rad in ((0.064, 0.0455), (0.075, 0.0462), (0.086, 0.0452)):
            ring = []
            for j in range(n_seg):
                ang = 2.0 * math.pi * j / n_seg
                ring.append(Vector((sgn * 0.066 + math.cos(ang) * rad, -0.002 + math.sin(ang) * rad, z)))
            c_rings.append(ring)
        bm_ac = build_lofted_tube(c_rings, close_loop=True)
        ankle_cuff = create_mesh_object(f"Pants_AnkleCuff_{side}", bm_ac, col, mats["pants"], subsurf=2)
        sol_ac = ankle_cuff.modifiers.new("Solidify", type='SOLIDIFY')
        sol_ac.thickness = 0.005
        sol_ac.offset = -0.8
        sol_ac.use_rim = True
        objs.append(ankle_cuff)

    return objs


# ---------------------------------------------------------------------------
# 6. CUTE PLUMP CHIBI HANDS (5 soft rounded fingers in natural Qawmah pose)
# ---------------------------------------------------------------------------
def build_hands(col, mats):
    objs = []

    for side, sgn in (("L", 1.0), ("R", -1.0)):
        wx = sgn * 0.168
        wy = -0.003

        # Smooth wrist emerging from sleeve cuff
        w_rings = []
        for z, rx, ry in ((0.392, 0.023, 0.022), (0.362, 0.021, 0.021), (0.344, 0.020, 0.025)):
            ring = []
            for j in range(20):
                ang = 2.0 * math.pi * j / 20
                ring.append(Vector((wx + math.cos(ang) * rx, wy + math.sin(ang) * ry, z)))
            w_rings.append(ring)
        bm_w = build_lofted_tube(w_rings, close_loop=True, cap_bottom=True, cap_top=True)
        wrist = create_mesh_object(f"Wrist_{side}", bm_w, col, mats["skin"], subsurf=2)
        objs.append(wrist)

        # Plump child palm
        bm_p = bmesh.new()
        bmesh.ops.create_uvsphere(bm_p, u_segments=24, v_segments=16, radius=1.0)
        for v in bm_p.verts:
            x, y, z = v.co.x, v.co.y, v.co.z
            px = x * 0.0185
            py = y * 0.0295
            pz = z * 0.0315
            taper = 1.0 - 0.14 * z
            py *= taper
            if x * sgn < 0:
                px *= 0.86
            v.co = Vector((wx + px, wy + py, 0.332 + pz))
        palm = create_mesh_object(f"Hand_Palm_{side}", bm_p, col, mats["skin"], subsurf=2)
        objs.append(palm)

        # 4 Plump softly curved child fingers (closer together, cuter silhouette)
        finger_specs = [
            ("Index",  -0.0175, 0.037, 0.0080, 0.011),
            ("Middle", -0.0055, 0.041, 0.0082, 0.012),
            ("Ring",   +0.0065, 0.037, 0.0078, 0.011),
            ("Pinky",  +0.0175, 0.029, 0.0068, 0.010),
        ]
        for fname, y_off, flen, frad, curl in finger_specs:
            pts = [
                (Vector((wx + sgn * 0.002, wy + y_off, 0.314)), frad * 1.04),
                (Vector((wx - sgn * 0.001, wy + y_off - 0.001, 0.314 - flen * 0.42)), frad * 0.96),
                (Vector((wx - sgn * (curl * 0.55), wy + y_off - 0.002, 0.314 - flen * 0.78)), frad * 0.88),
                (Vector((wx - sgn * curl, wy + y_off - 0.002, 0.314 - flen)), frad * 0.72),
            ]
            objs.append(make_curve_tube(f"Finger_{fname}_{side}", pts, col, mats["skin"], bevel_res=5, res_u=10, subsurf=1))

        # Plump cute thumb gently forward-inward
        thumb_pts = [
            (Vector((wx - sgn * 0.003, wy - 0.017, 0.338)), 0.0112),
            (Vector((wx - sgn * 0.013, wy - 0.029, 0.322)), 0.0096),
            (Vector((wx - sgn * 0.018, wy - 0.034, 0.306)), 0.0084),
            (Vector((wx - sgn * 0.016, wy - 0.032, 0.296)), 0.0068),
        ]
        objs.append(make_curve_tube(f"Thumb_{side}", thumb_pts, col, mats["skin"], bevel_res=5, res_u=10, subsurf=1))

    return objs


# ---------------------------------------------------------------------------
# 7. BARE FEET (ONE continuous sculpted ankle -> heel -> instep -> forefoot + 5 seamless toes!)
# ---------------------------------------------------------------------------
def build_feet(col, mats):
    objs = []

    for side, sgn in (("L", 1.0), ("R", -1.0)):
        # Build ONE continuous anatomical L-shaped loft from inside trouser shin -> ankle ->
        # rounded heel -> sloped dorsal instep -> forefoot/ball, resting flat on z = 0.0!
        # Zero step, zero crease from the side view!
        n_seg = 32

        # Cross-section stations along the continuous ankle-to-foot centerline.
        # Grounded standing heel + smooth front ankle curve + sloped instep + full rounded forefoot.
        stations = [
            # Upper shin inside pants (horizontal)
            ( 0.012, 0.106,  0.0, 0.029, 0.029, 0.029, False),
            ( 0.013, 0.080,  0.0, 0.026, 0.027, 0.026, False),
            # Narrowest ankle just below cuff
            ( 0.014, 0.056,  6.0, 0.024, 0.027, 0.025, False),
            # Smooth Achilles-to-heel descent (extends cleanly down to ground at heel!)
            ( 0.014, 0.034, 20.0, 0.026, 0.030, 0.028, True),
            ( 0.010, 0.019, 44.0, 0.028, 0.033, 0.030, True),
            # Firm standing heel pad -> midfoot transition
            (-0.006, 0.016, 72.0, 0.030, 0.020, 0.025, True),
            (-0.025, 0.015, 86.0, 0.033, 0.016, 0.021, True),
            (-0.044, 0.013, 90.0, 0.036, 0.014, 0.017, True),
            # Forefoot / metatarsal ball (widest part, envelopes all 5 toe roots cleanly!)
            (-0.058, 0.012, 90.0, 0.038, 0.012, 0.014, True),
            (-0.067, 0.010, 90.0, 0.034, 0.010, 0.011, True),
            (-0.072, 0.009, 90.0, 0.022, 0.008, 0.008, True),
        ]

        rings = []
        for idx_st, (cy, cz, tilt_deg, rx, r_pos, r_neg, clamp_sole) in enumerate(stations):
            rad_t = math.radians(tilt_deg)
            v_dir = Vector((0.0, math.cos(rad_t), -math.sin(rad_t)))

            ring = []
            for j in range(n_seg):
                ang = 2.0 * math.pi * j / n_seg
                ca = math.cos(ang)
                sa = math.sin(ang)

                rv = r_pos if sa >= 0 else r_neg
                x_pt = ca * rx
                pt = Vector((x_pt, cy, cz)) + v_dir * (sa * rv)

                # Grounded rounded heel pad at back-bottom of stations 3-4
                if idx_st in (3, 4) and sa > 0.25:
                    pt.y += 0.005 * (sa - 0.25)
                    if idx_st == 4:
                        pt.z -= 0.008 * (sa - 0.25)

                # Natural anatomical diagonal forefoot toe-line (big toe further forward than pinky)
                if idx_st >= 7:
                    w_front = (idx_st - 6) / 4.0
                    pt.y += 0.008 * w_front * (ca * sgn)

                # Ground the sole cleanly on z = 0.0 (tiny 2 mm medial arch at midfoot)
                if clamp_sole:
                    arch_lift = 0.0
                    if idx_st in (5, 6) and (x_pt * sgn) < 0:
                        arch_lift = 0.0022 * min(1.0, abs(x_pt) / 0.025)
                    if pt.z < arch_lift:
                        pt.z = arch_lift

                ring.append(pt)
            rings.append(ring)

        bm_foot = build_lofted_tube(rings, close_loop=True, cap_bottom=True, cap_top=True)
        foot_full = create_mesh_object(f"Foot_Continuous_{side}", bm_foot, col, mats["skin"], subsurf=2)

        # 5 Smooth Rounded Capsule-Ellipsoid Toes (NO flat cylinder caps! Roots tucked 100% inside forefoot!)
        # (name, x_local_signed, y_center, half_len_y, rx, rz)
        toe_specs = [
            ("Big",    -0.024, -0.072, 0.0175, 0.0102, 0.0094),
            ("Index",  -0.008, -0.074, 0.0155, 0.0080, 0.0080),
            ("Middle", +0.006, -0.071, 0.0140, 0.0074, 0.0074),
            ("Ring",   +0.018, -0.066, 0.0125, 0.0068, 0.0068),
            ("Pinky",  +0.028, -0.059, 0.0108, 0.0060, 0.0060),
        ]
        toe_objs = []
        for tname, tx_s, ty_c, hy, rx_t, rz_t in toe_specs:
            tx = sgn * tx_s
            bm_t = bmesh.new()
            bmesh.ops.create_uvsphere(bm_t, u_segments=20, v_segments=14, radius=1.0)
            for v in bm_t.verts:
                x, y, z = v.co.x, v.co.y, v.co.z
                # Slightly plumper rounded front tip (-y), gently sloping top, flat-ish bottom resting on z=0
                tip_round = 1.0 + 0.08 * max(0.0, -y) * (1.0 - abs(y) * 0.4)
                px = tx + x * rx_t * tip_round
                py = ty_c + y * hy
                # Flatten sole of toe smoothly onto z = 0.0, gentle rounded dome on top
                if z < 0:
                    pz = rz_t * 0.86 + z * (rz_t * 0.86)
                else:
                    # Slight gentle downward curve toward front tip (-y)
                    slope = 1.0 - 0.14 * max(0.0, -y)
                    pz = rz_t * 0.86 + z * (rz_t * 1.02 * slope)
                v.co = Vector((px, py, max(0.0, pz)))
            toe = create_mesh_object(f"Toe_{tname}_{side}", bm_t, col, mats["skin"], subsurf=2)
            toe_objs.append(toe)

        foot_pos = Vector((sgn * 0.066, -0.006, 0.0))
        foot_rot = Euler((0.0, 0.0, math.radians(-sgn * 11.0)), 'XYZ')
        for part in [foot_full] + toe_objs:
            part.location = foot_pos
            part.rotation_euler = foot_rot
            objs.append(part)

    return objs


# ---------------------------------------------------------------------------
# 8. CLEAN HUMANOID ARMATURE
# ---------------------------------------------------------------------------
def build_armature(col):
    arm_data = bpy.data.armatures.new("QawmahBoy_Rig")
    arm_obj = bpy.data.objects.new("QawmahBoy_Rig", arm_data)
    link_to_collection(arm_obj, col)

    bpy.context.view_layer.objects.active = arm_obj
    bpy.ops.object.mode_set(mode='EDIT')
    eb = arm_data.edit_bones

    def add_bone(name, head, tail, parent=None, connected=False):
        b = eb.new(name)
        b.head = Vector(head)
        b.tail = Vector(tail)
        if parent is not None:
            b.parent = parent
            b.use_connect = connected
        return b

    root = add_bone("Root", (0, 0, 0.0), (0, 0, 0.12))
    pelvis = add_bone("Pelvis", (0, 0, 0.30), (0, 0, 0.40), root)
    spine = add_bone("Spine", (0, 0, 0.40), (0, 0, 0.52), pelvis, True)
    chest = add_bone("Chest", (0, 0, 0.52), (0, 0, 0.61), spine, True)
    neck = add_bone("Neck", (0, 0, 0.61), (0, 0, 0.69), chest, True)
    head = add_bone("Head", (0, 0, 0.69), (0, 0, 0.95), neck, True)

    for side, sgn in (("L", 1.0), ("R", -1.0)):
        sh = add_bone(f"Shoulder.{side}", (sgn * 0.03, 0, 0.58), (sgn * 0.11, 0, 0.57), chest)
        ua = add_bone(f"UpperArm.{side}", (sgn * 0.11, 0, 0.57), (sgn * 0.148, 0.005, 0.47), sh, True)
        fa = add_bone(f"Forearm.{side}", (sgn * 0.148, 0.005, 0.47), (sgn * 0.168, -0.003, 0.36), ua, True)
        hd = add_bone(f"Hand.{side}", (sgn * 0.168, -0.003, 0.36), (sgn * 0.168, -0.003, 0.28), fa, True)

        th = add_bone(f"Thigh.{side}", (sgn * 0.068, 0, 0.30), (sgn * 0.068, 0, 0.17), pelvis)
        sn = add_bone(f"Shin.{side}", (sgn * 0.068, 0, 0.17), (sgn * 0.068, 0, 0.045), th, True)
        ft = add_bone(f"Foot.{side}", (sgn * 0.068, 0, 0.045), (sgn * 0.072, -0.075, 0.015), sn, True)

    bpy.ops.object.mode_set(mode='OBJECT')
    arm_obj.show_in_front = True
    return arm_obj


# ---------------------------------------------------------------------------
# 9. STUDIO LIGHTING & RENDERING (crisp bright white studio backdrop + Pixar lighting)
# ---------------------------------------------------------------------------
def setup_studio(col_studio, res=768, samples=36):
    scene = bpy.context.scene
    scene.render.engine = 'CYCLES'
    scene.cycles.device = 'CPU'
    scene.cycles.samples = samples
    scene.cycles.use_adaptive_sampling = True
    scene.cycles.use_denoising = True
    scene.cycles.max_bounces = 6
    scene.cycles.diffuse_bounces = 3
    scene.cycles.glossy_bounces = 3
    scene.render.resolution_x = res
    scene.render.resolution_y = res
    scene.render.film_transparent = False
    scene.view_settings.view_transform = 'AgX'
    scene.view_settings.look = 'AgX - Medium Low Contrast'
    scene.view_settings.exposure = 0.05

    # Pure clean studio white background for camera rays, soft warm ambient for lighting rays
    world = bpy.data.worlds.new("StudioWorld")
    scene.world = world
    nt = world.node_tree
    nt.nodes.clear()

    out_node = nt.nodes.new("ShaderNodeOutputWorld")
    mix_node = nt.nodes.new("ShaderNodeMixShader")
    lp_node = nt.nodes.new("ShaderNodeLightPath")
    bg_lit = nt.nodes.new("ShaderNodeBackground")
    bg_cam = nt.nodes.new("ShaderNodeBackground")

    bg_lit.inputs["Color"].default_value = (0.96, 0.96, 0.98, 1.0)
    bg_lit.inputs["Strength"].default_value = 0.52
    bg_cam.inputs["Color"].default_value = (0.97, 0.97, 0.98, 1.0)
    bg_cam.inputs["Strength"].default_value = 2.60  # soft off-white backdrop so white kufi stays crisp

    nt.links.new(lp_node.outputs["Is Camera Ray"], mix_node.inputs["Fac"])
    nt.links.new(bg_lit.outputs["Background"], mix_node.inputs[1])
    nt.links.new(bg_cam.outputs["Background"], mix_node.inputs[2])
    nt.links.new(mix_node.outputs["Shader"], out_node.inputs["Surface"])

    # Soft 3-point Pixar-style studio lights
    def add_area_light(name, loc, target, energy, size, color=(1.0, 1.0, 1.0)):
        ldata = bpy.data.lights.new(name, type='AREA')
        ldata.energy = energy
        ldata.size = size
        ldata.color = color
        lobj = bpy.data.objects.new(name, ldata)
        link_to_collection(lobj, col_studio)
        lobj.location = Vector(loc)
        direction = Vector(target) - Vector(loc)
        lobj.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
        return lobj

    center = (0.0, 0.0, 0.49)
    add_area_light("KeyLight",  (-1.3, -1.7, 1.55), center, energy=145.0, size=1.2, color=(1.0, 0.96, 0.91))
    add_area_light("FillLight", (1.7, -1.3, 1.05),  center, energy=62.0,  size=1.8, color=(0.93, 0.96, 1.0))
    add_area_light("RimLight",  (0.7, 1.8, 1.45),   center, energy=95.0,  size=1.1, color=(1.0, 0.98, 0.95))

    # Subtle shadow-catcher floor plane so bare feet ground softly
    bm_fl = bmesh.new()
    bmesh.ops.create_grid(bm_fl, x_segments=1, y_segments=1, size=2.5)
    mesh_fl = bpy.data.meshes.new("StudioFloor")
    bm_fl.to_mesh(mesh_fl)
    bm_fl.free()
    floor = bpy.data.objects.new("StudioFloor", mesh_fl)
    link_to_collection(floor, col_studio)
    floor.location = (0.0, 0.0, -0.0005)
    floor.is_shadow_catcher = True

    cam_data = bpy.data.cameras.new("StudioCam")
    cam_data.lens = 68.0
    cam_obj = bpy.data.objects.new("StudioCam", cam_data)
    link_to_collection(cam_obj, col_studio)
    scene.camera = cam_obj
    return cam_obj


def aim_camera(cam_obj, loc, target, lens=68.0):
    cam_obj.data.lens = lens
    cam_obj.location = Vector(loc)
    direction = Vector(target) - Vector(loc)
    cam_obj.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()


def render_previews(cam_obj, render_dir):
    scene = bpy.context.scene
    views = [
        ("preview_34_hero.png",   (-0.84, -1.92, 0.56), (0.0, 0.0, 0.49), 66.0),
        ("preview_front.png",     (0.00,  -2.08, 0.52), (0.0, 0.0, 0.49), 66.0),
        ("preview_side.png",      (-2.08,  0.00, 0.52), (0.0, 0.0, 0.49), 66.0),
        ("preview_back.png",      (0.00,   2.08, 0.52), (0.0, 0.0, 0.49), 66.0),
        ("preview_closeup.png",   (-0.36, -0.84, 0.80), (0.0, 0.0, 0.77), 78.0),
        ("preview_foot_side.png", (-0.52, -0.05, 0.08), (0.0, -0.02, 0.045), 75.0),
    ]
    for fname, loc, tgt, lens in views:
        aim_camera(cam_obj, loc, tgt, lens)
        scene.render.filepath = os.path.join(render_dir, fname)
        bpy.ops.render.render(write_still=True)


# ---------------------------------------------------------------------------
# Main Build & Export
# ---------------------------------------------------------------------------
def main():
    clear_scene()

    col_char = get_or_create_collection("QawmahBoy_Character")
    col_rig = get_or_create_collection("QawmahBoy_Rig")
    col_studio = get_or_create_collection("Studio")

    mats = create_materials()

    char_objs = []
    char_objs.extend(build_head_and_neck(col_char, mats))
    char_objs.extend(build_hair(col_char, mats))
    char_objs.extend(build_kurta(col_char, mats))
    char_objs.extend(build_pants(col_char, mats))
    char_objs.extend(build_hands(col_char, mats))
    char_objs.extend(build_feet(col_char, mats))

    arm_obj = build_armature(col_rig)
    bpy.context.view_layer.update()

    cam_obj = setup_studio(col_studio, res=RENDER_RES, samples=RENDER_SAMPLES)

    if RENDER_DIR:
        arm_obj.hide_render = True
        arm_obj.hide_viewport = True
        render_previews(cam_obj, RENDER_DIR)
        arm_obj.hide_viewport = False

    if DO_EXPORT:
        bpy.ops.file.pack_all()
        blend_path = os.path.join(OUT_DIR, "qawmah_boy.blend")
        bpy.ops.wm.save_as_mainfile(filepath=blend_path)

        bpy.ops.object.select_all(action='DESELECT')
        for obj in char_objs:
            obj.select_set(True)
        bpy.context.view_layer.objects.active = char_objs[0]

        glb_path = os.path.join(OUT_DIR, "qawmah_boy.glb")
        bpy.ops.export_scene.gltf(
            filepath=glb_path,
            export_format='GLB',
            use_selection=True,
            export_apply=True,
            export_texcoords=True,
            export_normals=True,
            export_materials='EXPORT',
            export_yup=True,
        )

        obj_path = os.path.join(OUT_DIR, "qawmah_boy.obj")
        bpy.ops.wm.obj_export(
            filepath=obj_path,
            export_selected_objects=True,
            apply_modifiers=True,
            export_uv=True,
            export_normals=True,
            export_materials=True,
        )
        print("EXPORT_COMPLETE:", blend_path, glb_path, obj_path)


if __name__ == "__main__":
    main()
