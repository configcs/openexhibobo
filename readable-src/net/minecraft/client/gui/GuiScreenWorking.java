package net.minecraft.client.gui;

import client.minecraft.LoadingScreenBackground;
import client.minecraft.optifine.CustomLoadingScreenManager;
import net.minecraft.util.IProgressUpdate;

public class GuiScreenWorking extends GuiScreen implements IProgressUpdate {
   public String R = "";
   public String H = "";
   public int progress;
   public boolean doneWorking;
   public LoadingScreenBackground W = CustomLoadingScreenManager.getLoadingScreenBackground();
   public static final String b = "Working...";

   public void displaySavingString(String var1) {
      this.resetProgressAndMessage(var1);
   }

   public void resetProgressAndMessage(String var1) {
      this.R = var1;
      this.displayLoadingString("Working...");
   }

   public void displayLoadingString(String var1) {
      this.H = var1;
      this.setLoadingProgress(0);
   }

   public void setLoadingProgress(int var1) {
      this.progress = var1;
   }

   public void setDoneWorking() {
      this.doneWorking = true;
   }

   public void drawScreen(int var1, int var2, float var3) {
      if (this.doneWorking) {
         if (!this.mc.isConnectedToRealms()) {
            this.mc.displayGuiScreen((GuiScreen)null);
         }
      } else {
         if (this.W != null && this.mc.theWorld == null) {
            this.W.renderBackground(this.width, this.height);
         } else {
            this.drawDefaultBackground();
         }

         if (this.progress > 0) {
            this.drawCenteredString(this.fontRendererObj, this.R, this.width / 2, 70, 16777215);
            this.drawCenteredString(this.fontRendererObj, this.H + " " + this.progress + "%", this.width / 2, 90, 16777215);
         }

         super.drawScreen(var1, var2, var3);
      }

   }
}
