package net.minecraft.client.renderer.block.model;

import java.util.List;

public class ModelBlockDefinition$Variants {
   public final String name;
   public final List listVariants;

   public ModelBlockDefinition$Variants(String var1, List var2) {
      this.name = var1;
      this.listVariants = var2;
   }

   public List getVariants() {
      return this.listVariants;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof ModelBlockDefinition$Variants)) {
         return false;
      } else {
         ModelBlockDefinition$Variants var2 = (ModelBlockDefinition$Variants)var1;
         return !this.name.equals(var2.name) ? false : this.listVariants.equals(var2.listVariants);
      }
   }

   public int hashCode() {
      int var1 = this.name.hashCode();
      var1 = 31 * var1 + this.listVariants.hashCode();
      return var1;
   }
}
