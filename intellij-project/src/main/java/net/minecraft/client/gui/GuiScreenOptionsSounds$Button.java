package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class GuiScreenOptionsSounds$Button extends GuiButton {
   public final SoundCategory B;
   public final String O;
   public float Z;
   public boolean k;
   final GuiScreenOptionsSounds t;

   public GuiScreenOptionsSounds$Button(final GuiScreenOptionsSounds var1, int var2, int var3, int var4, SoundCategory var5, boolean var6) {
      super(var2, var3, var4, var6 ? 310 : 150, 20, "");
      this.t = var1;
      this.Z = 1.0F;
      this.B = var5;
      this.O = I18n.format("soundCategory." + var5.getCategoryName(), new Object[0]);
      String var10001 = this.O;
      this.displayString = var10001 + ": " + var1.getSoundVolume(var5);
      this.Z = var1.game_settings_4.getSoundLevel(var5);
   }

   public int getHoverState(boolean var1) {
      return 0;
   }

   public void mouseDragged(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         if (this.k) {
            this.Z = (float)(var2 - (this.xPosition + 4)) / (float)(this.width - 8);
            this.Z = MathHelper.clamp_float(this.Z, 0.0F, 1.0F);
            var1.gameSettings.setSoundLevel(this.B, this.Z);
            var1.gameSettings.saveOptions();
            String var10001 = this.O;
            this.displayString = var10001 + ": " + this.t.getSoundVolume(this.B);
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect(this.xPosition + (int)(this.Z * (float)(this.width - 8)), this.yPosition, 0, 66, 4, 20);
         this.drawTexturedModalRect(this.xPosition + (int)(this.Z * (float)(this.width - 8)) + 4, this.yPosition, 196, 66, 4, 20);
      }

   }

   public boolean mousePressed(Minecraft var1, int var2, int var3) {
      if (super.mousePressed(var1, var2, var3)) {
         this.Z = (float)(var2 - (this.xPosition + 4)) / (float)(this.width - 8);
         this.Z = MathHelper.clamp_float(this.Z, 0.0F, 1.0F);
         var1.gameSettings.setSoundLevel(this.B, this.Z);
         var1.gameSettings.saveOptions();
         String var10001 = this.O;
         this.displayString = var10001 + ": " + this.t.getSoundVolume(this.B);
         this.k = true;
         return true;
      } else {
         return false;
      }
   }

   public void playPressSound(SoundHandler var1) {
   }

   public void mouseReleased(int var1, int var2) {
      if (this.k) {
         if (this.B == SoundCategory.MASTER) {
            float var4 = 1.0F;
         } else {
            this.t.game_settings_4.getSoundLevel(this.B);
         }

         this.t.mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
      }

      this.k = false;
   }
}
