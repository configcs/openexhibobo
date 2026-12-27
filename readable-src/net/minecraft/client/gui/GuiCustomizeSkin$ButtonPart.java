package net.minecraft.client.gui;

import net.minecraft.entity.player.EnumPlayerModelParts;

public class GuiCustomizeSkin$ButtonPart extends GuiButton {
   public final EnumPlayerModelParts playerModelParts;

   public GuiCustomizeSkin$ButtonPart(GuiCustomizeSkin var1, int var2, int var3, int var4, int var5, int var6, EnumPlayerModelParts var7) {
      super(var2, var3, var4, var5, var6, var1.p(var7));
      this.playerModelParts = var7;
   }
}
