package client.util;

import client.minecraft.BlockPosLineIterator;
import client.minecraft.CachedBlockPos;
import java.util.Iterator;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

public class BlockRegionIterator implements Iterator {
   public final BlockPosLineIterator blockPosLineIterator;
   public final CachedBlockPos cachedBlockPos = new CachedBlockPos(0, 0, 0);
   public int dominantAxis = 0;
   public final int stepX;
   public final int stepY;
   public final int stepZ;
   public static final int AXIS_X = 0;
   public static final int AXIS_Y = 1;
   public static final int AXIS_Z = 2;
   public static final String UNSUPPORTED_MESSAGE = "Not supported";
   public static final Integer[] intValArray = new Integer[]{2, null};

   public BlockRegionIterator(BlockPos var1, BlockPos var2, int var3, int var4) {
      boolean var6 = var1.getX() > var2.getX();
      boolean var7 = var1.getY() > var2.getY();
      boolean var8 = var1.getZ() > var2.getZ();
      var1 = this.computeBlockPos(var1, var6, var7, var8);
      var2 = this.computeBlockPos(var2, var6, var7, var8);
      this.stepX = var6 ? -1 : 1;
      this.stepY = var7 ? -1 : 1;
      this.stepZ = var8 ? -1 : 1;
      Vec3 var9 = new Vec3((double)(var2.getX() - var1.getX()), (double)(var2.getY() - var1.getY()), (double)(var2.getZ() - var1.getZ()));
      Vec3 var10 = var9.normalize();
      Vec3 var11 = new Vec3((double)1.0F, (double)0.0F, (double)0.0F);
      double var12 = var10.dotProduct(var11);
      double var14 = Math.abs(var12);
      Vec3 var16 = new Vec3((double)0.0F, (double)1.0F, (double)0.0F);
      double var17 = var10.dotProduct(var16);
      double var19 = Math.abs(var17);
      Vec3 var21 = new Vec3((double)0.0F, (double)0.0F, (double)1.0F);
      double var22 = var10.dotProduct(var21);
      double var24 = Math.abs(var22);
      if (var24 >= var19 && var24 >= var14) {
         this.dominantAxis = 2;
         BlockPos var36 = new BlockPos(var1.getZ(), var1.getY() - var3, var1.getX() - var4);
         BlockPos var38 = new BlockPos(var2.getZ(), var1.getY() + var3 + 1, var1.getX() + var4 + 1);
         int var40 = var2.getZ() - var1.getZ();
         double var42 = (double)(var2.getY() - var1.getY()) / (double)var40;
         double var44 = (double)(var2.getX() - var1.getX()) / (double)var40;
         this.blockPosLineIterator = new BlockPosLineIterator(var36, var38, var42, var44);
      } else if (var19 >= var14 && var19 >= var24) {
         this.dominantAxis = 1;
         BlockPos var35 = new BlockPos(var1.getY(), var1.getX() - var3, var1.getZ() - var4);
         BlockPos var37 = new BlockPos(var2.getY(), var1.getX() + var3 + 1, var1.getZ() + var4 + 1);
         int var39 = var2.getY() - var1.getY();
         double var41 = (double)(var2.getX() - var1.getX()) / (double)var39;
         double var43 = (double)(var2.getZ() - var1.getZ()) / (double)var39;
         this.blockPosLineIterator = new BlockPosLineIterator(var35, var37, var41, var43);
      } else {
         this.dominantAxis = 0;
         BlockPos var26 = new BlockPos(var1.getX(), var1.getY() - var3, var1.getZ() - var4);
         BlockPos var27 = new BlockPos(var2.getX(), var1.getY() + var3 + 1, var1.getZ() + var4 + 1);
         int var28 = var2.getX() - var1.getX();
         double var29 = (double)(var2.getY() - var1.getY()) / (double)var28;
         double var31 = (double)(var2.getZ() - var1.getZ()) / (double)var28;
         this.blockPosLineIterator = new BlockPosLineIterator(var26, var27, var29, var31);
      }

   }

   public BlockPos computeBlockPos(BlockPos var1, boolean var2, boolean var3, boolean var4) {
      if (var2) {
         var1 = new BlockPos(-var1.getX(), var1.getY(), var1.getZ());
      }

      if (var3) {
         var1 = new BlockPos(var1.getX(), -var1.getY(), var1.getZ());
      }

      if (var4) {
         var1 = new BlockPos(var1.getX(), var1.getY(), -var1.getZ());
      }

      return var1;
   }

   public boolean hasNext() {
      return this.blockPosLineIterator.hasNext();
   }

   public BlockPos getBlockPos() {
      BlockPos var1 = this.blockPosLineIterator.getBlockPos();
      switch (this.dominantAxis) {
         case 0:
            this.cachedBlockPos.setPosition(var1.getX() * this.stepX, var1.getY() * this.stepY, var1.getZ() * this.stepZ);
            return this.cachedBlockPos;
         case 1:
            this.cachedBlockPos.setPosition(var1.getY() * this.stepX, var1.getX() * this.stepY, var1.getZ() * this.stepZ);
            return this.cachedBlockPos;
         case 2:
            this.cachedBlockPos.setPosition(var1.getZ() * this.stepX, var1.getY() * this.stepY, var1.getX() * this.stepZ);
            return this.cachedBlockPos;
         default:
            this.cachedBlockPos.setPosition(var1.getX() * this.stepX, var1.getY() * this.stepY, var1.getZ() * this.stepZ);
            return this.cachedBlockPos;
      }
   }

   public void remove() {
      throw new RuntimeException("Not supported");
   }

   public static void main(String[] var0) {
      BlockPos var2 = new BlockPos(10, 20, 30);
      BlockPos var3 = new BlockPos(30, 40, 20);
      BlockRegionIterator var4 = new BlockRegionIterator(var2, var3, 1, 1);

      while(var4.hasNext()) {
         BlockPos var5 = var4.getBlockPos();
         System.out.println("" + String.valueOf(var5));
      }

   }

   public Object next() {
      return this.getBlockPos();
   }
}
