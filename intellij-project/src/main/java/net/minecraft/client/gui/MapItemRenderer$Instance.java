package net.minecraft.client.gui;

import net.minecraft.block.material.MapColor;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec4b;
import net.minecraft.world.storage.MapData;

public class MapItemRenderer$Instance {
   public final MapData mapData;
   public final DynamicTexture mapTexture;
   public final ResourceLocation location;
   public final int[] mapTextureData;
   final MapItemRenderer w;
   public static final String a = "map/";

   public MapItemRenderer$Instance(MapItemRenderer var1, MapData var2) {
      this.w = var1;
      this.mapData = var2;
      this.mapTexture = new DynamicTexture(128, 128);
      this.mapTextureData = this.mapTexture.getTextureData();
      this.location = var1.textureManager.getDynamicTextureLocation("map/" + var2.mapName, this.mapTexture);

      for(int var4 = 0; var4 < this.mapTextureData.length; ++var4) {
         this.mapTextureData[var4] = 0;
      }

   }

   public void updateMapTexture() {
      for(int var2 = 0; var2 < 16384; ++var2) {
         int var3 = this.mapData.colors[var2] & 255;
         if (var3 / 4 == 0) {
            this.mapTextureData[var2] = (var2 + var2 / 128 & 1) * 8 + 16 << 24;
         } else {
            this.mapTextureData[var2] = MapColor.mapColorArray[var3 / 4].getMapColor(var3 & 3);
         }
      }

      this.mapTexture.updateDynamicTexture();
   }

   public void render(boolean var1) {
      byte var3 = 0;
      byte var4 = 0;
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      float var7 = 0.0F;
      this.w.textureManager.bindTexture(this.location);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(1, 771, 0, 1);
      GlStateManager.disableAlpha();
      var6.begin(7, DefaultVertexFormats.POSITION_TEX);
      var6.pos((double)((float)(var3 + 0) + var7), (double)((float)(var4 + 128) - var7), (double)-0.01F).tex((double)0.0F, (double)1.0F).w();
      var6.pos((double)((float)(var3 + 128) - var7), (double)((float)(var4 + 128) - var7), (double)-0.01F).tex((double)1.0F, (double)1.0F).w();
      var6.pos((double)((float)(var3 + 128) - var7), (double)((float)(var4 + 0) + var7), (double)-0.01F).tex((double)1.0F, (double)0.0F).w();
      var6.pos((double)((float)(var3 + 0) + var7), (double)((float)(var4 + 0) + var7), (double)-0.01F).tex((double)0.0F, (double)0.0F).w();
      var5.draw();
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
      this.w.textureManager.bindTexture(MapItemRenderer.mapIcons);
      int var8 = 0;

      for(Vec4b var10 : client.util.DecompilerRuntime.<Vec4b>asIterable(this.mapData.mapDecorations.values())) {
         if (!var1 || var10.B() == 1) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)var3 + (float)var10.f() / 2.0F + 64.0F, (float)var4 + (float)var10.U() / 2.0F + 64.0F, -0.02F);
            GlStateManager.rotate((float)(var10.b() * 360) / 16.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.scale(4.0F, 4.0F, 3.0F);
            GlStateManager.translate(-0.125F, 0.125F, 0.0F);
            byte var11 = var10.B();
            float var12 = (float)(var11 % 4 + 0) / 4.0F;
            float var13 = (float)(var11 / 4 + 0) / 4.0F;
            float var14 = (float)(var11 % 4 + 1) / 4.0F;
            float var15 = (float)(var11 / 4 + 1) / 4.0F;
            var6.begin(7, DefaultVertexFormats.POSITION_TEX);
            float var16 = -0.001F;
            var6.pos((double)-1.0F, (double)1.0F, (double)((float)var8 * -0.001F)).tex((double)var12, (double)var13).w();
            var6.pos((double)1.0F, (double)1.0F, (double)((float)var8 * -0.001F)).tex((double)var14, (double)var13).w();
            var6.pos((double)1.0F, (double)-1.0F, (double)((float)var8 * -0.001F)).tex((double)var14, (double)var15).w();
            var6.pos((double)-1.0F, (double)-1.0F, (double)((float)var8 * -0.001F)).tex((double)var12, (double)var15).w();
            var5.draw();
            GlStateManager.popMatrix();
            ++var8;
         }
      }

      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0F, 0.0F, -0.04F);
      GlStateManager.scale(1.0F, 1.0F, 1.0F);
      GlStateManager.popMatrix();
   }
}
