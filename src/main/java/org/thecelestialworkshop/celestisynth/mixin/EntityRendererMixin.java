package org.thecelestialworkshop.celestisynth.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.client.renderers.entity.state.CSRenderData;

/** Phantom-tagged entities burn with a translucent dark green copy of the vanilla entity fire. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
   private EntityRendererMixin() {
      throw new IllegalAccessError("Attempted to instantiate a Mixin Class!");
   }

   @Inject(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At("TAIL")
   )
   private void celestisynth$submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
      if (CSRenderData.has(state, CSRenderData.PHANTOM_FLAME)) {
         submitPhantomFlame(poseStack, submitNodeCollector, state, camera);
      }
   }

   private static void submitPhantomFlame(PoseStack pMatrixStack, SubmitNodeCollector submitNodeCollector, EntityRenderState state, CameraRenderState camera) {
      TextureAtlasSprite fireSprite0 = Minecraft.getInstance().getAtlasManager().get(ModelBakery.FIRE_0);
      TextureAtlasSprite fireSprite1 = Minecraft.getInstance().getAtlasManager().get(ModelBakery.FIRE_1);
      pMatrixStack.pushPose();
      float offsetBBWidth = state.boundingBoxWidth * 1.4F;
      pMatrixStack.scale(offsetBBWidth, offsetBBWidth, offsetBBWidth);
      float startHeight = state.boundingBoxHeight / offsetBBWidth;
      pMatrixStack.mulPose(Axis.YP.rotationDegrees(-camera.yRot));
      pMatrixStack.translate(0.0, 0.0, -0.3F + startHeight * 0.02F);
      // The vertices are built when the submission is drawn, from the pose captured here.
      submitNodeCollector.submitCustomGeometry(
         pMatrixStack, RenderTypes.entityTranslucent(ModelBakery.FIRE_0.atlasLocation()), (lastPose, blockVc) -> {
            float offsetBBHeight = startHeight;
            float xFireVertex = 0.5F;
            float yFireVertexOffset = 0.0F;
            float zFireVertex = 0.0F;
            int stackIdx = 0;

            while (offsetBBHeight > 0.0F) {
               TextureAtlasSprite curFireSprite = stackIdx % 2 == 0 ? fireSprite0 : fireSprite1;
               float curFireSpriteU0 = curFireSprite.getU0();
               float curFireSpriteV0 = curFireSprite.getV0();
               float curFireSpriteU1 = curFireSprite.getU1();
               float curFireSpriteV1 = curFireSprite.getV1();
               if (stackIdx / 2 % 2 == 0) {
                  float cachedU1 = curFireSpriteU1;
                  curFireSpriteU1 = curFireSpriteU0;
                  curFireSpriteU0 = cachedU1;
               }

               fireVertex(lastPose, blockVc, xFireVertex - 0.0F, 0.0F - yFireVertexOffset, zFireVertex, curFireSpriteU1, curFireSpriteV1);
               fireVertex(lastPose, blockVc, -xFireVertex - 0.0F, 0.0F - yFireVertexOffset, zFireVertex, curFireSpriteU0, curFireSpriteV1);
               fireVertex(lastPose, blockVc, -xFireVertex - 0.0F, 1.4F - yFireVertexOffset, zFireVertex, curFireSpriteU0, curFireSpriteV0);
               fireVertex(lastPose, blockVc, xFireVertex - 0.0F, 1.4F - yFireVertexOffset, zFireVertex, curFireSpriteU1, curFireSpriteV0);
               offsetBBHeight -= 0.45F;
               yFireVertexOffset -= 0.45F;
               xFireVertex *= 0.9F;
               zFireVertex += 0.03F;
               stackIdx++;
            }
         }
      );
      pMatrixStack.popPose();
   }

   private static void fireVertex(Pose pMatrixEntry, VertexConsumer pBuffer, float pX, float pY, float pZ, float pTexU, float pTexV) {
      pBuffer.addVertex(pMatrixEntry, pX, pY, pZ)
         .setColor(0, 20, 0, 70)
         .setUv(pTexU, pTexV)
         .setOverlay(OverlayTexture.pack(0, 10))
         .setLight(240)
         .setNormal(pMatrixEntry, 0.0F, 1.0F, 0.0F);
   }
}
