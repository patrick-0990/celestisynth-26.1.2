package org.thecelestialworkshop.celestisynth.client.renderers.entity.state;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Render state for the mod's vanilla-model projectiles: interpolated rotation plus one flag for variants. */
public class CSProjectileRenderState extends EntityRenderState {
   public float yRot;
   public float xRot;
   public boolean variant;
}
