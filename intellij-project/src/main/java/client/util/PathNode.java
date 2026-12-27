package client.util;

import net.minecraft.util.BlockPos;

public class PathNode {
   public boolean walkable;
   public boolean closed;
   public boolean open;
   public BlockPos blockPos;
   public PathNode pathNode;
   public BlockPos blockPos_2;
   public BlockPos blockPos_3;
   public int posHash = 0;
   public double totalCost;
   public double pathCost;
   public double heuristicCost;
   public static final double STRAIGHT_COST = (double)1.0F;
   public static final double DIAGONAL_COST = 1.4142135623730951;
   public static final double TRIPLE_DIAGONAL_COST = 1.7320508075688772;

   public void setClosed(boolean var1) {
      this.closed = var1;
   }

   public void setOpen(boolean var1) {
      this.open = var1;
   }

   public void setBlockPos_2(BlockPos var1) {
      this.blockPos_2 = var1;
   }

   public void setBlockPos_3(BlockPos var1) {
      this.blockPos_3 = var1;
   }

   public BlockPos getBlockPos_2() {
      return this.blockPos_2;
   }

   public BlockPos getBlockPos_3() {
      return this.blockPos_3;
   }

   public boolean isClosed() {
      return false;
   }

   public boolean isOpen() {
      return false;
   }

   public PathNode computePathNode(int var1) {
      this.posHash = var1;
      return this;
   }

   public PathNode(boolean var1, BlockPos var2) {
      this.walkable = var1;
      this.blockPos = var2;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public boolean isWalkable() {
      return this.walkable;
   }

   public static double distance(BlockPos var0, BlockPos var1) {
      int var2 = var0.getX() - var1.getX();
      int var3 = var0.getY() - var1.getY();
      int var4 = var0.getZ() - var1.getZ();
      return Math.sqrt((double)(var2 * var2 + var3 * var3 + var4 * var4));
   }
}
