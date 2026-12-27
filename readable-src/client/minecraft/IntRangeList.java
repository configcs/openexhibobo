package client.minecraft;

import net.minecraft.src.Config;

public class IntRangeList {
   public RangeInt[] rangeIntArray = new RangeInt[0];
   public static final String SEPARATOR = ", ";

   public IntRangeList() {
   }

   public IntRangeList(RangeInt var1) {
      this.processRangeInt(var1);
   }

   public void processRangeInt(RangeInt var1) {
      this.rangeIntArray = (RangeInt[])Config.append(this.rangeIntArray, var1);
   }

   public boolean matches(int var1) {
      for(int var3 = 0; var3 < this.rangeIntArray.length; ++var3) {
         RangeInt var4 = this.rangeIntArray[var3];
         if (var4.matches(var1)) {
            return true;
         }
      }

      return false;
   }

   public int size() {
      return this.rangeIntArray.length;
   }

   public RangeInt computeRangeInt(int var1) {
      return this.rangeIntArray[var1];
   }

   public String toString() {
      StringBuffer var2 = new StringBuffer();
      var2.append("[");

      for(int var3 = 0; var3 < this.rangeIntArray.length; ++var3) {
         RangeInt var4 = this.rangeIntArray[var3];
         if (var3 > 0) {
            var2.append(", ");
         }

         var2.append(var4.toString());
      }

      var2.append("]");
      return var2.toString();
   }
}
