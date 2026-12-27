package net.minecraft.client.renderer.tileentity;

import java.util.Calendar;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelLargeChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;

public class TileEntityChestRenderer extends TileEntitySpecialRenderer {
   public static final ResourceLocation i = new ResourceLocation("textures/entity/chest/trapped_double.png");
   public static final ResourceLocation T = new ResourceLocation("textures/entity/chest/christmas_double.png");
   public static final ResourceLocation a = new ResourceLocation("textures/entity/chest/normal_double.png");
   public static final ResourceLocation C = new ResourceLocation("textures/entity/chest/trapped.png");
   public static final ResourceLocation B = new ResourceLocation("textures/entity/chest/christmas.png");
   public static final ResourceLocation z = new ResourceLocation("textures/entity/chest/normal.png");
   public ModelChest I = new ModelChest();
   public ModelChest W = new ModelLargeChest();
   public boolean isChristmas;

   public TileEntityChestRenderer() {
      Calendar var1 = Calendar.getInstance();
      if (var1.get(2) + 1 == 12 && var1.get(5) >= 24 && var1.get(5) <= 26) {
         this.isChristmas = true;
      }

   }

   public void renderTileEntityAt(TileEntityChest var1, double var2, double var4, double var6, float var8, int var9) {
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      GlStateManager.depthMask(true);
      int var11;
      if (!var1.hasWorldObj()) {
         var11 = 0;
      } else {
         Block var12 = var1.getBlockType();
         var11 = var1.getBlockMetadata();
         if (var12 instanceof BlockChest && var11 == 0) {
            ((BlockChest)var12).checkForSurroundingChests(var1.getWorld(), var1.getPos(), var1.getWorld().getBlockState(var1.getPos()));
            var11 = var1.getBlockMetadata();
         }

         var1.checkForAdjacentChests();
      }

      if (var1.adjacentChestZNeg == null && var1.adjacentChestXNeg == null) {
         ModelChest var16;
         if (var1.adjacentChestXPos == null && var1.adjacentChestZPos == null) {
            var16 = this.I;
            if (var9 >= 0) {
               this.bindTexture(DESTROY_STAGES[var9]);
               GlStateManager.matrixMode(5890);
               GlStateManager.pushMatrix();
               GlStateManager.scale(4.0F, 4.0F, 1.0F);
               GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
               GlStateManager.matrixMode(5888);
            } else if (this.isChristmas) {
               this.bindTexture(B);
            } else if (var1.getChestType() == 1) {
               this.bindTexture(C);
            } else {
               this.bindTexture(z);
            }
         } else {
            var16 = this.W;
            if (var9 >= 0) {
               this.bindTexture(DESTROY_STAGES[var9]);
               GlStateManager.matrixMode(5890);
               GlStateManager.pushMatrix();
               GlStateManager.scale(8.0F, 4.0F, 1.0F);
               GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
               GlStateManager.matrixMode(5888);
            } else if (this.isChristmas) {
               this.bindTexture(T);
            } else if (var1.getChestType() == 1) {
               this.bindTexture(i);
            } else {
               this.bindTexture(a);
            }
         }

         GlStateManager.pushMatrix();
         GlStateManager.enableRescaleNormal();
         if (var9 < 0) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }

         GlStateManager.translate((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
         GlStateManager.scale(1.0F, -1.0F, -1.0F);
         GlStateManager.translate(0.5F, 0.5F, 0.5F);
         short var13 = 0;
         if (var11 == 2) {
            var13 = 180;
         }

         if (var11 == 3) {
            var13 = 0;
         }

         if (var11 == 4) {
            var13 = 90;
         }

         if (var11 == 5) {
            var13 = -90;
         }

         if (var11 == 2 && var1.adjacentChestXPos != null) {
            GlStateManager.translate(1.0F, 0.0F, 0.0F);
         }

         if (var11 == 5 && var1.adjacentChestZPos != null) {
            GlStateManager.translate(0.0F, 0.0F, -1.0F);
         }

         GlStateManager.rotate((float)var13, 0.0F, 1.0F, 0.0F);
         GlStateManager.translate(-0.5F, -0.5F, -0.5F);
         float var14 = var1.q + (var1.lidAngle - var1.q) * var8;
         if (var1.adjacentChestZNeg != null) {
            float var15 = var1.adjacentChestZNeg.q + (var1.adjacentChestZNeg.lidAngle - var1.adjacentChestZNeg.q) * var8;
            if (var15 > var14) {
               var14 = var15;
            }
         }

         if (var1.adjacentChestXNeg != null) {
            float var19 = var1.adjacentChestXNeg.q + (var1.adjacentChestXNeg.lidAngle - var1.adjacentChestXNeg.q) * var8;
            if (var19 > var14) {
               var14 = var19;
            }
         }

         var14 = 1.0F - var14;
         var14 = 1.0F - var14 * var14 * var14;
         var16.chestLid.rotateAngleX = -(var14 * (float)Math.PI / 2.0F);
         var16.renderAll();
         GlStateManager.disableRescaleNormal();
         GlStateManager.popMatrix();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (var9 >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
         }
      }

   }

   public void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9) {
      this.renderTileEntityAt((TileEntityChest)var1, var2, var4, var6, var8, var9);
   }
}
