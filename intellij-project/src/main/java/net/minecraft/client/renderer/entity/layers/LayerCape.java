package net.minecraft.client.renderer.entity.layers;

import client.gui.GuiTheme;
import client.gui.click.ClickGuiSettings;
import client.management.FriendManager;
import client.minecraft.CustomItems;
import client.minecraft.Shaders;
import client.minecraft.ShadersRender;
import client.util.RenderUtil;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import exhibition.module.impl.render.SilentView;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class LayerCape implements LayerRenderer {
   public static SilentView w;
   public final RenderPlayer playerRenderer;
   public static final ResourceLocation X;

   public LayerCape(RenderPlayer var1) {
      this.playerRenderer = var1;
   }

   public void doRenderLayer(AbstractClientPlayer var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      boolean var9 = var1 instanceof EntityPlayerSP || FriendManager.isFriend(var1.getName());
      if (var1.hasPlayerInfo() && !var1.isInvisible() && var1.isWearing(EnumPlayerModelParts.CAPE) && var1.getLocationCape() != null) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.playerRenderer.bindTexture(var1.getLocationCape());
         GlStateManager.pushMatrix();
         GlStateManager.translate(0.0F, 0.0F, 0.125F);
         double var10 = var1.prevChasingPosX + (var1.chasingPosX - var1.prevChasingPosX) * (double)var4 - (var1.prevPosX + (var1.posX - var1.prevPosX) * (double)var4);
         double var12 = var1.prevChasingPosY + (var1.chasingPosY - var1.prevChasingPosY) * (double)var4 - (var1.prevPosY + (var1.posY - var1.prevPosY) * (double)var4);
         double var14 = var1.prevChasingPosZ + (var1.chasingPosZ - var1.prevChasingPosZ) * (double)var4 - (var1.prevPosZ + (var1.posZ - var1.prevPosZ) * (double)var4);
         float var16 = var1.prevRenderYawOffset;
         if (w == null) {
            w = (SilentView)Client.getModuleManager().getObjectForClass(SilentView.class);
         }

         if (w.lastSilentYaw != -1337.0F && var1 instanceof EntityPlayerSP) {
            float var17 = MathHelper.wrapAngleTo180_float(var16 - w.lastSilentYaw);
            var16 += var17;
         }

         boolean var29 = w.isSilentRotationActive() && var1 instanceof EntityPlayerSP;
         float var18 = var29 ? w.interpolateSilentYaw(var4) : var16 + (var1.renderYawOffset - var16) * var4;
         double var19 = (double)MathHelper.sin(var18 * (float)Math.PI / 180.0F);
         double var21 = (double)(-MathHelper.cos(var18 * (float)Math.PI / 180.0F));
         float var23 = (float)var12 * 10.0F;
         var23 = MathHelper.clamp_float(var23, -6.0F, 32.0F);
         float var24 = (float)(var10 * var19 + var14 * var21) * 100.0F;
         float var25 = (float)(var10 * var21 - var14 * var19) * 100.0F;
         if (var24 < 0.0F) {
            var24 = 0.0F;
         }

         if (var24 > 165.0F) {
            var24 = 165.0F;
         }

         if (var23 < -5.0F) {
            var23 = -5.0F;
         }

         float var26 = var1.prevCameraYaw + (var1.cameraYaw - var1.prevCameraYaw) * var4;
         var23 += MathHelper.sin((var1.prevDistanceWalkedModified + (var1.distanceWalkedModified - var1.prevDistanceWalkedModified) * var4) * 6.0F) * 32.0F * var26;
         if (var1.isSneaking()) {
            var23 += 25.0F;
            GlStateManager.translate(0.0F, 0.142F, -0.0178F);
         }

         GlStateManager.rotate(6.0F + var24 / 2.0F + var23, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(var25 / 2.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.rotate(-var25 / 2.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
         this.playerRenderer.getMainModel().renderCape(0.0625F);
         if (var9) {
            boolean var27 = GL11.glIsEnabled(3042);
            if (!var27) {
               GlStateManager.enableBlend();
            }

            HUD var28 = (HUD)((HUD)Client.getModuleManager().getObjectForClass(HUD.class)).getModule();
            if ((Boolean)ClickGuiSettings.showCape.getValue() && HUD.getGuiTheme() != GuiTheme.REMIX) {
               RenderUtil.applyColor(var28.getArrayColor());
               this.playerRenderer.bindTexture(Client.resource_4);
               this.playerRenderer.getMainModel().renderCape(0.0625F);
               this.w(var1, this, var2, var3, var4, var5, var6, var7, var8);
            }

            if (!var27) {
               GlStateManager.disableBlend();
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }

         GlStateManager.popMatrix();
      }

   }

   public void w(EntityLivingBase var1, LayerCape var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      if ((!Config.isCustomItems() || CustomItems.isUseGlint()) && (!Config.isShaders() || !Shaders.isShadowPass)) {
         float var11 = (float)var1.ticksExisted + var5;
         this.playerRenderer.bindTexture(X);
         if (Config.isShaders()) {
            ShadersRender.beginArmorGlint();
         }

         GlStateManager.enableBlend();
         GlStateManager.depthFunc(514);
         GlStateManager.depthMask(false);
         float var12 = 0.5F;
         GlStateManager.color(var12, var12, var12, 1.0F);

         for(int var13 = 0; var13 < 2; ++var13) {
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(768, 1);
            float var14 = 0.76F;
            GlStateManager.color(0.5F * var14, 0.25F * var14, 0.8F * var14, 1.0F);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float var15 = 0.33333334F;
            GlStateManager.scale(var15, var15, var15);
            GlStateManager.rotate(30.0F - (float)var13 * 60.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(0.0F, var11 * (0.001F + (float)var13 * 0.003F) * 20.0F, 0.0F);
            GlStateManager.matrixMode(5888);
            var2.playerRenderer.getMainModel().bipedCape.Y(var5);
         }

         GlStateManager.matrixMode(5890);
         GlStateManager.loadIdentity();
         GlStateManager.matrixMode(5888);
         GlStateManager.enableLighting();
         GlStateManager.depthMask(true);
         GlStateManager.depthFunc(515);
         GlStateManager.disableBlend();
         if (Config.isShaders()) {
            ShadersRender.endArmorGlint();
         }
      }

   }

   public boolean shouldCombineTextures() {
      return false;
   }

   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.doRenderLayer((AbstractClientPlayer)var1, var2, var3, var4, var5, var6, var7, var8);
   }

   static {
      String var0 = "textures/misc/enchanted_item_glint.png";
      X = new ResourceLocation(var0);
   }
}
