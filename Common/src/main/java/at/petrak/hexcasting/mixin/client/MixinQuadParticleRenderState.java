package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.client.particles.ConjureParticle;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The original mod drew conjure particles with a bilinear-filtered particle atlas. In 26.1 the sampler is
 * passed on every bind, so we swap it only for layers that use our pipeline.
 */
@Mixin(QuadParticleRenderState.class)
public abstract class MixinQuadParticleRenderState {
    @Unique
    private static boolean hex$conjureLayer;

    @Redirect(method = "render", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V"))
    private void hex$trackPipeline(RenderPass pass, RenderPipeline pipeline) {
        hex$conjureLayer = pipeline == ConjureParticle.CONJURE_PIPELINE;
        pass.setPipeline(pipeline);
    }

    @Redirect(method = "render", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/texture/AbstractTexture;getSampler()Lcom/mojang/blaze3d/textures/GpuSampler;"))
    private GpuSampler hex$linearForConjure(AbstractTexture texture) {
        if (hex$conjureLayer) {
            return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        }
        return texture.getSampler();
    }
}