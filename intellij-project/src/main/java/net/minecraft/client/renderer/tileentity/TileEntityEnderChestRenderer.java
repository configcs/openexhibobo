package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.ResourceLocation;

public class TileEntityEnderChestRenderer extends TileEntitySpecialRenderer {
   public static final ResourceLocation ENDER_CHEST_TEXTURE;
   public ModelChest q = new ModelChest();

   public void renderTileEntityAt(TileEntityEnderChest var1, double var2, double var4, double var6, float var8, int var9) {
      int var11 = 0;
      if (var1.hasWorldObj()) {
         var11 = var1.getBlockMetadata();
      }

      if (var9 >= 0) {
         this.bindTexture(DESTROY_STAGES[var9]);
         GlStateManager.matrixMode(5890);
         GlStateManager.pushMatrix();
         GlStateManager.scale(4.0F, 4.0F, 1.0F);
         GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
         GlStateManager.matrixMode(5888);
      } else {
         this.bindTexture(ENDER_CHEST_TEXTURE);
      }

      GlStateManager.pushMatrix();
      GlStateManager.enableRescaleNormal();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.translate((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
      GlStateManager.scale(1.0F, -1.0F, -1.0F);
      GlStateManager.translate(0.5F, 0.5F, 0.5F);
      short var12 = 0;
      if (var11 == 2) {
         var12 = 180;
      }

      if (var11 == 3) {
         var12 = 0;
      }

      if (var11 == 4) {
         var12 = 90;
      }

      if (var11 == 5) {
         var12 = -90;
      }

      GlStateManager.rotate((float)var12, 0.0F, 1.0F, 0.0F);
      GlStateManager.translate(-0.5F, -0.5F, -0.5F);
      float var13 = var1.prevLidAngle + (var1.lidAngle - var1.prevLidAngle) * var8;
      var13 = 1.0F - var13;
      var13 = 1.0F - var13 * var13 * var13;
      this.q.chestLid.rotateAngleX = -(var13 * (float)Math.PI / 2.0F);
      this.q.renderAll();
      GlStateManager.disableRescaleNormal();
      GlStateManager.popMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      if (var9 >= 0) {
         GlStateManager.matrixMode(5890);
         GlStateManager.popMatrix();
         GlStateManager.matrixMode(5888);
      }

   }

   public void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9) {
      this.renderTileEntityAt((TileEntityEnderChest)var1, var2, var4, var6, var8, var9);
   }

   static {
      String var0 = "textures/entity/chest/ender.png";
      ENDER_CHEST_TEXTURE = new ResourceLocation(var0);
   }
}
