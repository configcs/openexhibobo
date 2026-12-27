package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiOptionsRowList$Row implements GuiListExtended$IGuiListEntry {
   public final Minecraft i = Minecraft.getMinecraft();
   public final GuiButton S;
   public final GuiButton b;

   public GuiOptionsRowList$Row(GuiButton var1, GuiButton var2) {
      this.S = var1;
      this.b = var2;
   }

   public void drawEntry(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      if (this.S != null) {
         this.S.yPosition = var3;
         this.S.drawButton(this.i, var6, var7);
      }

      if (this.b != null) {
         this.b.yPosition = var3;
         this.b.drawButton(this.i, var6, var7);
      }

   }

   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (this.S.mousePressed(this.i, var2, var3)) {
         if (this.S instanceof GuiOptionButton) {
            this.i.gameSettings.setOptionValue(((GuiOptionButton)this.S).returnEnumOptions(), 1);
            this.S.displayString = this.i.gameSettings.getKeyBinding(GameSettings$Options.getEnumOptions(this.S.id));
         }

         return true;
      } else if (this.b != null && this.b.mousePressed(this.i, var2, var3)) {
         if (this.b instanceof GuiOptionButton) {
            this.i.gameSettings.setOptionValue(((GuiOptionButton)this.b).returnEnumOptions(), 1);
            this.b.displayString = this.i.gameSettings.getKeyBinding(GameSettings$Options.getEnumOptions(this.b.id));
         }

         return true;
      } else {
         return false;
      }
   }

   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (this.S != null) {
         this.S.mouseReleased(var2, var3);
      }

      if (this.b != null) {
         this.b.mouseReleased(var2, var3);
      }

   }

   public void setSelected(int var1, int var2, int var3) {
   }
}
