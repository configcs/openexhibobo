package net.minecraft.client.gui;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import org.apache.commons.lang3.ArrayUtils;

public class GuiKeyBindingList extends GuiListExtended {
   public final GuiControls Y;
   public final Minecraft mc;
   public final GuiListExtended$IGuiListEntry[] listEntries;
   public int maxListLabelWidth = 0;

   public GuiKeyBindingList(GuiControls var1, Minecraft var2) {
      super(var2, var1.width, var1.height, 63, var1.height - 32, 20);
      this.Y = var1;
      this.mc = var2;
      KeyBinding[] var4 = (KeyBinding[])ArrayUtils.clone(var2.gameSettings.keyBindings);
      this.listEntries = new GuiListExtended$IGuiListEntry[var4.length + KeyBinding.getKeybinds().size()];
      Arrays.sort(var4);
      int var5 = 0;
      String var6 = null;

      for(KeyBinding var10 : var4) {
         String var11 = var10.getKeyCategory();
         if (!var11.equals(var6)) {
            var6 = var11;
            this.listEntries[var5++] = new GuiKeyBindingList$CategoryEntry(this, var11);
         }

         int var12 = var2.fontRendererObj.getStringWidthCached(I18n.format(var10.getKeyDescription(), new Object[0]));
         if (var12 > this.maxListLabelWidth) {
            this.maxListLabelWidth = var12;
         }

         this.listEntries[var5++] = new GuiKeyBindingList$KeyEntry(this, var10);
      }

   }

   public int getSize() {
      return this.listEntries.length;
   }

   public GuiListExtended$IGuiListEntry getListEntry(int var1) {
      return this.listEntries[var1];
   }

   public int getScrollBarX() {
      return super.getScrollBarX() + 15;
   }

   public int getListWidth() {
      return super.getListWidth() + 32;
   }
}
