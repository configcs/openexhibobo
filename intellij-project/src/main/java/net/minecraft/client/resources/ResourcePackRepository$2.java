package net.minecraft.client.resources;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenWorking;

public class ResourcePackRepository$2 implements Runnable {
   final Minecraft u;
   final GuiScreenWorking p;

   ResourcePackRepository$2(ResourcePackRepository var1, Minecraft var2, GuiScreenWorking var3) {
      this.u = var2;
      this.p = var3;
   }

   public void run() {
      this.u.displayGuiScreen(this.p);
   }
}
