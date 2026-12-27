package client.event;

import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class BlockDamageEvent extends Event {
   public BlockPos blockPos;
   public EnumFacing facing;
   public float damage;

   public void fire(BlockPos var1, EnumFacing var2, float var3) {
      this.setBlockPos(var1);
      this.setFacing(var2);
      this.setAmount(var3);
      super.fire();
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public void setBlockPos(BlockPos var1) {
      this.blockPos = var1;
   }

   public EnumFacing getFacing() {
      return this.facing;
   }

   public void setFacing(EnumFacing var1) {
      this.facing = var1;
   }

   public float getAmount() {
      return this.damage;
   }

   public void setAmount(float var1) {
      this.damage = var1;
   }
}
