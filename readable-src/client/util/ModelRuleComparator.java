package client.util;

import java.util.Comparator;

public class ModelRuleComparator implements Comparator {
   public int compare(Object var1, Object var2) {
      CustomItemModelLoader var3 = (CustomItemModelLoader)var1;
      CustomItemModelLoader var4 = (CustomItemModelLoader)var2;
      return var3.layer != var4.layer ? var3.layer - var4.layer : (var3.weight != var4.weight ? var4.weight - var3.weight : (!var3.basePath.equals(var4.basePath) ? var3.basePath.compareTo(var4.basePath) : var3.name.compareTo(var4.name)));
   }
}
