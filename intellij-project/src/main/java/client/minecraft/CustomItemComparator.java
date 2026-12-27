package client.minecraft;

import client.util.CustomItemModelLoader;
import java.util.Comparator;
import net.minecraft.src.Config;

public class CustomItemComparator implements Comparator {
   public int compare(Object var1, Object var2) {
      CustomItemModelLoader var3 = (CustomItemModelLoader)var1;
      CustomItemModelLoader var4 = (CustomItemModelLoader)var2;
      return var3.weight != var4.weight ? var4.weight - var3.weight : (!Config.equals(var3.basePath, var4.basePath) ? var3.basePath.compareTo(var4.basePath) : var3.name.compareTo(var4.name));
   }
}
