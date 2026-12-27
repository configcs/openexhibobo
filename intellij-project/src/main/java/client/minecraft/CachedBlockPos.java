package client.minecraft;

import client.util.BlockPositionIterable;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;

public class CachedBlockPos extends BlockPos {
   public int posX;
   public int posY;
   public int posZ;
   public final int cacheDepth;
   public CachedBlockPos[] cachedBlockPosArray;
   public boolean isDirty;

   public CachedBlockPos(int var1, int var2, int var3) {
      this(var1, var2, var3, 0);
   }

   public CachedBlockPos(double var1, double var3, double var5) {
      this(MathHelper.floorDouble(var1), MathHelper.floorDouble(var3), MathHelper.floorDouble(var5));
   }

   public CachedBlockPos(int var1, int var2, int var3, int var4) {
      super(0, 0, 0);
      this.posX = var1;
      this.posY = var2;
      this.posZ = var3;
      this.cacheDepth = var4;
   }

   public int getX() {
      return this.posX;
   }

   public int getY() {
      return this.posY;
   }

   public int getZ() {
      return this.posZ;
   }

   public void setPosition(int var1, int var2, int var3) {
      this.posX = var1;
      this.posY = var2;
      this.posZ = var3;
      this.isDirty = true;
   }

   public void setPosition(double var1, double var3, double var5) {
      this.setPosition(MathHelper.floorDouble(var1), MathHelper.floorDouble(var3), MathHelper.floorDouble(var5));
   }

   public CachedBlockPos getCachedBlockPosForVec3i(Vec3i var1) {
      this.setPosition(var1.getX(), var1.getY(), var1.getZ());
      return this;
   }

   public CachedBlockPos computeCachedBlockPos(int var1, int var2, int var3) {
      this.setPosition(var1, var2, var3);
      return this;
   }

   public BlockPos getBlockPosForEnumFacing(EnumFacing var1) {
      return this.offset(var1);
   }

   public BlockPos offset(EnumFacing var1) {
      if (this.cacheDepth <= 0) {
         return super.offset(var1, 1);
      } else {
         if (this.cachedBlockPosArray == null) {
            this.cachedBlockPosArray = new CachedBlockPos[EnumFacing.VALUES.length];
         }

         if (this.isDirty) {
            this.updateCachedOffsets();
         }

         int var2 = var1.getIndex();
         CachedBlockPos var3 = this.cachedBlockPosArray[var2];
         if (var3 == null) {
            int var4 = this.posX + var1.G();
            int var5 = this.posY + var1.W();
            int var6 = this.posZ + var1.m();
            var3 = new CachedBlockPos(var4, var5, var6, this.cacheDepth - 1);
            this.cachedBlockPosArray[var2] = var3;
         }

         return var3;
      }
   }

   public BlockPos offset(EnumFacing var1, int var2) {
      return var2 == 1 ? this.offset(var1) : super.offset(var1, var2);
   }

   public void updateCachedOffsets() {
      for(int var2 = 0; var2 < 6; ++var2) {
         CachedBlockPos var3 = this.cachedBlockPosArray[var2];
         if (var3 != null) {
            EnumFacing var4 = EnumFacing.VALUES[var2];
            int var5 = this.posX + var4.G();
            int var6 = this.posY + var4.W();
            int var7 = this.posZ + var4.m();
            var3.setPosition(var5, var6, var7);
         }
      }

      this.isDirty = false;
   }

   public BlockPos getBlockPos() {
      return new BlockPos(this.posX, this.posY, this.posZ);
   }

   public static Iterable computeIterable(BlockPos var0, BlockPos var1) {
      BlockPos var2 = new BlockPos(Math.min(var0.getX(), var1.getX()), Math.min(var0.getY(), var1.getY()), Math.min(var0.getZ(), var1.getZ()));
      BlockPos var3 = new BlockPos(Math.max(var0.getX(), var1.getX()), Math.max(var0.getY(), var1.getY()), Math.max(var0.getZ(), var1.getZ()));
      return new BlockPositionIterable(var2, var3);
   }
}
