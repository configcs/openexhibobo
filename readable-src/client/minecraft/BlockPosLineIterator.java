package client.minecraft;

import java.io.PrintStream;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.minecraft.util.BlockPos;

public class BlockPosLineIterator implements Iterator {
   public final double yDelta;
   public final double zDelta;
   public final int startX;
   public final int endX;
   public double minY;
   public double maxY;
   public double minZ;
   public double maxZ;
   public int currentX;
   public double currentY;
   public double currentZ;
   public final CachedBlockPos cachedBlockPos = new CachedBlockPos(0, 0, 0);
   public boolean hasMore = false;

   public BlockPosLineIterator(BlockPos var1, BlockPos var2, double var3, double var5) {
      this.yDelta = var3;
      this.zDelta = var5;
      this.startX = var1.getX();
      this.endX = var2.getX();
      this.minY = (double)var1.getY();
      this.maxY = (double)var2.getY() - (double)0.5F;
      this.minZ = (double)var1.getZ();
      this.maxZ = (double)var2.getZ() - (double)0.5F;
      this.currentX = this.startX;
      this.currentY = this.minY;
      this.currentZ = this.minZ;
      this.hasMore = this.currentX < this.endX && this.currentY < this.maxY && this.currentZ < this.maxZ;
   }

   public boolean hasNext() {
      return this.hasMore;
   }

   public BlockPos getBlockPos() {
      if (!this.hasMore) {
         throw new NoSuchElementException();
      } else {
         this.cachedBlockPos.setPosition((double)this.currentX, this.currentY, this.currentZ);
         this.advance();
         this.hasMore = this.currentX < this.endX && this.currentY < this.maxY && this.currentZ < this.maxZ;
         return this.cachedBlockPos;
      }
   }

   public void advance() {
      ++this.currentZ;
      if (this.currentZ >= this.maxZ) {
         this.currentZ = this.minZ;
         ++this.currentY;
         if (this.currentY >= this.maxY) {
            this.currentY = this.minY;
            this.minY += this.yDelta;
            this.maxY += this.yDelta;
            this.currentY = this.minY;
            this.minZ += this.zDelta;
            this.maxZ += this.zDelta;
            this.currentZ = this.minZ;
            ++this.currentX;
            if (this.currentX >= this.endX) {
            }
         }
      }

   }

   public void remove() {
      throw new RuntimeException("Not implemented");
   }

   public static void main(String[] var0) throws Exception {
      BlockPos var2 = new BlockPos(-2, 10, 20);
      BlockPos var3 = new BlockPos(2, 12, 22);
      double var4 = (double)-0.5F;
      double var6 = (double)0.5F;
      BlockPosLineIterator var8 = new BlockPosLineIterator(var2, var3, var4, var6);
      PrintStream var10000 = System.out;
      String var10001 = String.valueOf(var2);
      String var14 = String.valueOf(var3);
      String var15 = var10001;
      var10000.println("Start: " + var15 + ", end: " + var14 + ", yDelta: " + var4 + ", zDelta: " + var6);

      while(var8.hasNext()) {
         BlockPos var9 = var8.getBlockPos();
         System.out.println("" + String.valueOf(var9));
      }

   }

   public Object next() {
      return this.getBlockPos();
   }
}
