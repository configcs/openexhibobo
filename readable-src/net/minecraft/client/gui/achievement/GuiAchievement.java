package net.minecraft.client.gui.achievement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.stats.Achievement;
import net.minecraft.util.ResourceLocation;

public class GuiAchievement extends Gui {
   public static final ResourceLocation achievementBg = new ResourceLocation("textures/gui/achievement/achievement_background.png");
   public Minecraft mc;
   public int width;
   public int height;
   public String achievementTitle;
   public String achievementDescription;
   public Achievement theAchievement;
   public long notificationTime;
   public RenderItem renderItem;
   public boolean permanentNotification;
   public static final long b = 2500L;

   public GuiAchievement(Minecraft var1) {
      this.mc = var1;
      this.renderItem = var1.getRenderItem();
   }

   public void displayAchievement(Achievement var1) {
      this.achievementTitle = I18n.format("achievement.get", new Object[0]);
      this.achievementDescription = var1.getStatName().getUnformattedText();
      this.notificationTime = Minecraft.getSystemTime();
      this.theAchievement = var1;
      this.permanentNotification = false;
   }

   public void displayUnformattedAchievement(Achievement var1) {
      this.achievementTitle = var1.getStatName().getUnformattedText();
      this.achievementDescription = var1.getDescription();
      this.notificationTime = Minecraft.getSystemTime() + b;
      this.theAchievement = var1;
      this.permanentNotification = true;
   }

   public void updateAchievementWindowScale() {
      GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      GlStateManager.matrixMode(5888);
      GlStateManager.loadIdentity();
      this.width = this.mc.displayWidth;
      this.height = this.mc.displayHeight;
      ScaledResolution var1 = new ScaledResolution(this.mc);
      this.width = var1.getScaledWidth();
      this.height = var1.getScaledHeight();
      GlStateManager.clear(256);
      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      GlStateManager.ortho((double)0.0F, (double)this.width, (double)this.height, (double)0.0F, (double)1000.0F, (double)3000.0F);
      GlStateManager.matrixMode(5888);
      GlStateManager.loadIdentity();
      GlStateManager.translate(0.0F, 0.0F, -2000.0F);
   }

   public void updateAchievementWindow() {
      if (this.theAchievement != null && this.notificationTime != 0L && Minecraft.getMinecraft().thePlayer != null) {
         double var2 = (double)(Minecraft.getSystemTime() - this.notificationTime) / (double)3000.0F;
         if (!this.permanentNotification) {
            if (var2 < (double)0.0F || var2 > (double)1.0F) {
               this.notificationTime = 0L;
               return;
            }
         } else if (var2 > (double)0.5F) {
            var2 = (double)0.5F;
         }

         this.updateAchievementWindowScale();
         GlStateManager.disableDepth();
         GlStateManager.depthMask(false);
         double var4 = var2 * (double)2.0F;
         if (var4 > (double)1.0F) {
            var4 = (double)2.0F - var4;
         }

         var4 *= (double)4.0F;
         var4 = (double)1.0F - var4;
         if (var4 < (double)0.0F) {
            var4 = (double)0.0F;
         }

         var4 *= var4;
         var4 *= var4;
         int var6 = this.width - 160;
         int var7 = 0 - (int)(var4 * (double)36.0F);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableTexture2D();
         this.mc.getTextureManager().bindTexture(achievementBg);
         GlStateManager.disableLighting();
         this.drawTexturedModalRect(var6, var7, 96, 202, 160, 32);
         if (this.permanentNotification) {
            this.mc.fontRendererObj.drawSplitString(this.achievementDescription, var6 + 30, var7 + 7, 120, -1);
         } else {
            this.mc.fontRendererObj.drawStringWithShadow(this.achievementTitle, (float)(var6 + 30), (float)(var7 + 7), -256);
            this.mc.fontRendererObj.drawStringWithShadow(this.achievementDescription, (float)(var6 + 30), (float)(var7 + 18), -1);
         }

         RenderHelper.enableGUIStandardItemLighting();
         GlStateManager.disableLighting();
         GlStateManager.enableRescaleNormal();
         GlStateManager.enableColorMaterial();
         GlStateManager.enableLighting();
         this.renderItem.renderItemAndEffectIntoGUI(this.theAchievement.theItemStack, var6 + 8, var7 + 8);
         GlStateManager.disableLighting();
         GlStateManager.depthMask(true);
         GlStateManager.enableDepth();
      }

   }

   public void clearAchievements() {
      this.theAchievement = null;
      this.notificationTime = 0L;
   }
}
