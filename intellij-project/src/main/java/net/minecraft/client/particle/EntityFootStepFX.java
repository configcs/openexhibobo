package net.minecraft.client.particle;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityFootStepFX extends EntityFX {
   public static final ResourceLocation FOOTPRINT_TEXTURE;
   public int footstepAge;
   public int footstepMaxAge;
   public TextureManager currentFootSteps;
   public static final long cb;

   public EntityFootStepFX(TextureManager var1, World var2, double var3, double var5, double var7) {
      super(var2, var3, var5, var7, (double)0.0F, (double)0.0F, (double)0.0F);
      this.currentFootSteps = var1;
      this.motionX = this.motionY = this.motionZ = (double)0.0F;
      this.footstepMaxAge = (int)cb;
   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float var9 = ((float)this.footstepAge + var3) / (float)this.footstepMaxAge;
      var9 *= var9;
      float var10 = 2.0F - var9 * 2.0F;
      if (var10 > 1.0F) {
         var10 = 1.0F;
      }

      var10 *= 0.2F;
      GlStateManager.disableLighting();
      float var11 = 0.125F;
      float var12 = (float)(this.posX - interpPosX);
      float var13 = (float)(this.posY - interpPosY);
      float var14 = (float)(this.posZ - interpPosZ);
      float var15 = this.worldObj.getLightBrightness(new BlockPos(this));
      this.currentFootSteps.bindTexture(FOOTPRINT_TEXTURE);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      var1.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var1.pos((double)(var12 - 0.125F), (double)var13, (double)(var14 + 0.125F)).tex((double)0.0F, (double)1.0F).color(var15, var15, var15, var10).w();
      var1.pos((double)(var12 + 0.125F), (double)var13, (double)(var14 + 0.125F)).tex((double)1.0F, (double)1.0F).color(var15, var15, var15, var10).w();
      var1.pos((double)(var12 + 0.125F), (double)var13, (double)(var14 - 0.125F)).tex((double)1.0F, (double)0.0F).color(var15, var15, var15, var10).w();
      var1.pos((double)(var12 - 0.125F), (double)var13, (double)(var14 - 0.125F)).tex((double)0.0F, (double)0.0F).color(var15, var15, var15, var10).w();
      Tessellator.getInstance().draw();
      GlStateManager.disableBlend();
      GlStateManager.enableLighting();
   }

   public void onUpdate() {
      ++this.footstepAge;
      if (this.footstepAge == this.footstepMaxAge) {
         this.setDead();
      }

   }

   public int getFXLayer() {
      return 3;
   }

   static {
      String var2 = "textures/particle/footprint.png";
      cb = 6019515704657576136L;
      FOOTPRINT_TEXTURE = new ResourceLocation(var2);
   }
}
