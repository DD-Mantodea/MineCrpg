package com.mantodea.minecrpg.client.interaction;

import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import org.joml.Matrix4f;

/**
 * CPU silhouette pick test for item models. It tests the cursor ray against
 * the baked model quads and samples the sprite alpha at the hit UV, so empty
 * pixels around sword blades and similar item textures are not clickable.
 */
public final class ItemPixelHitTest {
    private ItemPixelHitTest() {}

    /**
     * @return true/false when a baked model was available, or null when no quad
     *         model is available and the caller should use a coarse fallback.
     */
    public static Boolean test(ItemEntity entity, Vec3 rayStart, Vec3 rayEnd) {
        var minecraft = Minecraft.getInstance();
        var stack = entity.getItem();

        if (stack.isEmpty() || minecraft.level == null)
            return Boolean.FALSE;

        var model = minecraft.getItemRenderer().getModel(stack, minecraft.level, null, entity.getId());
        var pose = new PoseStack();

        // Match PhysicalItemRenderer + ItemRenderer's GROUND transform.
        pose.mulPose(Axis.XP.rotation((float) Math.PI / 2.0f));
        pose.mulPose(Axis.ZP.rotation(entity.getYRot()));
        pose.translate(0.0f, 0.0f, -0.04f);

        if (model.isGui3d()) {
            pose.translate(0.0f, 0.2f, 0.0f);
            pose.mulPose(Axis.YP.rotation(entity.getXRot()));
            pose.translate(0.0f, -0.2f, 0.0f);
        }

        model = ClientHooks.handleCameraTransforms(pose, model, ItemDisplayContext.GROUND, false);
        pose.translate(-0.5f, -0.5f, -0.5f);

        var matrix = new Matrix4f(pose.last().pose());
        var quads = model.getQuads(null, null, RandomSource.create(42));

        if (quads.isEmpty())
            return null;

        for (var quad : quads) {
            if (intersectsOpaqueQuad(quad, matrix, entity, rayStart, rayEnd))
                return Boolean.TRUE;
        }

        return Boolean.FALSE;
    }

    private static boolean intersectsOpaqueQuad(
        BakedQuad quad,
        Matrix4f matrix,
        ItemEntity entity,
        Vec3 rayStart,
        Vec3 rayEnd
    ) {
        var vertices = quad.getVertices();

        if (vertices.length < 32)
            return false;

        var corners = new Vec3[4];
        var uvs = new float[4][2];

        for (var index = 0; index < 4; index++) {
            var base = index * 8;
            var local = new Vector4f(
                Float.intBitsToFloat(vertices[base]),
                Float.intBitsToFloat(vertices[base + 1]),
                Float.intBitsToFloat(vertices[base + 2]),
                1.0f
            );
            matrix.transform(local);

            corners[index] = new Vec3(
                local.x + entity.getX(),
                local.y + entity.getY(),
                local.z + entity.getZ()
            );
            uvs[index][0] = Float.intBitsToFloat(vertices[base + 4]);
            uvs[index][1] = Float.intBitsToFloat(vertices[base + 5]);
        }

        for (var triangle = 0; triangle < 2; triangle++) {
            var a = corners[0];
            var b = corners[1];
            var c = triangle == 0 ? corners[2] : corners[3];
            var ua = uvs[0];
            var ub = uvs[1];
            var uc = uvs[triangle == 0 ? 2 : 3];
            var hit = intersectTriangle(rayStart, rayEnd, a, b, c);

            if (hit == null)
                continue;

            var u = (float) (ua[0] * hit.x + ub[0] * hit.y + uc[0] * hit.z);
            var v = (float) (ua[1] * hit.x + ub[1] * hit.y + uc[1] * hit.z);

            if (!isTransparent(quad.getSprite(), u, v))
                return true;
        }

        return false;
    }

    private static boolean isTransparent(TextureAtlasSprite sprite, float u, float v) {
        var contents = sprite.contents();
        var uSpan = sprite.getU1() - sprite.getU0();
        var vSpan = sprite.getV1() - sprite.getV0();

        if (uSpan <= 0.00001f || vSpan <= 0.00001f)
            return false;

        var pixelX = (int) Math.floor((u - sprite.getU0()) / uSpan * contents.width());
        var pixelY = (int) Math.floor((v - sprite.getV0()) / vSpan * contents.height());
        pixelX = Math.max(0, Math.min(contents.width() - 1, pixelX));
        pixelY = Math.max(0, Math.min(contents.height() - 1, pixelY));
        return contents.isTransparent(0, pixelX, pixelY);
    }

    private static Vec3 intersectTriangle(Vec3 start, Vec3 end, Vec3 a, Vec3 b, Vec3 c) {
        var direction = end.subtract(start);
        var edge1 = b.subtract(a);
        var edge2 = c.subtract(a);
        var pvec = direction.cross(edge2);
        var determinant = edge1.dot(pvec);

        if (Math.abs(determinant) < 0.0000001)
            return null;

        var inverse = 1.0 / determinant;
        var tvec = start.subtract(a);
        var u = tvec.dot(pvec) * inverse;

        if (u < 0.0 || u > 1.0)
            return null;

        var qvec = tvec.cross(edge1);
        var v = direction.dot(qvec) * inverse;

        if (v < 0.0 || u + v > 1.0)
            return null;

        var t = edge2.dot(qvec) * inverse;

        if (t < 0.0 || t > 1.0)
            return null;

        return new Vec3(1.0 - u - v, u, v);
    }
}
