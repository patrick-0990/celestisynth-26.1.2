package org.thecelestialworkshop.celestisynth.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SnowflakeParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;

public class SlowFallParticle extends SnowflakeParticle {
   public SlowFallParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, SpriteSet pSprites) {
      super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pSprites);
      this.quadSize = 0.12F * (this.random.nextFloat() * this.random.nextFloat() * 1.0F + 1.0F);
   }

   public void tick() {
      super.tick();
      float progress = (float)this.age / this.lifetime;
      this.alpha = Mth.lerp(progress, 1.0F, 0.0F);
   }

   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   public static class Ash extends SlowFallParticle {
      private final float rotSpeed = ((float)Math.random() - 0.5F) * 0.025F;
      private final float startQuadSize = 0.3F + (float)this.random.nextGaussian() * 0.25F;

      public Ash(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, SpriteSet pSprites) {
         super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pSprites);
      }

      @Override
      public void tick() {
         super.tick();
         this.oRoll = this.roll;
         this.roll = this.roll + (float) Math.PI * this.rotSpeed * 2.0F;
         float progress = (float)this.age / this.lifetime;
         this.quadSize = Mth.lerp(progress, this.startQuadSize, 0.0F);
         this.alpha = Mth.lerp(progress, 0.85F, 0.0F);
      }

      public static class Provider extends SlowFallParticle.Provider {
         public Provider(SpriteSet pSprites) {
            super(pSprites);
         }

         @Override
         public Particle createParticle(
            SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, RandomSource pRandom
         ) {
            return new SlowFallParticle.Ash(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, this.sprites);
         }
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      public final SpriteSet sprites;

      public Provider(SpriteSet pSprites) {
         this.sprites = pSprites;
      }

      public Particle createParticle(
         SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, RandomSource pRandom
      ) {
         return new SlowFallParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, this.sprites);
      }
   }
}
