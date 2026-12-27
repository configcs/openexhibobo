package net.minecraft.client.resources.model;

import com.google.common.collect.ComparisonChain;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandom$Item;

public class WeightedBakedModel$MyWeighedRandomItem extends WeightedRandom$Item implements Comparable {
   public final IBakedModel model;

   public WeightedBakedModel$MyWeighedRandomItem(IBakedModel var1, int var2) {
      super(var2);
      this.model = var1;
   }

   public int compareTo(WeightedBakedModel$MyWeighedRandomItem var1) {
      return ComparisonChain.start().compare(var1.itemWeight, this.itemWeight).compare(this.getCountQuads(), var1.getCountQuads()).result();
   }

   public int getCountQuads() {
      int var2 = this.model.getGeneralQuads().size();

      for(EnumFacing var6 : EnumFacing.values()) {
         var2 += this.model.getFaceQuads(var6).size();
      }

      return var2;
   }

   public String toString() {
      return "MyWeighedRandomItem{weight=" + this.itemWeight + ", model=" + String.valueOf(this.model) + "}";
   }

   public int compareTo(Object var1) {
      return this.compareTo((WeightedBakedModel$MyWeighedRandomItem)var1);
   }
}
