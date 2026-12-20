package at.petrak.hexcasting.client.particles;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.particles.ConjureParticleOptions;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class ConjureParticle extends SingleQuadParticle {
    private static final Random RANDOM = new Random();

    private final SpriteSet sprites;

    ConjureParticle(ClientLevel pLevel, double x, double y, double z, double dx, double dy, double dz,
        SpriteSet pSprites, int color) {
        super(pLevel, x, y, z, dx, dy, dz, pSprites.first());
        this.quadSize *= 0.9f;
        this.setParticleSpeed(dx, dy, dz);

        var r = ARGB.red(color);
        var g = ARGB.green(color);
        var b = ARGB.blue(color);
        this.setColor(r / 255f, g / 255f, b / 255f);
        this.setAlpha(0.3f);

        this.friction = 0.96F;
        this.gravity = dy != 0 && dx != 0 && dz != 0 ? -0.01F : 0F;
        this.speedUpWhenYMotionIsBlocked = true;
        this.sprites = pSprites;

        this.roll = RANDOM.nextFloat(360);
        this.oRoll = this.roll;

        this.lifetime = (int) (64.0 / ((Math.random() + 3f) * 0.25f));
        this.hasPhysics = false;
        this.setSpriteFromAge(pSprites);
    }

    @Override
    public @NotNull ParticleRenderType getGroup() {
        return CONJURE_RENDER_TYPE;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return CONJURE_LAYER;
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
        this.alpha = 1.0f - ((float) this.age / (float) this.lifetime);
        this.alpha *= 0.3f;
        this.quadSize *= 0.96f;
    }

    @Override
    public void setSpriteFromAge(@NotNull SpriteSet pSprite) {
        if (!this.removed) {
            int age = this.age * 4;
            if (age > this.lifetime) {
                age /= 4;
            }
            this.setSprite(pSprite.get(age, this.lifetime));
        }
    }

    public static class Provider implements ParticleProvider<ConjureParticleOptions> {
        private final SpriteSet sprite;

        public Provider(SpriteSet pSprites) {
            this.sprite = pSprites;
        }

        @Nullable
        @Override
        public Particle createParticle(ConjureParticleOptions type, ClientLevel level,
            double pX, double pY, double pZ,
            double pXSpeed, double pYSpeed, double pZSpeed, RandomSource random) {
            return new ConjureParticle(level, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, this.sprite, type.color());
        }
    }

    // Public: MixinQuadParticleRenderState compares against it to swap in a linear sampler.
    public static final RenderPipeline CONJURE_PIPELINE = createPipeline();

    private static RenderPipeline createPipeline() {
        RenderPipeline base = RenderPipelines.TRANSLUCENT_PARTICLE;
        var builder = RenderPipeline.builder()
            .withLocation(HexAPI.modLoc("pipeline/conjure_particle"))
            .withVertexShader(base.getVertexShader())
            .withFragmentShader(base.getFragmentShader())
            .withVertexFormat(base.getVertexFormat(), base.getVertexFormatMode())
            .withPolygonMode(base.getPolygonMode())
            .withCull(base.isCull())
            // как в оригинале: аддитивное смешивание SRC_ALPHA + ONE
            .withColorTargetState(new ColorTargetState(
                new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE)));

        for (String sampler : base.getSamplers()) {
            builder.withSampler(sampler);
        }
        for (var uniform : base.getUniforms()) {
            if (uniform.textureFormat() != null) {
                builder.withUniform(uniform.name(), uniform.type(), uniform.textureFormat());
            } else {
                builder.withUniform(uniform.name(), uniform.type());
            }
        }
        for (var define : base.getShaderDefines().values().entrySet()) {
            String value = define.getValue();
            try {
                builder.withShaderDefine(define.getKey(), Integer.parseInt(value));
            } catch (NumberFormatException e) {
                builder.withShaderDefine(define.getKey(), Float.parseFloat(value));
            }
        }
        for (String flag : base.getShaderDefines().flags()) {
            builder.withShaderDefine(flag);
        }

        // как в оригинале: depthMask(false), частицы не пишут в буфер глубины
        var baseDepth = base.getDepthStencilState();
        if (baseDepth != null) {
            builder.withDepthStencilState(new DepthStencilState(
                baseDepth.depthTest(), false,
                baseDepth.depthBiasScaleFactor(), baseDepth.depthBiasConstant()));
        }
        return builder.build();
    }

    private static final SingleQuadParticle.Layer CONJURE_LAYER =
        new SingleQuadParticle.Layer(true, TextureAtlas.LOCATION_PARTICLES, CONJURE_PIPELINE);

    public static final ParticleRenderType CONJURE_RENDER_TYPE =
        new ParticleRenderType("hexcasting:conjure");
}