package client.util;

public class ByteGrid3D {
   public int sizeX = 18;
   public int sizeY = 128;
   public int sizeZ = 18;
   public int originX = 0;
   public int originY = 0;
   public int originZ = 0;
   public byte[][][] byteValMatrix = null;
   public byte[] byteValArray = null;
   public int currentIndex = 0;

   public ByteGrid3D(int var1, int var2, int var3) {
      this.sizeX = var1;
      this.sizeY = var2;
      this.sizeZ = var3;
      this.byteValMatrix = new byte[var1][var2][var3];
      this.reset();
   }

   public void reset() {
      int var2 = 0;
      if (var2 < this.sizeX) {
         byte[][] var3 = this.byteValMatrix[var2];
         int var4 = 0;
         if (var4 < this.sizeY) {
            byte[] var5 = var3[var4];
            int var6 = 0;
            if (var6 < this.sizeZ) {
               var5[var6] = -1;
               ++var6;
            }

            ++var4;
         }

         ++var2;
      }

   }

   public void setOrigin(int var1, int var2, int var3) {
      this.originX = var1;
      this.originY = var2;
      this.originZ = var3;
      this.reset();
   }

   public byte computeByte(int var1, int var2, int var3) {
      try {
         this.byteValArray = this.byteValMatrix[var1 - this.originX][var2 - this.originY];
         this.currentIndex = var3 - this.originZ;
         return this.byteValArray[this.currentIndex];
      } catch (ArrayIndexOutOfBoundsException var5) {
         var5.printStackTrace();
         return -1;
      }
   }

   public void setCurrentValue(byte var1) {
      try {
         this.byteValArray[this.currentIndex] = var1;
      } catch (Exception var3) {
         var3.printStackTrace();
      }

   }
}
