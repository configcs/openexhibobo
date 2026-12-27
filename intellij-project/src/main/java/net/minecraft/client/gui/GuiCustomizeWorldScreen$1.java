package net.minecraft.client.gui;

import com.google.common.base.Predicate;
import com.google.common.primitives.Floats;

public class GuiCustomizeWorldScreen$1 implements Predicate {
   GuiCustomizeWorldScreen$1(GuiCustomizeWorldScreen var1) {
   }

   public boolean apply(String var1) {
      Float var2 = Floats.tryParse(var1);
      return var1.length() == 0 || var2 != null && Floats.isFinite(var2) && var2 >= 0.0F;
   }

   public boolean apply(Object var1) {
      return this.apply((String)var1);
   }
}
