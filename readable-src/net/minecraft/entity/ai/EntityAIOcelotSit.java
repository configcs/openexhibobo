package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBed$EnumPartType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityAIOcelotSit extends EntityAIMoveToBlock {
   public final EntityOcelot ocelot;

   public EntityAIOcelotSit(EntityOcelot var1, double var2) {
      super(var1, var2, 8);
      this.ocelot = var1;
   }

   public boolean shouldExecute() {
      return this.ocelot.WAlt() && !this.ocelot._w() && super.shouldExecute();
   }

   public boolean continueExecuting() {
      return super.continueExecuting();
   }

   public void startExecuting() {
      super.startExecuting();
      this.ocelot.getAISit().setSitting(false);
   }

   public void resetTask() {
      super.resetTask();
      this.ocelot.setSitting(false);
   }

   public void updateTask() {
      super.updateTask();
      this.ocelot.getAISit().setSitting(false);
      if (!this.getIsAboveDestination()) {
         this.ocelot.setSitting(false);
      } else if (!this.ocelot._w()) {
         this.ocelot.setSitting(true);
      }

   }

   public boolean shouldMoveTo(World var1, BlockPos var2) {
      if (!var1.isAirBlock(var2.up())) {
         return false;
      } else {
         IBlockState var4 = var1.getBlockState(var2);
         Block var5 = var4.getBlock();
         if (var5 == Blocks.chest) {
            TileEntity var6 = var1.getTileEntity(var2);
            if (var6 instanceof TileEntityChest && ((TileEntityChest)var6).numPlayersUsing < 1) {
               return true;
            }
         } else {
            if (var5 == Blocks.lit_furnace) {
               return true;
            }

            if (var5 == Blocks.bed && var4.getValue(BlockBed.PART) != BlockBed$EnumPartType.HEAD) {
               return true;
            }
         }

         return false;
      }
   }
}
