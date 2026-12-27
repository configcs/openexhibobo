package client.event;

import net.minecraft.block.Block;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class BlockCollisionEvent extends Event {
   public Block block;
   public BlockPos blockPos;
   public AxisAlignedBB boundingBox;

   public void fire(Block var1, BlockPos var2, AxisAlignedBB var3) {
      this.block = var1;
      this.blockPos = var2;
      this.boundingBox = var3;
      super.fire();
   }

   public AxisAlignedBB getBoundingBox() {
      return this.boundingBox;
   }

   public void setBoundingBox(AxisAlignedBB var1) {
      this.boundingBox = var1;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public Block getBlock() {
      return this.block;
   }
}
