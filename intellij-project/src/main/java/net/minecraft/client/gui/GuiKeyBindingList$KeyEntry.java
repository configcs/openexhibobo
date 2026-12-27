package net.minecraft.client.gui;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;

public class GuiKeyBindingList$KeyEntry implements GuiListExtended$IGuiListEntry {
   public final KeyBinding keybinding;
   public final String keyDesc;
   public final GuiButton btnChangeKeyBinding;
   public final GuiButton btnReset;
   final GuiKeyBindingList X;
   public static final long b = -9204191241175040001L;

   public GuiKeyBindingList$KeyEntry(GuiKeyBindingList var1, KeyBinding var2) {
      this.X = var1;
      this.keybinding = var2;
      this.keyDesc = I18n.format(var2.getKeyDescription(), new Object[0]);
      this.btnChangeKeyBinding = new GuiButton(0, 0, 0, 75, 20, I18n.format(var2.getKeyDescription(), new Object[0]));
      this.btnReset = new GuiButton(0, 0, 0, 50, 20, I18n.format("controls.reset", new Object[0]));
   }

   public void drawEntry(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      boolean var10 = this.X.Y.buttonId == this.keybinding;
      this.X.mc.fontRendererObj.drawStringWithShadow(this.keyDesc, (float)(var2 + 90 - this.X.maxListLabelWidth), (float)(var3 + var5 / 2 - this.X.mc.fontRendererObj.FONT_HEIGHT / 2), (int)b);
      this.btnReset.xPosition = var2 + 190;
      this.btnReset.yPosition = var3;
      this.btnReset.enabled = this.keybinding.getKeyCode() != this.keybinding.u();
      this.btnReset.drawButton(this.X.mc, var6, var7);
      this.btnChangeKeyBinding.xPosition = var2 + 105;
      this.btnChangeKeyBinding.yPosition = var3;
      this.btnChangeKeyBinding.displayString = GameSettings.getKeyDisplayString(this.keybinding.getKeyCode());
      boolean var11 = false;
      if (this.keybinding.getKeyCode() != 0) {
         for(KeyBinding var15 : this.X.mc.gameSettings.keyBindings) {
            if (var15 != this.keybinding && var15.getKeyCode() == this.keybinding.getKeyCode()) {
               var11 = true;
               break;
            }
         }
      }

      if (var10) {
         GuiButton var10000 = this.btnChangeKeyBinding;
         String var10001 = String.valueOf(EnumChatFormatting.WHITE);
         String var10002 = String.valueOf(EnumChatFormatting.YELLOW);
         String var10003 = this.btnChangeKeyBinding.displayString;
         String var16 = String.valueOf(EnumChatFormatting.WHITE);
         String var17 = var10003;
         String var18 = var10002;
         var10000.displayString = var10001 + "> " + var18 + var17 + var16 + " <";
      } else if (var11) {
         GuiButton var19 = this.btnChangeKeyBinding;
         String var20 = String.valueOf(EnumChatFormatting.RED);
         var19.displayString = var20 + this.btnChangeKeyBinding.displayString;
      }

      this.btnChangeKeyBinding.drawButton(this.X.mc, var6, var7);
   }

   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (this.btnChangeKeyBinding.mousePressed(this.X.mc, var2, var3)) {
         this.X.Y.buttonId = this.keybinding;
         return true;
      } else if (this.btnReset.mousePressed(this.X.mc, var2, var3)) {
         this.X.mc.gameSettings.setOptionKeyBinding(this.keybinding, this.keybinding.u());
         KeyBinding.resetKeyBindingArrayAndHash();
         return true;
      } else {
         return false;
      }
   }

   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.btnChangeKeyBinding.mouseReleased(var2, var3);
      this.btnReset.mouseReleased(var2, var3);
   }

   public void setSelected(int var1, int var2, int var3) {
   }
}
