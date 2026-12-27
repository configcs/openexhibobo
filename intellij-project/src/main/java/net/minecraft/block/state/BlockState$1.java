package net.minecraft.block.state;

import com.google.common.base.Function;
import net.minecraft.block.properties.IProperty;

public class BlockState$1 implements Function {
   public static final String a = "<NULL>";

   public String apply(IProperty var1) {
      return var1 == null ? "<NULL>" : var1.getName();
   }

   public Object apply(Object var1) {
      return this.apply((IProperty)var1);
   }
}
