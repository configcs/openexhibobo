package net.minecraft.client.renderer.tileentity;

import client.minecraft.Shaders;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityBeacon$BeamSegment;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityBeaconRenderer extends TileEntitySpecialRenderer {
   public static final ResourceLocation beaconBeam;

   public void renderTileEntityAt(TileEntityBeacon var1, double var2, double var4, double var6, float var8, int var9) {
      float var11 = var1.shouldBeamRender();
      if ((double)var11 > (double)0.0F) {
         if (Config.isShaders()) {
            Shaders.beginBeacon();
         }

         GlStateManager.alphaFunc(516, 0.1F);
         if (var11 > 0.0F) {
            Tessellator var12 = Tessellator.getInstance();
            WorldRenderer var13 = var12.getWorldRenderer();
            GlStateManager.disableFog();
            List var14 = var1.getBeamSegments();
            int var15 = 0;

            for(int var16 = 0; var16 < var14.size(); ++var16) {
               TileEntityBeacon$BeamSegment var17 = (TileEntityBeacon$BeamSegment)var14.get(var16);
               int var18 = var15 + var17.getHeight();
               this.bindTexture(beaconBeam);
               GL11.glTexParameterf(3553, 10242, 10497.0F);
               GL11.glTexParameterf(3553, 10243, 10497.0F);
               GlStateManager.disableLighting();
               GlStateManager.disableCull();
               GlStateManager.disableBlend();
               GlStateManager.depthMask(true);
               GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
               double var19 = (double)var1.getWorld().j() + (double)var8;
               double var21 = MathHelper.frac(-var19 * 0.2 - (double)MathHelper.floorDouble(-var19 * 0.1));
               float var23 = var17.getColors()[0];
               float var24 = var17.getColors()[1];
               float var25 = var17.getColors()[2];
               double var26 = var19 * 0.025 * (double)-1.5F;
               double var28 = 0.2;
               double var30 = (double)0.5F + Math.cos(var26 + 2.356194490192345) * 0.2;
               double var32 = (double)0.5F + Math.sin(var26 + 2.356194490192345) * 0.2;
               double var34 = (double)0.5F + Math.cos(var26 + (Math.PI / 4D)) * 0.2;
               double var36 = (double)0.5F + Math.sin(var26 + (Math.PI / 4D)) * 0.2;
               double var38 = (double)0.5F + Math.cos(var26 + 3.9269908169872414) * 0.2;
               double var40 = (double)0.5F + Math.sin(var26 + 3.9269908169872414) * 0.2;
               double var42 = (double)0.5F + Math.cos(var26 + 5.497787143782138) * 0.2;
               double var44 = (double)0.5F + Math.sin(var26 + 5.497787143782138) * 0.2;
               double var46 = (double)0.0F;
               double var48 = (double)1.0F;
               double var50 = (double)-1.0F + var21;
               double var52 = (double)((float)var17.getHeight() * var11) * (double)2.5F + var50;
               var13.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
               var13.pos(var2 + var30, var4 + (double)var18, var6 + var32).tex((double)1.0F, var52).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var30, var4 + (double)var15, var6 + var32).tex((double)1.0F, var50).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var34, var4 + (double)var15, var6 + var36).tex((double)0.0F, var50).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var34, var4 + (double)var18, var6 + var36).tex((double)0.0F, var52).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var42, var4 + (double)var18, var6 + var44).tex((double)1.0F, var52).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var42, var4 + (double)var15, var6 + var44).tex((double)1.0F, var50).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var38, var4 + (double)var15, var6 + var40).tex((double)0.0F, var50).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var38, var4 + (double)var18, var6 + var40).tex((double)0.0F, var52).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var34, var4 + (double)var18, var6 + var36).tex((double)1.0F, var52).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var34, var4 + (double)var15, var6 + var36).tex((double)1.0F, var50).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var42, var4 + (double)var15, var6 + var44).tex((double)0.0F, var50).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var42, var4 + (double)var18, var6 + var44).tex((double)0.0F, var52).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var38, var4 + (double)var18, var6 + var40).tex((double)1.0F, var52).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var38, var4 + (double)var15, var6 + var40).tex((double)1.0F, var50).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var30, var4 + (double)var15, var6 + var32).tex((double)0.0F, var50).color(var23, var24, var25, 1.0F).w();
               var13.pos(var2 + var30, var4 + (double)var18, var6 + var32).tex((double)0.0F, var52).color(var23, var24, var25, 1.0F).w();
               var12.draw();
               GlStateManager.enableBlend();
               GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
               GlStateManager.depthMask(false);
               var26 = 0.2;
               var28 = 0.2;
               var30 = 0.8;
               var32 = 0.2;
               var34 = 0.2;
               var36 = 0.8;
               var38 = 0.8;
               var40 = 0.8;
               var42 = (double)0.0F;
               var44 = (double)1.0F;
               var46 = (double)-1.0F + var21;
               var48 = (double)((float)var17.getHeight() * var11) + var46;
               var13.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
               var13.pos(var2 + 0.2, var4 + (double)var18, var6 + 0.2).tex((double)1.0F, var48).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.2, var4 + (double)var15, var6 + 0.2).tex((double)1.0F, var46).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.8, var4 + (double)var15, var6 + 0.2).tex((double)0.0F, var46).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.8, var4 + (double)var18, var6 + 0.2).tex((double)0.0F, var48).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.8, var4 + (double)var18, var6 + 0.8).tex((double)1.0F, var48).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.8, var4 + (double)var15, var6 + 0.8).tex((double)1.0F, var46).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.2, var4 + (double)var15, var6 + 0.8).tex((double)0.0F, var46).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.2, var4 + (double)var18, var6 + 0.8).tex((double)0.0F, var48).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.8, var4 + (double)var18, var6 + 0.2).tex((double)1.0F, var48).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.8, var4 + (double)var15, var6 + 0.2).tex((double)1.0F, var46).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.8, var4 + (double)var15, var6 + 0.8).tex((double)0.0F, var46).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.8, var4 + (double)var18, var6 + 0.8).tex((double)0.0F, var48).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.2, var4 + (double)var18, var6 + 0.8).tex((double)1.0F, var48).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.2, var4 + (double)var15, var6 + 0.8).tex((double)1.0F, var46).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.2, var4 + (double)var15, var6 + 0.2).tex((double)0.0F, var46).color(var23, var24, var25, 0.125F).w();
               var13.pos(var2 + 0.2, var4 + (double)var18, var6 + 0.2).tex((double)0.0F, var48).color(var23, var24, var25, 0.125F).w();
               var12.draw();
               GlStateManager.enableLighting();
               GlStateManager.enableTexture2D();
               GlStateManager.depthMask(true);
               var15 = var18;
            }

            GlStateManager.enableFog();
         }

         if (Config.isShaders()) {
            Shaders.endBeacon();
         }
      }

   }

   public boolean forceTileEntityRender() {
      return true;
   }

   public void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9) {
      this.renderTileEntityAt((TileEntityBeacon)var1, var2, var4, var6, var8, var9);
   }

   static {
      String var0 = "textures/entity/beacon_beam.png";
      beaconBeam = new ResourceLocation(var0);
   }
}
