package com.sakanadelight.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.pockyl.diegesis.api.client.MeshShape;
import com.sakanadelight.SakanaDelight;
import com.sakanadelight.mixin.SpriteContentsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Builds crisp 3D extruded voxel meshes from block-atlas sprites and dynamic glowing visual guides
 * (head-strike crosshair, directional arrows, dashed cut lines, and blade drag trails) for the Manaita.
 */
public final class SpriteVoxels {
    public static final ResourceLocation WHITE_SPRITE = SakanaDelight.id("fish_prep/white");

    private static final Map<SpriteKey, MeshShape> CACHE = new HashMap<>();
    private static BakedModel cacheVersion;

    private record SpriteKey(ResourceLocation sprite, float size, float thickness, float clipMinU, float clipMaxU) {
    }

    private SpriteVoxels() {
    }

    private static void checkReload() {
        BakedModel missing = Minecraft.getInstance().getModelManager().getMissingModel();
        if (missing != cacheVersion) {
            cacheVersion = missing;
            CACHE.clear();
        }
    }

    public static Optional<MeshShape> fromAtlas(ResourceLocation spriteId, float size, float thickness) {
        return fromAtlasClipped(spriteId, size, thickness, 0.0F, 1.0F);
    }

    /**
     * Extrudes a sprite lying flat on the board (column 0 = +X left, row 0 = +Z far/dorsal),
     * optionally clipping columns outside {@code [clipMinU, clipMaxU]} (used to progressively scrape away scales!).
     */
    public static Optional<MeshShape> fromAtlasClipped(
            ResourceLocation spriteId, float size, float thickness, float clipMinU, float clipMaxU
    ) {
        checkReload();
        SpriteKey key = new SpriteKey(spriteId, size, thickness, clipMinU, clipMaxU);
        if (CACHE.containsKey(key)) {
            return Optional.ofNullable(CACHE.get(key));
        }
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getModelManager()
                .getAtlas(InventoryMenu.BLOCK_ATLAS)
                .getSprite(spriteId);
        if (sprite == null || sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            CACHE.put(key, null);
            return Optional.empty();
        }
        MeshShape built = buildFromSprite(sprite, size, thickness, clipMinU, clipMaxU);
        CACHE.put(key, built);
        return Optional.ofNullable(built);
    }

    public static Optional<ResourceLocation> itemSprite(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        ResourceLocation spriteId = id.withPrefix("item/");
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getModelManager()
                .getAtlas(InventoryMenu.BLOCK_ATLAS)
                .getSprite(spriteId);
        if (sprite == null || sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            return Optional.empty();
        }
        return Optional.of(spriteId);
    }

    private static MeshShape buildFromSprite(
            TextureAtlasSprite sprite, float size, float thickness, float clipMinU, float clipMaxU
    ) {
        SpriteContents contents = sprite.contents();
        NativeImage image = ((SpriteContentsAccessor) contents).sakana$originalImage();
        int width = contents.width();
        int height = contents.height();
        if (width <= 0 || height <= 0) {
            return null;
        }
        int minCol = Mth.clamp(Mth.floor(clipMinU * width), 0, width);
        int maxCol = Mth.clamp(Mth.ceil(clipMaxU * width), 0, width);
        boolean[] solid = new boolean[width * height];
        boolean any = false;
        for (int r = 0; r < height; r++) {
            for (int c = minCol; c < maxCol; c++) {
                int abgr = image.getPixelRGBA(c, r);
                if ((abgr >>> 24) >= 128) {
                    solid[r * width + c] = true;
                    any = true;
                }
            }
        }
        if (!any) {
            return null;
        }

        float pixel = size / Math.max(width, height);
        MeshShape.Builder shape = MeshShape.builder();
        for (int row = 0; row < height; row++) {
            int runStart = -1;
            for (int col = 0; col <= width; col++) {
                boolean isSolid = col < width && solid[row * width + col];
                if (runStart >= 0 && !isSolid) {
                    addTopRun(shape, width, height, pixel, thickness, runStart, col, row);
                    runStart = -1;
                }
                if (!isSolid) {
                    continue;
                }
                if (runStart < 0) {
                    runStart = col;
                }
                float left = (width / 2.0F - col) * pixel;
                float right = left - pixel;
                float far = (height / 2.0F - row) * pixel;
                float near = far - pixel;
                float u = (col + 0.5F) / width;
                float v = (row + 0.5F) / height;

                if (col == 0 || !solid[row * width + (col - 1)]) {
                    addSide(shape, new Vector3f(left, 0, near), new Vector3f(left, thickness, near),
                            new Vector3f(left, thickness, far), new Vector3f(left, 0, far), 1, 0, 0, u, v);
                }
                if (col == width - 1 || !solid[row * width + (col + 1)]) {
                    addSide(shape, new Vector3f(right, 0, near), new Vector3f(right, thickness, near),
                            new Vector3f(right, thickness, far), new Vector3f(right, 0, far), -1, 0, 0, u, v);
                }
                if (row == 0 || !solid[(row - 1) * width + col]) {
                    addSide(shape, new Vector3f(left, 0, far), new Vector3f(left, thickness, far),
                            new Vector3f(right, thickness, far), new Vector3f(right, 0, far), 0, 0, 1, u, v);
                }
                if (row == height - 1 || !solid[(row + 1) * width + col]) {
                    addSide(shape, new Vector3f(left, 0, near), new Vector3f(left, thickness, near),
                            new Vector3f(right, thickness, near), new Vector3f(right, 0, near), 0, 0, -1, u, v);
                }
            }
        }
        return shape.build();
    }

