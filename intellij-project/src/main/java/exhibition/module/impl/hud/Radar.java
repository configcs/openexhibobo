package exhibition.module.impl.hud;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.event.RenderGuiEvent;
import client.management.FriendManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import client.util.ValueParser;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

public class Radar extends Module {
   public ResourceLocation resource = new ResourceLocation("textures/skeetchainmail.png");
   public String scaleKey = "SCALE";
   public String xKey = "X";
   public String yKey = "Y";
   public String sizeKey = "SIZE";
   public boolean dragging;
   float hueOffset;

   public Radar(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.scaleKey, new Setting(this.scaleKey, (double)2.0F, "Scales the radar.", 0.1, 0.1, (double)5.0F));
      this.settingMap.put(this.xKey, new Setting(this.xKey, 125, "X position for radar.", (double)5.0F, (double)1.0F, (double)1920.0F));
      this.settingMap.put(this.yKey, new Setting(this.yKey, 2, "Y position for radar.", (double)5.0F, (double)1.0F, (double)1080.0F));
      this.settingMap.put(this.sizeKey, new Setting(this.sizeKey, 125, "Size of the radar.", (double)5.0F, (double)50.0F, (double)500.0F));
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class, PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof RenderGuiEvent var3) {
         int var4 = ((Number)((Setting)this.settingMap.get(this.sizeKey)).getValue()).intValue();
         float var5 = ((Number)((Setting)this.settingMap.get(this.xKey)).getValue()).floatValue();
         float var6 = ((Number)((Setting)this.settingMap.get(this.yKey)).getValue()).floatValue();
         float var7 = mc.timer.renderPartialTicks;
         double var8 = mc.thePlayer.posX + (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * (double)var7;
         double var10 = mc.thePlayer.posZ + (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * (double)var7;
         int var12 = var3.getScaledResolution().getScaledWidth();
         int var13 = var3.getScaledResolution().getScaledHeight();
         int var14 = Mouse.getX() * var12 / mc.displayWidth;
         int var15 = var13 - Mouse.getY() * var13 / mc.displayHeight - 1;
         if ((float)var14 >= var5 && (float)var14 <= var5 + (float)var4 && (float)var15 >= var6 - 3.0F && (float)var15 <= var6 + 10.0F && Mouse.getEventButton() == 0 && Mouse.getEventButtonState()) {
            this.dragging = !this.dragging;
         }

         if (this.dragging && mc.currentScreen instanceof GuiChat) {
            Object var16 = ValueParser.parseValue(Double.toString((double)((float)var14 - (float)var4 / 2.0F)), 5);
            ((Setting)this.settingMap.get(this.xKey)).setValue(var16);
            Object var17 = ValueParser.parseValue(Double.toString((double)(var15 - 2)), 5);
            ((Setting)this.settingMap.get(this.yKey)).setValue(var17);
         } else {
            this.dragging = false;
         }

         if (this.hueOffset > 255.0F) {
            this.hueOffset = 0.0F;
         }

         float var32 = this.hueOffset;
         float var33 = this.hueOffset + 85.0F;
         float var18 = this.hueOffset + 170.0F;
         if (var32 > 255.0F) {
            var32 = 0.0F;
         }

         if (var33 > 255.0F) {
            var33 -= 255.0F;
         }

         if (var18 > 255.0F) {
            var18 -= 255.0F;
         }

         int var19 = MathHelper.hsvToRGB(var32 / 255.0F, 0.9F, 1.0F);
         int var20 = MathHelper.hsvToRGB(var33 / 255.0F, 0.9F, 1.0F);
         int var21 = MathHelper.hsvToRGB(var18 / 255.0F, 0.9F, 1.0F);
         this.hueOffset = (float)((double)this.hueOffset + 0.1);
         RenderUtil.drawBorderedRect((double)var5, (double)var6, (double)(var5 + (float)var4), (double)(var6 + (float)var4), (double)0.5F, ColorUtil.grayscale(60), ColorUtil.grayscale(10));
         RenderUtil.drawBorderedRect((double)(var5 + 1.0F), (double)(var6 + 1.0F), (double)(var5 + (float)var4 - 1.0F), (double)(var6 + (float)var4 - 1.0F), (double)1.5F, ColorUtil.grayscale(60), ColorUtil.grayscale(40));
         RenderUtil.drawBorderedRect((double)var5 + (double)2.5F, (double)var6 + (double)2.5F, (double)(var5 + (float)var4) - (double)2.5F, (double)(var6 + (float)var4) - (double)2.5F, (double)0.5F, ColorUtil.grayscale(22), ColorUtil.grayscale(60));
         GlStateManager.pushMatrix();
         ScissorUtil.clearDepthIfEmpty();
         ScissorUtil.beginScissor();
         RenderUtil.drawRectImmediate((double)(var5 + 3.0F), (double)var6 + (double)3.5F, (double)(var5 + (float)var4 - 3.0F), (double)(var6 + 4.0F), -1);
         ScissorUtil.applyDepthFunc(513);
         GlStateManager.enableAlpha();
         GlStateManager.enableBlend();
         mc.getTextureManager().bindTexture(this.resource);
         GlStateManager.translate((double)var5 + (double)2.5F, (double)var6 + (double)3.5F, (double)0.0F);
         RenderUtil.drawTextureRect((double)1.0F, (double)1.0F, -1.0F, -1.5F, (double)(var4 - 7), (double)(var4 - 8), 406.0F, 344.0F);
         GlStateManager.disableBlend();
         GlStateManager.disableAlpha();
         ScissorUtil.endScissor();
         GlStateManager.popMatrix();
         RenderUtil.drawRectImmediate((double)var5 + ((double)((float)var4 / 2.0F) - (double)0.5F), (double)var6 + (double)3.5F, (double)var5 + (double)((float)var4 / 2.0F) + (double)0.5F, (double)(var6 + (float)var4) - (double)3.5F, ColorUtil.grayscale(255, 80));
         RenderUtil.drawRectImmediate((double)var5 + (double)3.5F, (double)var6 + ((double)((float)var4 / 2.0F) - (double)0.5F), (double)(var5 + (float)var4) - (double)3.5F, (double)var6 + (double)((float)var4 / 2.0F) + (double)0.5F, ColorUtil.grayscale(255, 80));
         RenderUtil.drawHorizontalGradient((double)var5 + (double)3.5F, (double)var6 + (double)3.5F, (double)(var5 + (float)var4 / 2.0F), (double)var6 + (double)4.5F, var19, var20);
         RenderUtil.drawHorizontalGradient((double)(var5 + (float)var4 / 2.0F), (double)var6 + (double)3.5F, (double)(var5 + (float)var4) - (double)3.5F, (double)var6 + (double)4.5F, var20, var21);
         RenderUtil.drawRectImmediate((double)var5 + (double)3.5F, (double)(var6 + 4.0F), (double)(var5 + (float)var4) - (double)3.5F, (double)var6 + (double)4.5F, ColorUtil.grayscale(0, 110));

         for(Object var23 : mc.theWorld.getLoadedEntityList()) {
            if (var23 instanceof EntityPlayer var24) {
               if (var24.isEntityAlive() && var24 != mc.thePlayer && !var24.isInvisible() && !var24.isInvisibleToPlayer(mc.thePlayer)) {
                  float var25 = (float)((var24.lastTickPosX + (var24.posX - var24.lastTickPosX) * (double)var7 - var8) * ((Number)((Setting)this.settingMap.get(this.scaleKey)).getValue()).doubleValue());
                  float var26 = (float)((var24.lastTickPosZ + (var24.posZ - var24.lastTickPosZ) * (double)var7 - var10) * ((Number)((Setting)this.settingMap.get(this.scaleKey)).getValue()).doubleValue());
                  int var27;
                  if (FriendManager.isFriend(var24.getName())) {
                     var27 = mc.thePlayer.canEntityBeSeen(var24) ? ColorUtil.toArgb(0, 195, 255) : ColorUtil.toArgb(0, 195, 255);
                  } else {
                     var27 = mc.thePlayer.canEntityBeSeen(var24) ? ColorPalette.getColorRGBA_5().toArgb() : ColorPalette.getColorRGBA_6().toArgb();
                  }

                  float var28 = (float)Math.cos((double)mc.thePlayer.rotationYaw * (Math.PI / 180D));
                  float var29 = (float)Math.sin((double)mc.thePlayer.rotationYaw * (Math.PI / 180D));
                  float var30 = -(var26 * var28 - var25 * var29);
                  float var31 = -(var25 * var28 + var26 * var29);
                  if (var30 > (float)var4 / 2.0F - 5.0F) {
                     var30 = (float)var4 / 2.0F - 5.0F;
                  } else if (var30 < -((float)var4 / 2.0F - 5.0F)) {
                     var30 = -((float)var4 / 2.0F - 5.0F);
                  }

                  if (var31 > (float)var4 / 2.0F - 5.0F) {
                     var31 = (float)var4 / 2.0F - 5.0F;
                  } else if (var31 < -((float)var4 / 2.0F - 5.0F)) {
                     var31 = -((float)var4 / 2.0F - 5.0F);
                  }

                  RenderUtil.drawBorderedRect((double)(var5 + (float)var4 / 2.0F + var31) - (double)1.5F, (double)(var6 + (float)var4 / 2.0F + var30) - (double)1.5F, (double)(var5 + (float)var4 / 2.0F + var31) + (double)1.5F, (double)(var6 + (float)var4 / 2.0F + var30) + (double)1.5F, (double)0.5F, var27, ColorUtil.grayscale(0));
               }
            }
         }
      }

   }
}
