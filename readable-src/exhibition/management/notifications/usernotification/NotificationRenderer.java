package exhibition.management.notifications.usernotification;

import client.gui.click.ClickGuiSettings;
import client.management.INotification;
import client.management.NotificationRenderCallback;
import client.management.NotificationType;
import client.management.notifications.Notification;
import client.module.combat.KillAura;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import exhibition.Client;
import exhibition.module.impl.hud.TargetHUD;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class NotificationRenderer implements NotificationRenderCallback {
   public ResourceLocation resource = new ResourceLocation("textures/spotify.png");
   public ResourceLocation resource_2 = new ResourceLocation("textures/warning.png");
   public ResourceLocation resource_3 = new ResourceLocation("textures/notify.png");
   public ResourceLocation resource_4 = new ResourceLocation("textures/okay.png");
   public ResourceLocation resource_5 = new ResourceLocation("textures/info.png");

   public void renderNotifications(List var1) {
      Minecraft var3 = Minecraft.getMinecraft();
      ScaledResolution var4 = new ScaledResolution(var3);
      float var5 = (float)var4.getScaledHeight() - (float)(var1.size() * 24 + (var3.currentScreen instanceof GuiChat ? 14 : 0));
      int var6 = 0;
      if ((Boolean)ClickGuiSettings.centerNotifs.getValue() && (var3.currentScreen == null || var3.currentScreen instanceof GuiChat)) {
         var5 = (float)var4.getScaledHeight() / 2.0F + 50.0F;
      }

      boolean var7 = false;
      if (Client.INSTANCE != null && Client.getModuleManager().isClass(TargetHUD.class) && KillAura.getEntityLivingBase_2() != null) {
         var7 = true;
      }

      for(INotification var9 : client.util.DecompilerRuntime.<INotification>asIterable(var1)) {
         Notification var10 = (Notification)var9;
         String var11 = var10.getText();
         if (var11.contains("{s}")) {
            long var12 = Math.max(var10.getTime_2() + var10.getTime() - var10.getCurrentTimeMillis(), 0L);
            var11 = var11.replace("{s}", String.valueOf(MathUtil.round((double)var12 / (double)1000.0F, 1)));
         }

         String var22 = var10.getText_2();
         if (var22.contains("{s}")) {
            long var13 = Math.max(var10.getTime_2() + var10.getTime() - var10.getCurrentTimeMillis(), 0L);
            var22 = var22.replace("{s}", String.valueOf(MathUtil.round((double)var13 / (double)1000.0F, 1)));
         }

         float var23 = Client.fontManager_4.getStringWidth(var10.getText_2());
         float var14 = Client.fontManager_3.getStringWidth(var11);
         double var15 = var10.getAmount_2() >= (float)var4.getScaledWidth() ? (double)var10.getAmount_2() : (double)((float)(var4.getScaledWidth() - 23) - Math.max(var14, var23));
         if ((Boolean)ClickGuiSettings.centerNotifs.getValue() && (var3.currentScreen == null || var3.currentScreen instanceof GuiChat)) {
            var15 = var10.getAmount_2() >= (float)var4.getScaledWidth() ? (double)var10.getAmount_2() : (double)var4.getScaledWidth() / (double)2.0F + (double)(-23.0F - Math.max(var14, var23)) / (var7 && var6 < 2 ? (double)1.0F : (double)2.0F);
            var15 = MathUtil.roundToMultiple(var15, (double)0.5F);
         }

         var10.smoothValue.transitionTo(var15 + (double)3.0F, (double)var5, !(Boolean)ClickGuiSettings.centerNotifs.getValue() || var3.currentScreen != null && !(var3.currentScreen instanceof GuiChat) ? 0.3F : 0.45F);
         float var17 = var10.smoothValue.getPrimaryValue();
         GL11.glPushMatrix();
         ScissorUtil.clearDepthIfEmpty();
         ScissorUtil.beginScissor();
         RenderUtil.drawRectImmediate((double)var10.smoothValue.getPrimaryValue(), (double)var10.smoothValue.getSecondaryValue(), (double)(var10.smoothValue.getPrimaryValue() + Math.max(var14, var23) + 23.0F), (double)(var10.smoothValue.getSecondaryValue() + 23.0F), -1);
         ScissorUtil.applyEqualDepth();
         RenderUtil.drawRectImmediate((double)var10.smoothValue.getPrimaryValue(), (double)var10.smoothValue.getSecondaryValue(), (double)(var10.smoothValue.getPrimaryValue() + Math.max(var14, var23) + 23.0F), (double)(var10.smoothValue.getSecondaryValue() + 23.0F), ColorUtil.grayscale(0, 200));
         GlStateManager.pushMatrix();
         GlStateManager.enableAlpha();
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         GL11.glEnable(2881);
         GL11.glHint(3155, 4354);
         switch (var10.getNotificationType().typeName) {
            case "NOTIFY" -> var3.getTextureManager().bindTexture(this.resource_3);
            case "WARNING" -> var3.getTextureManager().bindTexture(this.resource_2);
            case "INFO" -> var3.getTextureManager().bindTexture(this.resource_5);
            case "SPOTIFY" -> var3.getTextureManager().bindTexture(this.resource);
            case "OKAY" -> var3.getTextureManager().bindTexture(this.resource_4);
         }

         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glDisable(2881);
         GlStateManager.translate((double)(var17 + 1.0F), (double)var10.smoothValue.getSecondaryValue() + (double)1.5F, (double)0.0F);
         GlStateManager.pushMatrix();
         Gui.drawModalRectWithCustomSizedTexture(0, 0, 0.0F, 0.0F, 18, 18, 18.0F, 18.0F);
         GlStateManager.popMatrix();
         GlStateManager.disableBlend();
         GlStateManager.disableAlpha();
         GlStateManager.popMatrix();
         Client.fontManager_3.drawStringWithShadow(var11, (double)(var17 + 20.0F), (double)(var10.smoothValue.getSecondaryValue() + 1.0F), -1);
         Client.fontManager_4.drawStringWithShadow(var22, (double)(var17 + 20.0F), (double)(var10.smoothValue.getSecondaryValue() + 12.0F), -1);
         double var25 = (double)((float)(System.currentTimeMillis() - var10.getTime()) / (float)var10.getTime_2());
         if (var25 > (double)1.0F) {
            var25 = (double)1.0F;
         }

         if (var25 < (double)0.0F) {
            var25 = (double)0.0F;
         }

         double var20 = (double)(var17 + Math.max(var14, var23) + 23.0F - (var17 - 1.0F)) * var25;
         RenderUtil.drawRectImmediate((double)(var17 - 1.0F), (double)var10.smoothValue.getSecondaryValue() + (double)21.5F, (double)(var17 + Math.max(var14, var23) + 23.0F), (double)(var10.smoothValue.getSecondaryValue() + 23.0F), ColorUtil.withAlpha(this.getIntForNotificationType(var10.getNotificationType()), 45));
         RenderUtil.drawHorizontalGradient((double)(var17 - 3.0F) + var20, (double)var10.smoothValue.getSecondaryValue() + (double)21.5F, (double)var17 + var20 + (double)2.0F, (double)(var10.smoothValue.getSecondaryValue() + 23.0F), ColorUtil.grayscale(0, 0), this.getIntForNotificationType(var10.getNotificationType()));
         RenderUtil.drawRectImmediate((double)(var17 + 2.0F) + var20, (double)var10.smoothValue.getSecondaryValue() + (double)21.5F, (double)(var17 + Math.max(var14, var23) + 23.0F), (double)(var10.smoothValue.getSecondaryValue() + 23.0F), this.getIntForNotificationType(var10.getNotificationType()));
         ScissorUtil.endScissor();
         GL11.glPopMatrix();
         if (var10.getCurrentTimeMillis() >= var10.getTime_2() + var10.getTime()) {
            var10.setTargetX(var4.getScaledWidth() + 1);
            if (var10.smoothValue.getPrimaryValue() >= (float)var4.getScaledWidth()) {
               var1.remove(var9);
            }
         }

         var5 += 24.0F;
         ++var6;
      }

   }

   public int getIntForNotificationType(NotificationType var1) {
      int var3 = -1;
      String var4 = var1.typeName;
      byte var5 = -1;
      switch (var4.hashCode()) {
         case 2251950:
            if (!var4.equals("INFO")) {
               break;
            }

            var5 = 0;
         case -1986360503:
            if (!var4.equals("NOTIFY")) {
               break;
            }

            var5 = 1;
         case 1842428796:
            if (!var4.equals("WARNING")) {
               break;
            }

            var5 = 2;
         case -1280740710:
            if (!var4.equals("SPOTIFY")) {
               break;
            }

            var5 = 3;
         case 2427668:
            if (var4.equals("OKAY")) {
               var5 = 4;
            }
      }

      switch (var5) {
         case 0:
            var3 = ColorUtil.toArgb(64, 131, 214);
         case 1:
            var3 = ColorUtil.toArgb(242, 206, 87);
         case 2:
            var3 = ColorUtil.toArgb(226, 74, 74);
         case 3:
            var3 = ColorUtil.toArgb(30, 215, 96);
         case 4:
            var3 = ColorUtil.toArgb(65, 252, 65);
         default:
            return var3;
      }
   }
}
