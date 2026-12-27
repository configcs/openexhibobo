package net.minecraft.util;

import net.minecraft.entity.Entity;

public class MovingObjectPosition {
   public BlockPos blockPos;
   public MovingObjectPosition$MovingObjectType typeOfHit;
   public EnumFacing sideHit;
   public Vec3 hitVec;
   public Entity entityHit;

   public MovingObjectPosition(Vec3 var1, EnumFacing var2, BlockPos var3) {
      this(MovingObjectPosition$MovingObjectType.BLOCK, var1, var2, var3);
   }

   public MovingObjectPosition(Vec3 var1, EnumFacing var2) {
      this(MovingObjectPosition$MovingObjectType.BLOCK, var1, var2, BlockPos.ORIGIN);
   }

   public MovingObjectPosition(Entity var1) {
      this(var1, new Vec3(var1.posX, var1.posY, var1.posZ));
   }

   public MovingObjectPosition(MovingObjectPosition$MovingObjectType var1, Vec3 var2, EnumFacing var3, BlockPos var4) {
      this.typeOfHit = var1;
      this.blockPos = var4;
      this.sideHit = var3;
      this.hitVec = new Vec3(var2.xCoord, var2.yCoord, var2.zCoord);
   }

   public MovingObjectPosition(Entity var1, Vec3 var2) {
      this.typeOfHit = MovingObjectPosition$MovingObjectType.ENTITY;
      this.entityHit = var1;
      this.hitVec = var2;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public String toString() {
      String var10000 = String.valueOf(this.typeOfHit);
      String var10001 = String.valueOf(this.blockPos);
      String var10002 = String.valueOf(this.sideHit);
      String var10003 = String.valueOf(this.hitVec);
      String var1 = String.valueOf(this.entityHit);
      String var2 = var10003;
      String var3 = var10002;
      String var4 = var10001;
      String var5 = var10000;
      return "HitResult{type=" + var5 + ", blockpos=" + var4 + ", f=" + var3 + ", pos=" + var2 + ", entity=" + var1 + "}";
   }
}
