package client.gui.component;

import exhibition.gui.generators.gui.AlteningGeneratorGUI;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;

public class PartiallyMaskedTextField extends GuiTextField {
   public static final String MASK_REGEX = "[a-zA-Z0-9]";

   public PartiallyMaskedTextField(AlteningGeneratorGUI var1, int var2, FontRenderer var3, int var4, int var5, int var6, int var7) {
      super(var2, var3, var4, var5, var6, var7);
   }

   public void drawTextBox() {
      String var1 = this.text;
      boolean var2 = var1.length() >= 14;
      if (var2) {
         String var10001 = var1.substring(0, 3);
         this.text = var10001 + var1.substring(3, 14).replaceAll("[a-zA-Z0-9]", "*") + (var1.length() > 14 ? var1.substring(14) : "");
      }

      super.drawTextBox();
      this.text = var1;
   }
}
