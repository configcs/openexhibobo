package net.minecraft.village;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class VillageDoorInfo {
   public final BlockPos doorBlockPos;
   public final BlockPos w;
   public final EnumFacing insideDirection;
   public int lastActivityTimestamp;
   public boolean isDetachedFromVillageFlag;
   public int doorOpeningRestrictionCounter;

   public VillageDoorInfo(BlockPos var1, int var2, int var3, int var4) {
      this(var1, getFaceDirection(var2, var3), var4);
   }

   public static EnumFacing getFaceDirection(int var0, int var1) {
      return var0 < 0 ? EnumFacing.WEST : (var0 > 0 ? EnumFacing.EAST : (var1 < 0 ? EnumFacing.NORTH : EnumFacing.SOUTH));
   }

   public VillageDoorInfo(BlockPos var1, EnumFacing var2, int var3) {
      this.doorBlockPos = var1;
      this.insideDirection = var2;
      this.w = var1.offset(var2, 2);
      this.lastActivityTimestamp = var3;
   }

   public int getDistanceSquared(int var1, int var2, int var3) {
      return (int)this.doorBlockPos.X((double)var1, (double)var2, (double)var3);
   }

   public int getDistanceToDoorBlockSq(BlockPos var1) {
      return (int)var1.distanceSq(this.getDoorBlockPos());
   }

   public int u(BlockPos var1) {
      return (int)this.w.distanceSq(var1);
   }

   public boolean Y(BlockPos var1) {
      int var2 = var1.getX() - this.doorBlockPos.getX();
      int var3 = var1.getZ() - this.doorBlockPos.getY();
      return var2 * this.insideDirection.G() + var3 * this.insideDirection.m() >= 0;
   }

   public void resetDoorOpeningRestrictionCounter() {
      this.doorOpeningRestrictionCounter = 0;
   }

   public void incrementDoorOpeningRestrictionCounter() {
      ++this.doorOpeningRestrictionCounter;
   }

   public int getDoorOpeningRestrictionCounter() {
      return this.doorOpeningRestrictionCounter;
   }

   public BlockPos getDoorBlockPos() {
      return this.doorBlockPos;
   }

   public BlockPos k() {
      return this.w;
   }

   public int A() {
      return this.insideDirection.G() * 2;
   }

   public int T() {
      return this.insideDirection.m() * 2;
   }

   public int getInsidePosY() {
      return this.lastActivityTimestamp;
   }

   public void y(int var1) {
      this.lastActivityTimestamp = var1;
   }

   public boolean getIsDetachedFromVillageFlag() {
      return this.isDetachedFromVillageFlag;
   }

   public void setIsDetachedFromVillageFlag(boolean var1) {
      this.isDetachedFromVillageFlag = var1;
   }
}
