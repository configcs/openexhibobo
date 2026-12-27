package client.minecraft;

public class IntList {
   public int[] valueArray = null;
   public int size = 0;
   public int maxSize = 0;

   public IntList(int var1) {
      this.valueArray = new int[var1];
   }

   public void add(int var1) {
      this.valueArray[this.size] = var1;
      ++this.size;
      if (this.maxSize < this.size) {
         this.maxSize = this.size;
      }

   }

   public void set(int var1, int var2) {
      this.valueArray[var1] = var2;
      if (this.maxSize < var1) {
         this.maxSize = var1;
      }

   }

   public void setSize(int var1) {
      this.size = var1;
   }

   public void add(int[] var1) {
      int var3 = var1.length;
      int var4 = 0;
      if (var4 < var3) {
         this.valueArray[this.size] = var1[var4];
         ++this.size;
         ++var4;
      }

      if (this.maxSize < this.size) {
         this.maxSize = this.size;
      }

   }

   public int get(int var1) {
      return this.valueArray[var1];
   }

   public int[] getValueArray() {
      return this.valueArray;
   }

   public void clear() {
      this.size = 0;
      this.maxSize = 0;
   }

   public int getMaxSize() {
      return this.maxSize;
   }

   public int getSize() {
      return this.size;
   }
}