    private static void addTopRun(
            MeshShape.Builder shape, int width, int height, float pixel, float thickness, int from, int to, int row
    ) {
        float west = (width / 2.0F - to) * pixel;
        float east = (width / 2.0F - from) * pixel;
        float far = (height / 2.0F - row) * pixel;
        float near = far - pixel;
        float u0 = (float) from / width;
        float u1 = (float) to / width;
        float vFar = (float) row / height;
        float vNear = (float) (row + 1) / height;
        shape.corner(west, thickness, near, u1, vNear, 0, 1, 0)
                .corner(west, thickness, far, u1, vFar, 0, 1, 0)
                .corner(east, thickness, far, u0, vFar, 0, 1, 0)
                .corner(east, thickness, near, u0, vNear, 0, 1, 0);
    }

    private static void addSide(
            MeshShape.Builder shape, Vector3f a, Vector3f b, Vector3f c, Vector3f d,
            float nx, float ny, float nz, float u, float v
    ) {
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(b));
        Vector3f[] corners = normal.dot(nx, ny, nz) >= 0 ? new Vector3f[] {a, b, c, d} : new Vector3f[] {d, c, b, a};
        for (Vector3f corner : corners) {
            shape.corner(corner.x, corner.y, corner.z, u, v, nx, ny, nz);
        }
    }

    /**
     * Builds a flat glowing pulsing target crosshair at (cx, y, cz) for the Ikejime head-strike stage.
     */
    public static MeshShape targetCrosshair(float cx, float cz, float y, float radius) {
        MeshShape.Builder shape = MeshShape.builder();
        int segments = 16;
        float inner = radius * 0.72F;
        for (int i = 0; i < segments; i++) {
            float a0 = Mth.TWO_PI * i / segments;
            float a1 = Mth.TWO_PI * (i + 1) / segments;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            addFlatQuad(shape, y,
                    cx + c0 * inner, cz + s0 * inner,
                    cx + c0 * radius, cz + s0 * radius,
                    cx + c1 * radius, cz + s1 * radius,
                    cx + c1 * inner, cz + s1 * inner);
        }
        float arm = radius * 0.55F;
        float w = 0.14F;
        addRibbon(shape, cx - arm, cz, cx + arm, cz, y, w);
        addRibbon(shape, cx, cz - arm, cx, cz + arm, y, w);
        return shape.build();
    }

    /**
     * Builds a glowing dashed directional guide line with animated chevron arrowheads pointing from (x0, z0) -> (x1, z1).
     */
    public static MeshShape directionalArrow(float x0, float z0, float x1, float z1, float y, float phase) {
        MeshShape.Builder shape = MeshShape.builder();
        float dx = x1 - x0;
        float dz = z1 - z0;
        float len = (float) Math.hypot(dx, dz);
        if (len < 0.2F) {
            return shape.build();
        }
        float dirX = dx / len;
        float dirZ = dz / len;
        float perpX = -dirZ;
        float perpZ = dirX;

        // Animated scrolling dashed shaft
        float dash = 0.65F;
        float gap = 0.45F;
        float period = dash + gap;
        float offset = (phase * 1.8F) % period;
        for (float t = -period + offset; t < len - 0.55F; t += period) {
            float a = Math.max(0.0F, t);
            float b = Math.min(len - 0.55F, t + dash);
            if (b > a + 0.08F) {
                addRibbon(shape, x0 + dirX * a, z0 + dirZ * a, x0 + dirX * b, z0 + dirZ * b, y, 0.16F);
            }
        }

        // Bold arrowhead at destination end (x1, z1)
        addChevron(shape, x1, z1, dirX, dirZ, perpX, perpZ, y, 0.95F, 0.20F);
        // Secondary chevron halfway along to make direction unmistakably clear at a glance
        float midT = len * (0.35F + 0.35F * ((phase * 0.9F) % 1.0F));
        addChevron(shape, x0 + dirX * midT, z0 + dirZ * midT, dirX, dirZ, perpX, perpZ, y, 0.72F, 0.16F);
        return shape.build();
    }

    /**
     * Builds a simple glowing line ribbon for the player's live blade drag stroke.
     */
    public static MeshShape strokeLine(float x0, float z0, float x1, float z1, float y) {
        MeshShape.Builder shape = MeshShape.builder();
        float len = (float) Math.hypot(x1 - x0, z1 - z0);
        if (len < 0.15F) {
            return shape.build();
        }
        addRibbon(shape, x0, z0, x1, z1, y, 0.19F);
        float dirX = (x1 - x0) / len;
        float dirZ = (z1 - z0) / len;
        addChevron(shape, x1, z1, dirX, dirZ, -dirZ, dirX, y, 0.55F, 0.15F);
        return shape.build();
    }

    private static void addChevron(
            MeshShape.Builder shape, float tipX, float tipZ,
            float dirX, float dirZ, float perpX, float perpZ,
            float y, float size, float width
    ) {
        float leftX = tipX - dirX * size + perpX * size * 0.75F;
        float leftZ = tipZ - dirZ * size + perpZ * size * 0.75F;
        float rightX = tipX - dirX * size - perpX * size * 0.75F;
        float rightZ = tipZ - dirZ * size - perpZ * size * 0.75F;
        addRibbon(shape, leftX, leftZ, tipX, tipZ, y, width);
        addRibbon(shape, rightX, rightZ, tipX, tipZ, y, width);
    }

    private static void addRibbon(MeshShape.Builder shape, float x0, float z0, float x1, float z1, float y, float halfWidth) {
        float dx = x1 - x0;
        float dz = z1 - z0;
        float len = (float) Math.hypot(dx, dz);
        if (len < 1.0e-4F) {
            return;
        }
        float nx = -dz / len * halfWidth;
        float nz = dx / len * halfWidth;
        addFlatQuad(shape, y,
                x0 - nx, z0 - nz,
                x0 + nx, z0 + nz,
                x1 + nx, z1 + nz,
                x1 - nx, z1 - nz);
    }

    private static void addFlatQuad(
            MeshShape.Builder shape, float y,
            float x0, float z0, float x1, float z1, float x2, float z2, float x3, float z3
    ) {
        // Ensure counter-clockwise winding when viewed from +Y above
        float crossY = (x1 - x0) * (z2 - z1) - (z1 - z0) * (x2 - x1);
        if (crossY <= 0.0F) {
            shape.corner(x0, y, z0, 0, 0, 0, 1, 0)
                    .corner(x1, y, z1, 0, 1, 0, 1, 0)
                    .corner(x2, y, z2, 1, 1, 0, 1, 0)
                    .corner(x3, y, z3, 1, 0, 0, 1, 0);
        } else {
            shape.corner(x0, y, z0, 0, 0, 0, 1, 0)
                    .corner(x3, y, z3, 1, 0, 0, 1, 0)
                    .corner(x2, y, z2, 1, 1, 0, 1, 0)
                    .corner(x1, y, z1, 0, 1, 0, 1, 0);
        }
    }
}
