package net.minecraft.client.resources;

import java.util.List;
import net.minecraft.client.gui.GuiYesNoCallback;

public class ResourcePackListEntry$1 implements GuiYesNoCallback {
   final ResourcePackListEntry t;

   ResourcePackListEntry$1(ResourcePackListEntry var1) {
      this.t = var1;
   }

   public void confirmClicked(boolean var1, int var2) {
      List var3 = this.t.resourcePacksGUI.getListContaining(this.t);
      this.t.mc.displayGuiScreen(this.t.resourcePacksGUI);
      if (var1) {
         var3.remove(this.t);
         this.t.resourcePacksGUI.getSelectedResourcePacks().add(0, this.t);
      }

   }
}
