package org.thecelestialworkshop.celestisynth.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;

public class KeresOmenParticle extends SingleQuadParticle {
   public final SpriteSet sprites;

   public KeresOmenParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, SpriteSet pSprites) {
      super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pSprites.first());
      this.lifetime = 20 + pLevel.getRandom().nextInt(10);
      this.sprites = pSprites;
      this.gravity = 0.0F;
      this.xd = pXSpeed;
      this.yd = pYSpeed;
      this.zd = pZSpeed;
      this.hasPhysics = false;
      this.setSpriteFromAge(pSprites);
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
      float progress = (float)this.age / this.lifetime;
      this.alpha = Mth.lerp(progress, 1.0F, 0.0F);
      this.quadSize = Mth.lerp(progress, 0.45F, 0.0F);
      this.xd *= 0.8F;
      this.yd *= 0.8F;
      this.zd *= 0.8F;
   }

   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   public record Provider(SpriteSet spriteSet) implements ParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, RandomSource pRandom
      ) {
         return new KeresOmenParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, this.spriteSet);
      }
   }
}
