package net.minecraft.client.renderer.tileentity;

import client.minecraft.ShadersRender;
import java.nio.FloatBuffer;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager$TexGen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.util.ResourceLocation;

public class TileEntityEndPortalRenderer extends TileEntitySpecialRenderer {
   public static final ResourceLocation END_SKY_TEXTURE = new ResourceLocation("textures/environment/end_sky.png");
   public static final ResourceLocation END_PORTAL_TEXTURE = new ResourceLocation("textures/entity/end_portal.png");
   public static final Random f = new Random(31100L);
   FloatBuffer g = GLAllocation.createDirectFloatBuffer(16);

   public void renderTileEntityAt(TileEntityEndPortal var1, double var2, double var4, double var6, float var8, int var9) {
      if (!Config.isShaders() || !ShadersRender.isTileEntityEndPortal(var1, var2, var4, var6, var8, var9, 0.75F)) {
         float var11 = (float)this.rendererDispatcher.entityX;
         float var12 = (float)this.rendererDispatcher.entityY;
         float var13 = (float)this.rendererDispatcher.entityZ;
         GlStateManager.disableLighting();
         f.setSeed(31100L);
         float var14 = 0.75F;

         for(int var15 = 0; var15 < 16; ++var15) {
            GlStateManager.pushMatrix();
            float var16 = (float)(16 - var15);
            float var17 = 0.0625F;
            float var18 = 1.0F / (var16 + 1.0F);
            if (var15 == 0) {
               this.bindTexture(END_SKY_TEXTURE);
               var18 = 0.1F;
               var16 = 65.0F;
               var17 = 0.125F;
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(770, 771);
            }

            if (var15 >= 1) {
               this.bindTexture(END_PORTAL_TEXTURE);
            }

            if (var15 == 1) {
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(1, 1);
               var17 = 0.5F;
            }

            float var19 = (float)(-(var4 + (double)var14));
            float var20 = var19 + (float)ActiveRenderInfo.getPosition().yCoord;
            float var21 = var19 + var16 + (float)ActiveRenderInfo.getPosition().yCoord;
            float var22 = var20 / var21;
            var22 = (float)(var4 + (double)var14) + var22;
            GlStateManager.translate(var11, var22, var13);
            GlStateManager.texGen(GlStateManager$TexGen.S, 9217);
            GlStateManager.texGen(GlStateManager$TexGen.T, 9217);
            GlStateManager.texGen(GlStateManager$TexGen.R, 9217);
            GlStateManager.texGen(GlStateManager$TexGen.Q, 9216);
            GlStateManager.texGen(GlStateManager$TexGen.S, 9473, this.p(1.0F, 0.0F, 0.0F, 0.0F));
            GlStateManager.texGen(GlStateManager$TexGen.T, 9473, this.p(0.0F, 0.0F, 1.0F, 0.0F));
            GlStateManager.texGen(GlStateManager$TexGen.R, 9473, this.p(0.0F, 0.0F, 0.0F, 1.0F));
            GlStateManager.texGen(GlStateManager$TexGen.Q, 9474, this.p(0.0F, 1.0F, 0.0F, 0.0F));
            GlStateManager.enableTexGenCoord(GlStateManager$TexGen.S);
            GlStateManager.enableTexGenCoord(GlStateManager$TexGen.T);
            GlStateManager.enableTexGenCoord(GlStateManager$TexGen.R);
            GlStateManager.enableTexGenCoord(GlStateManager$TexGen.Q);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0F, (float)(Minecraft.getSystemTime() % 700000L) / 700000.0F, 0.0F);
            GlStateManager.scale(var17, var17, var17);
            GlStateManager.translate(0.5F, 0.5F, 0.0F);
            GlStateManager.rotate((float)(var15 * var15 * 4321 + var15 * 9) * 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(-0.5F, -0.5F, 0.0F);
            GlStateManager.translate(-var11, -var13, -var12);
            var20 = var19 + (float)ActiveRenderInfo.getPosition().yCoord;
            GlStateManager.translate((float)ActiveRenderInfo.getPosition().xCoord * var16 / var20, (float)ActiveRenderInfo.getPosition().zCoord * var16 / var20, -var12);
            Tessellator var23 = Tessellator.getInstance();
            WorldRenderer var24 = var23.getWorldRenderer();
            var24.begin(7, DefaultVertexFormats.POSITION_COLOR);
            float var25 = (f.nextFloat() * 0.5F + 0.1F) * var18;
            float var26 = (f.nextFloat() * 0.5F + 0.4F) * var18;
            float var27 = (f.nextFloat() * 0.5F + 0.5F) * var18;
            if (var15 == 0) {
               var25 = var26 = var27 = 1.0F * var18;
            }

            var24.pos(var2, var4 + (double)var14, var6).color(var25, var26, var27, 1.0F).w();
            var24.pos(var2, var4 + (double)var14, var6 + (double)1.0F).color(var25, var26, var27, 1.0F).w();
            var24.pos(var2 + (double)1.0F, var4 + (double)var14, var6 + (double)1.0F).color(var25, var26, var27, 1.0F).w();
            var24.pos(var2 + (double)1.0F, var4 + (double)var14, var6).color(var25, var26, var27, 1.0F).w();
            var23.draw();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            this.bindTexture(END_SKY_TEXTURE);
         }

         GlStateManager.disableBlend();
         GlStateManager.disableTexGenCoord(GlStateManager$TexGen.S);
         GlStateManager.disableTexGenCoord(GlStateManager$TexGen.T);
         GlStateManager.disableTexGenCoord(GlStateManager$TexGen.R);
         GlStateManager.disableTexGenCoord(GlStateManager$TexGen.Q);
         GlStateManager.enableLighting();
      }

   }

   public FloatBuffer p(float var1, float var2, float var3, float var4) {
      this.g.clear();
      this.g.put(var1).put(var2).put(var3).put(var4);
      this.g.flip();
      return this.g;
   }

   public void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9) {
      this.renderTileEntityAt((TileEntityEndPortal)var1, var2, var4, var6, var8, var9);
   }
}
