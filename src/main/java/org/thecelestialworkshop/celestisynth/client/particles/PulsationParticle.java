package org.thecelestialworkshop.celestisynth.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class PulsationParticle extends SimpleAnimatedParticle {
   public PulsationParticle(ClientLevel pLevel, double pX, double pY, double pZ, SpriteSet pSprites) {
      super(pLevel, pX, pY, pZ, pSprites, 0.0F);
      this.lifetime = 10;
      this.quadSize = 0.75F;
      this.hasPhysics = false;
      this.setSpriteFromAge(pSprites);
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, RandomSource pRandom
      ) {
         return new PulsationParticle(pLevel, pX, pY, pZ, this.sprites);
      }
   }
}
