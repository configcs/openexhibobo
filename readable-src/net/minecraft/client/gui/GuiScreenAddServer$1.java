package net.minecraft.client.gui;

import com.google.common.base.Predicate;
import java.net.IDN;

public class GuiScreenAddServer$1 implements Predicate {
   GuiScreenAddServer$1(GuiScreenAddServer var1) {
   }

   public boolean apply(String var1) {
      if (var1.length() == 0) {
         return true;
      } else {
         String[] var2 = var1.split(":");
         if (var2.length == 0) {
            return true;
         } else {
            try {
               String var3 = IDN.toASCII(var2[0]);
               return true;
            } catch (IllegalArgumentException var4) {
               return false;
            }
         }
      }
   }

   public boolean apply(Object var1) {
      return this.apply((String)var1);
   }
}
