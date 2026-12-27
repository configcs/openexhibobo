package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

public class GuiResourcePackAvailable extends GuiResourcePackList {
   public static final String a = "resourcePack.available.title";

   public GuiResourcePackAvailable(Minecraft var1, int var2, int var3, List var4) {
      super(var1, var2, var3, var4);
   }

   public String getListHeader() {
      return I18n.format("resourcePack.available.title", new Object[0]);
   }
}
