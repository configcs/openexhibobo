package client.minecraft;

import java.awt.Rectangle;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public interface TooltipProvider {
   Rectangle computeRectangle(GuiScreen var1, int var2, int var3);

   String[] computeTextArray(GuiButton var1, int var2);

   boolean isBorderEnabled();
}
