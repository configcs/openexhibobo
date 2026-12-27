package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class TileEntityEnchantmentTableRenderer extends TileEntitySpecialRenderer {
   public static final ResourceLocation TEXTURE_BOOK;
   public ModelBook Q = new ModelBook();

   public void renderTileEntityAt(TileEntityEnchantmentTable var1, double var2, double var4, double var6, float var8, int var9) {
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var2 + 0.5F, (float)var4 + 0.75F, (float)var6 + 0.5F);
      float var11 = (float)var1.tickCount + var8;
      GlStateManager.translate(0.0F, 0.1F + MathHelper.sin(var11 * 0.1F) * 0.01F, 0.0F);

      float var12;
      for(var12 = var1.c - var1.e; var12 >= (float)Math.PI; var12 -= ((float)Math.PI * 2F)) {
      }

      while(var12 < -(float)Math.PI) {
         var12 += ((float)Math.PI * 2F);
      }

      float var13 = var1.e + var12 * var8;
      GlStateManager.rotate(-var13 * 180.0F / (float)Math.PI, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(80.0F, 0.0F, 0.0F, 1.0F);
      this.bindTexture(TEXTURE_BOOK);
      float var14 = var1.p + (var1.G - var1.p) * var8 + 0.25F;
      float var15 = var1.p + (var1.G - var1.p) * var8 + 0.75F;
      var14 = (var14 - (float)MathHelper.truncateDoubleToInt((double)var14)) * 1.6F - 0.3F;
      var15 = (var15 - (float)MathHelper.truncateDoubleToInt((double)var15)) * 1.6F - 0.3F;
      if (var14 < 0.0F) {
         var14 = 0.0F;
      }

      if (var15 < 0.0F) {
         var15 = 0.0F;
      }

      if (var14 > 1.0F) {
         var14 = 1.0F;
      }

      if (var15 > 1.0F) {
         var15 = 1.0F;
      }

      float var16 = var1.C + (var1.z - var1.C) * var8;
      GlStateManager.enableCull();
      this.Q.render((Entity)null, var11, var14, var15, var16, 0.0F, 0.0625F);
      GlStateManager.popMatrix();
   }

   public void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9) {
      this.renderTileEntityAt((TileEntityEnchantmentTable)var1, var2, var4, var6, var8, var9);
   }

   static {
      String var0 = "textures/entity/enchanting_table_book.png";
      TEXTURE_BOOK = new ResourceLocation(var0);
   }
}
