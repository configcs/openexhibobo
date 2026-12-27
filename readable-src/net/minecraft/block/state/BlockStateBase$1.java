package net.minecraft.block.state;

import com.google.common.base.Function;
import java.util.Map;
import net.minecraft.block.properties.IProperty;

public class BlockStateBase$1 implements Function {
   public static final String a = "<NULL>";

   public String apply(Map.Entry var1) {
      if (var1 == null) {
         return "<NULL>";
      } else {
         IProperty var2 = (IProperty)var1.getKey();
         String var10000 = var2.getName();
         return var10000 + "=" + var2.getName((Comparable)var1.getValue());
      }
   }

   public Object apply(Object var1) {
      return this.apply((Map.Entry)var1);
   }
}
