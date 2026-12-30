package org.thecelestialworkshop.celestisynth.client.models.misc;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;

/**
 * Model and texture depend on the effect's visual type and animation frame. GeckoLib 5 resolves them from the
 * render state, so they are captured from the entity first.
 */
public class CSEffectEntityModel extends GeoModel<CSEffectEntity> {
   private static final DataTicket<Identifier> MODEL = DataTicket.create("celestisynth:effect_model", Identifier.class);
   private static final DataTicket<Identifier> TEXTURE = DataTicket.create("celestisynth:effect_texture", Identifier.class);
   private static final Identifier MISSING = Celestisynth.prefix("missing");

   @Override
   public void addAdditionalStateData(CSEffectEntity animatable, @Nullable Object relatedObject, GeoRenderState renderState) {
      renderState.addGeckolibData(MODEL, Celestisynth.prefix(animatable.getVisualType().getModel().getModelName()));
      renderState.addGeckolibData(
         TEXTURE,
         animatable.getVisualType().getFrames() > 0
            ? Celestisynth.prefix(
               "textures/entity/visuals/"
                  + animatable.getVisualType().getTexture()
                  + "/"
                  + animatable.getVisualType().getTexture()
                  + animatable.getFrameLevel()
                  + ".png"
            )
            : Celestisynth.prefix("textures/entity/visuals/" + animatable.getVisualType().getTexture() + ".png")
      );
   }

   @Override
   public Identifier getModelResource(GeoRenderState renderState) {
      return renderState.getOrDefaultGeckolibData(MODEL, MISSING);
   }

   @Override
   public Identifier getTextureResource(GeoRenderState renderState) {
      return renderState.getOrDefaultGeckolibData(TEXTURE, MISSING);
   }

   @Override
   public Identifier getAnimationResource(CSEffectEntity animatable) {
      return Celestisynth.prefix("cs_effect");
   }
}
