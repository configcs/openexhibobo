package net.minecraft.tileentity;

import net.minecraft.block.BlockDaylightDetector;
import net.minecraft.util.ITickable;

public class TileEntityDaylightDetector extends TileEntity implements ITickable {
   public static final long a = 20L;

   public void update() {
      if (this.worldObj != null && !this.worldObj.isRemote && this.worldObj.j() % a == 0L) {
         this.blockType = this.getBlockType();
         if (this.blockType instanceof BlockDaylightDetector) {
            ((BlockDaylightDetector)this.blockType).updatePower(this.worldObj, this.pos);
         }
      }

   }
}
