package net.minecraft.tileentity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.ITickable;

public class TileEntityEnderChest extends TileEntity implements ITickable {
   public float lidAngle;
   public float prevLidAngle;
   public int numPlayersUsing;
   public int ticksSinceSync;

   public void update() {
      if (++this.ticksSinceSync % 20 * 4 == 0) {
         this.worldObj.addBlockEvent(this.pos, Blocks.ender_chest, 1, this.numPlayersUsing);
      }

      this.prevLidAngle = this.lidAngle;
      int var2 = this.pos.getX();
      int var3 = this.pos.getY();
      int var4 = this.pos.getZ();
      float var5 = 0.1F;
      if (this.numPlayersUsing > 0 && this.lidAngle == 0.0F) {
         double var6 = (double)var2 + (double)0.5F;
         double var8 = (double)var4 + (double)0.5F;
         this.worldObj.playSoundEffect(var6, (double)var3 + (double)0.5F, var8, "random.chestopen", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
      }

      if (this.numPlayersUsing == 0 && this.lidAngle > 0.0F || this.numPlayersUsing > 0 && this.lidAngle < 1.0F) {
         float var12 = this.lidAngle;
         if (this.numPlayersUsing > 0) {
            this.lidAngle += var5;
         }

         this.lidAngle -= var5;
         if (this.lidAngle > 1.0F) {
            this.lidAngle = 1.0F;
         }

         float var7 = 0.5F;
         if (this.lidAngle < var7 && var12 >= var7) {
            double var13 = (double)var2 + (double)0.5F;
            double var10 = (double)var4 + (double)0.5F;
            this.worldObj.playSoundEffect(var13, (double)var3 + (double)0.5F, var10, "random.chestclosed", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
         }

         if (this.lidAngle < 0.0F) {
            this.lidAngle = 0.0F;
         }
      }

   }

   public boolean receiveClientEvent(int var1, int var2) {
      if (var1 == 1) {
         this.numPlayersUsing = var2;
         return true;
      } else {
         return super.receiveClientEvent(var1, var2);
      }
   }

   public void invalidate() {
      this.updateContainingBlockInfo();
      super.invalidate();
   }

   public void s() {
      ++this.numPlayersUsing;
      this.worldObj.addBlockEvent(this.pos, Blocks.ender_chest, 1, this.numPlayersUsing);
   }

   public void w() {
      --this.numPlayersUsing;
      this.worldObj.addBlockEvent(this.pos, Blocks.ender_chest, 1, this.numPlayersUsing);
   }

   public boolean canBeUsed(EntityPlayer var1) {
      return this.worldObj.getTileEntity(this.pos) != this ? false : var1.getDistanceSq((double)this.pos.getX() + (double)0.5F, (double)this.pos.getY() + (double)0.5F, (double)this.pos.getZ() + (double)0.5F) <= (double)64.0F;
   }
}
