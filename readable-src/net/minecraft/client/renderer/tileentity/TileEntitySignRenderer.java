package net.minecraft.client.renderer.tileentity;

import client.minecraft.CustomColors;
import client.minecraft.Shaders;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntitySignRenderer extends TileEntitySpecialRenderer {
   public static final ResourceLocation SIGN_TEXTURE = new ResourceLocation("textures/entity/sign.png");
   public final ModelSign model = new ModelSign();
   public static double x = (double)4096.0F;

   public void renderTileEntityAt(TileEntitySign var1, double var2, double var4, double var6, float var8, int var9) {
      Block var11 = var1.getBlockType();
      GlStateManager.pushMatrix();
      float var12 = 0.6666667F;
      if (var11 == Blocks.standing_sign) {
         GlStateManager.translate((float)var2 + 0.5F, (float)var4 + 0.75F * var12, (float)var6 + 0.5F);
         float var13 = (float)(var1.getBlockMetadata() * 360) / 16.0F;
         GlStateManager.rotate(-var13, 0.0F, 1.0F, 0.0F);
         this.model.signStick.showModel = true;
      } else {
         int var20 = var1.getBlockMetadata();
         float var14 = 0.0F;
         if (var20 == 2) {
            var14 = 180.0F;
         }

         if (var20 == 4) {
            var14 = 90.0F;
         }

         if (var20 == 5) {
            var14 = -90.0F;
         }

         GlStateManager.translate((float)var2 + 0.5F, (float)var4 + 0.75F * var12, (float)var6 + 0.5F);
         GlStateManager.rotate(-var14, 0.0F, 1.0F, 0.0F);
         GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
         this.model.signStick.showModel = false;
      }

      if (var9 >= 0) {
         this.bindTexture(DESTROY_STAGES[var9]);
         GlStateManager.matrixMode(5890);
         GlStateManager.pushMatrix();
         GlStateManager.scale(4.0F, 2.0F, 1.0F);
         GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
         GlStateManager.matrixMode(5888);
      } else {
         this.bindTexture(SIGN_TEXTURE);
      }

      GlStateManager.enableRescaleNormal();
      GlStateManager.pushMatrix();
      GlStateManager.scale(var12, -var12, -var12);
      this.model.renderSign();
      GlStateManager.popMatrix();
      if (t(var1)) {
         FontRenderer var21 = this.getFontRenderer();
         float var22 = 0.015625F * var12;
         GlStateManager.translate(0.0F, 0.5F * var12, 0.07F * var12);
         GlStateManager.scale(var22, -var22, var22);
         GL11.glNormal3f(0.0F, 0.0F, -1.0F * var22);
         GlStateManager.depthMask(false);
         int var15 = 0;
         if (Config.isCustomColors()) {
            var15 = CustomColors.getSignTextColor(var15);
         }

         if (var9 < 0) {
            for(int var16 = 0; var16 < var1.signText.length; ++var16) {
               if (var1.signText[var16] != null) {
                  IChatComponent var17 = var1.signText[var16];
                  List var18 = GuiUtilRenderComponents.splitText(var17, 90, var21, false, true);
                  String var19 = var18 != null && var18.size() > 0 ? ((IChatComponent)var18.get(0)).getFormattedText() : "";
                  if (var16 == var1.lineBeingEdited) {
                     var19 = "> " + var19 + " <";
                     var21.drawStringWithShadow(var19, (float)(-var21.getStringWidthCached(var19) / 2), (float)(var16 * 10 - var1.signText.length * 5), var15);
                  } else {
                     var21.drawStringWithShadow(var19, (float)(-var21.getStringWidthCached(var19) / 2), (float)(var16 * 10 - var1.signText.length * 5), var15);
                  }
               }
            }
         }
      }

      GlStateManager.depthMask(true);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.popMatrix();
      if (var9 >= 0) {
         GlStateManager.matrixMode(5890);
         GlStateManager.popMatrix();
         GlStateManager.matrixMode(5888);
      }

   }

   public static boolean t(TileEntitySign var0) {
      if (Shaders.isShadowPass) {
         return false;
      } else if (Config.getMinecraft().currentScreen instanceof GuiEditSign) {
         return true;
      } else {
         if (!Config.zoomActive && var0.lineBeingEdited < 0) {
            Entity var1 = Config.getMinecraft().getRenderViewEntity();
            double var2 = var0.getDistanceSq(var1.posX, var1.posY, var1.posZ);
            if (var2 > x) {
               return false;
            }
         }

         return true;
      }
   }

   public static void l() {
      Minecraft var0 = Config.getMinecraft();
      double var1 = (double)Config.clamp(var0.gameSettings.fovSetting, 1.0F, 120.0F);
      double var3 = Math.max((double)1.5F * (double)var0.displayHeight / var1, (double)16.0F);
      x = var3 * var3;
   }

   public void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9) {
      this.renderTileEntityAt((TileEntitySign)var1, var2, var4, var6, var8, var9);
   }

   static {
      x = (double)4096.0F;
   }
}
