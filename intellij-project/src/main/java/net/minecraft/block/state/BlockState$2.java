package net.minecraft.block.state;

import java.util.Comparator;
import net.minecraft.block.properties.IProperty;

public class BlockState$2 implements Comparator {
   BlockState$2(BlockState var1) {
   }

   public int compare(IProperty var1, IProperty var2) {
      return var1.getName().compareTo(var2.getName());
   }

   public int compare(Object var1, Object var2) {
      return this.compare((IProperty)var1, (IProperty)var2);
   }
}
