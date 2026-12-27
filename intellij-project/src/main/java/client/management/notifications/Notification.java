package client.management.notifications;

import client.gui.click.ClickGuiSettings;
import client.management.NotificationType;
import client.util.SmoothValue;
import exhibition.Client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;

public class Notification implements client.management.INotification {
   public String title;
   public String description;
   public long startTime;
   public long duration;
   public NotificationType notificationType;
   public float currentX;
   public float targetX;
   public float targetY;
   public SmoothValue smoothValue;

   public Notification(String var1, String var2, long var3, NotificationType var5) {
      this.title = var1;
      this.description = var2;
      this.startTime = System.currentTimeMillis();
      this.duration = var3;
      this.notificationType = var5;
      ScaledResolution var7 = new ScaledResolution(Minecraft.getMinecraft());
      this.targetY = !(Boolean)ClickGuiSettings.centerNotifs.getValue() || Minecraft.getMinecraft() == null || Minecraft.getMinecraft().currentScreen != null && !(Minecraft.getMinecraft().currentScreen instanceof GuiChat) ? (float)var7.getScaledHeight() : (float)((double)var7.getScaledHeight() / (double)2.0F + (double)60.0F);
      this.currentX = (float)var7.getScaledWidth();
      float var8 = Client.fontManager_4.getStringWidth(var2);
      float var9 = Client.fontManager_3.getStringWidth(var1);
      this.targetX = !(Boolean)ClickGuiSettings.centerNotifs.getValue() || Minecraft.getMinecraft() == null || Minecraft.getMinecraft().currentScreen != null && !(Minecraft.getMinecraft().currentScreen instanceof GuiChat) ? (float)(var7.getScaledWidth() - 25) - Math.max(var9, var8) : (float)var7.getScaledWidth() / 2.0F - (25.0F - Math.max(var9, var8));
      this.smoothValue = new SmoothValue((double)this.currentX, (double)this.targetY);
   }

   public long getCurrentTimeMillis() {
      return System.currentTimeMillis();
   }

   public String getText() {
      return this.title;
   }

   public String getText_2() {
      return this.description;
   }

   public long getTime() {
      return this.startTime;
   }

   public long getTime_2() {
      return this.duration;
   }

   public NotificationType getNotificationType() {
      return this.notificationType;
   }

   public float getAmount() {
      return this.currentX;
   }

   public void setCurrentX(int var1) {
      this.currentX = (float)var1;
   }

   public float getAmount_2() {
      return this.targetX;
   }

   public void setText_2(String var1) {
      this.description = var1;
   }

   public void setText(String var1) {
      this.title = var1;
   }

   public void setTime(long var1) {
      this.startTime = var1;
   }

   public void setTime_2(long var1) {
      this.duration = var1;
   }

   public void setTargetX(int var1) {
      this.targetX = (float)var1;
   }

   public void setTargetY(int var1) {
      this.targetY = (float)var1;
   }

   public float getAmount_3() {
      return this.targetY;
   }
}
