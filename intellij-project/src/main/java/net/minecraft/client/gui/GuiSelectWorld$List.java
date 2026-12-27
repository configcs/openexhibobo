package net.minecraft.client.gui;

import java.util.Date;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.storage.SaveFormatComparator;
import org.apache.commons.lang3.StringUtils;

public class GuiSelectWorld$List extends GuiSlot {
   final GuiSelectWorld this$0;

   public GuiSelectWorld$List(final GuiSelectWorld var1, Minecraft var2) {
      super(var2, var1.width, var1.height, 32, var1.height - 64, 36);
      this.this$0 = var1;
   }

   public int getSize() {
      return this.this$0.R.size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      this.this$0.selectedIndex = var1;
      boolean var5 = this.this$0.selectedIndex >= 0 && this.this$0.selectedIndex < this.getSize();
      this.this$0.selectButton.enabled = var5;
      this.this$0.deleteButton.enabled = var5;
      this.this$0.renameButton.enabled = var5;
      this.this$0.recreateButton.enabled = var5;
      if (var2 && var5) {
         this.this$0.k(var1);
      }

   }

   public boolean isSelected(int var1) {
      return var1 == this.this$0.selectedIndex;
   }

   public int getContentHeight() {
      return this.this$0.R.size() * 36;
   }

   public void drawBackground() {
      this.this$0.drawDefaultBackground();
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      SaveFormatComparator var8 = (SaveFormatComparator)this.this$0.R.get(var1);
      String var9 = var8.z();
      if (StringUtils.isEmpty(var9)) {
         var9 = this.this$0.S + " " + (var1 + 1);
      }

      String var10 = var8.getFileName();
      var10 = var10 + " (" + this.this$0.Q.format(new Date(var8.getLastTimePlayed()));
      var10 = var10 + ")";
      String var11 = "";
      if (var8.w()) {
         var11 = this.this$0.d + " " + var11;
      } else {
         var11 = this.this$0.F[var8.getEnumGameType().getID()];
         if (var8.E()) {
            String var10000 = String.valueOf(EnumChatFormatting.DARK_RED);
            var11 = var10000 + I18n.format("gameMode.hardcore", new Object[0]) + String.valueOf(EnumChatFormatting.RESET);
         }

         if (var8.M()) {
            var11 = var11 + ", " + I18n.format("selectWorld.cheats", new Object[0]);
         }
      }

      this.this$0.Q(this.this$0.fontRendererObj, var9, var2 + 2, var3 + 1, 16777215);
      this.this$0.Q(this.this$0.fontRendererObj, var10, var2 + 2, var3 + 12, 8421504);
      this.this$0.Q(this.this$0.fontRendererObj, var11, var2 + 2, var3 + 12 + 10, 8421504);
   }
}
