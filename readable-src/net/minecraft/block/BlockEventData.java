package net.minecraft.block;

import net.minecraft.util.BlockPos;

public class BlockEventData {
   public BlockPos position;
   public Block blockType;
   public int x;
   public int I;

   public BlockEventData(BlockPos var1, Block var2, int var3, int var4) {
      this.position = var1;
      this.x = var3;
      this.I = var4;
      this.blockType = var2;
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public int Q() {
      return this.x;
   }

   public int v() {
      return this.I;
   }

   public Block getBlock() {
      return this.blockType;
   }

   public boolean equals(Object var1) {
      if (!(var1 instanceof BlockEventData var2)) {
         return false;
      } else {
         return this.position.equals(var2.position) && this.x == var2.x && this.I == var2.I && this.blockType == var2.blockType;
      }
   }

   public String toString() {
      String var10000 = String.valueOf(this.position);
      int var10001 = this.x;
      int var10002 = this.I;
      String var1 = String.valueOf(this.blockType);
      int var2 = var10002;
      int var3 = var10001;
      String var4 = var10000;
      return "TE(" + var4 + ")," + var3 + "," + var2 + "," + var1;
   }
}
