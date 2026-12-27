package net.minecraft.util;

public final class BlockPos$MutableBlockPos extends BlockPos {
   public int x;
   public int y;
   public int z;

   public BlockPos$MutableBlockPos() {
      this(0, 0, 0);
   }

   public BlockPos$MutableBlockPos(int var1, int var2, int var3) {
      super(0, 0, 0);
      this.x = var1;
      this.y = var2;
      this.z = var3;
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public BlockPos$MutableBlockPos set(int var1, int var2, int var3) {
      this.x = var1;
      this.y = var2;
      this.z = var3;
      return this;
   }

   public Vec3i crossProduct(Vec3i var1) {
      return super.cross(var1);
   }
}
