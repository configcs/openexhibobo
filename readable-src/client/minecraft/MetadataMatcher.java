package client.minecraft;

import net.minecraft.src.Config;

public class MetadataMatcher {
   public final int blockId;
   public int[] valueArray;

   public MetadataMatcher(int var1) {
      this(var1, (int[])null);
   }

   public MetadataMatcher(int var1, int var2) {
      this(var1, new int[]{var2});
   }

   public MetadataMatcher(int var1, int[] var2) {
      this.blockId = var1;
      this.valueArray = var2;
   }

   public boolean matches(int var1, int var2) {
      return this.blockId == var1 && (this.valueArray == null || Config.contains(var2, this.valueArray));
   }

   public boolean matches_2(int var1) {
      return this.valueArray != null && Config.contains(var1, this.valueArray);
   }

   public boolean matches(int var1) {
      if (this.valueArray == null) {
         this.valueArray = new int[]{var1};
         return true;
      } else if (this.matches_2(var1)) {
         return false;
      } else {
         this.valueArray = Config.append(this.valueArray, var1);
         return true;
      }
   }

   public int getBlockId() {
      return this.blockId;
   }

   public int[] getValueArray() {
      return this.valueArray;
   }

   public String toString() {
      return this.valueArray == null ? "" + this.blockId : this.blockId + ":" + Config.join(this.valueArray);
   }
}
