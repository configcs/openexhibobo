package net.minecraft.client.resources.model;

import java.util.Comparator;

public class ModelBakery$1 implements Comparator {
   ModelBakery$1(ModelBakery var1) {
   }

   public int compare(ModelResourceLocation var1, ModelResourceLocation var2) {
      return var1.toString().compareTo(var2.toString());
   }

   public int compare(Object var1, Object var2) {
      return this.compare((ModelResourceLocation)var1, (ModelResourceLocation)var2);
   }
}
