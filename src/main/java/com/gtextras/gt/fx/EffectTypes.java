package com.gtextras.gt.fx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import org.joml.Matrix4f;

/** Plain coloured shapes that are always bright and never hide what is behind them. */
public final class EffectTypes extends RenderType {

    /** Adds its colour to the picture. */
    static final RenderType GLOW = create("gtextras_glow", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
            1 << 16, false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    /** Covers what is behind it, which adding colour cannot do: the only way to draw something dark. */
    static final RenderType SHADE = create("gtextras_shade", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
            1 << 14, false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    /**
     * Adds its colour to the picture with a shader pack. Many packs flatten faint beacon beams into one even, grainy shade, so this
     * is drawn the way glowing eyes are, which stays smooth. Shader mods only ever let that add light, so what has to hide
     * something is first drawn in black.
     */
    public static RenderType light(ResourceLocation texture) {
        return create("gtextras_light", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1 << 16, false, false, CompositeState.builder()
                .setShaderState(RENDERTYPE_EYES_SHADER)
                .setTextureState(new TextureStateShard(texture, false, false))
                .setTransparencyState(LIGHTNING_TRANSPARENCY)
                .setWriteMaskState(COLOR_WRITE)
                .setCullState(NO_CULL)
                .setLayeringState(POLYGON_OFFSET_LAYERING)
                .createCompositeState(false));
    }

    /** A corner for {@link #light}. */
    public static void corner(VertexConsumer out, Matrix4f pose, float x, float y, float z, float r, float g, float b, float a) {
        out.vertex(pose, x, y, z).color(r, g, b, a).uv(0.5f, 0.5f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(0, 1, 0).endVertex();
    }

    /** Solid and shining by itself, without a shader pack. */
    static final RenderType SHINE = create("gtextras_shine", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
            1 << 14, false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    /** Flat shapes over the finished picture, where no shader pack gets in the way. */
    public static final RenderType FLAT = create("gtextras_flat", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
            1 << 14, false, false, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(NO_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    private EffectTypes() {
        super("", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
    }
}
