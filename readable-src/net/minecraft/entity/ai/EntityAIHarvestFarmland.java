package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityAIHarvestFarmland extends EntityAIMoveToBlock {
   public final EntityVillager theVillager;
   public boolean hasFarmItem;
   public boolean B;
   public int D;
   public static final String b = "mobGriefing";
   public static final long c = 6352645570137423882L;

   public EntityAIHarvestFarmland(EntityVillager var1, double var2) {
      super(var1, var2, 16);
      this.theVillager = var1;
   }

   public boolean shouldExecute() {
      if (this.runDelay <= 0) {
         if (!this.theVillager.worldObj.getGameRules().getBoolean("mobGriefing")) {
            return false;
         }

         this.D = -1;
         this.hasFarmItem = this.theVillager.isFarmItemInInventory();
         this.B = this.theVillager.Al();
      }

      return super.shouldExecute();
   }

   public boolean continueExecuting() {
      return this.D >= 0 && super.continueExecuting();
   }

   public void startExecuting() {
      super.startExecuting();
   }

   public void resetTask() {
      super.resetTask();
   }

   public void updateTask() {
      super.updateTask();
      this.theVillager.getLookHelper().setLookPosition((double)this.destinationBlock.getX() + (double)0.5F, (double)(this.destinationBlock.getY() + 1), (double)this.destinationBlock.getZ() + (double)0.5F, 10.0F, (float)this.theVillager.getVerticalFaceSpeed());
      if (this.getIsAboveDestination()) {
         World var2 = this.theVillager.worldObj;
         BlockPos var3 = this.destinationBlock.up();
         IBlockState var4 = var2.getBlockState(var3);
         Block var5 = var4.getBlock();
         if (this.D == 0 && var5 instanceof BlockCrops && (Integer)var4.getValue(BlockCrops.AGE) == 7) {
            var2.destroyBlock(var3, true);
         } else if (this.D == 1 && var5 == Blocks.air) {
            InventoryBasic var6 = this.theVillager.getVillagerInventory();

            for(int var7 = 0; var7 < var6.getSizeInventory(); ++var7) {
               ItemStack var8 = var6.getStackInSlot(var7);
               boolean var9 = false;
               if (var8 != null) {
                  if (var8.getItem() == Items.wheat_seeds) {
                     var2.setBlockState(var3, Blocks.wheat.getDefaultState(), 3);
                     var9 = true;
                  } else if (var8.getItem() == Items.potato) {
                     var2.setBlockState(var3, Blocks.potatoes.getDefaultState(), 3);
                     var9 = true;
                  } else if (var8.getItem() == Items.carrot) {
                     var2.setBlockState(var3, Blocks.carrots.getDefaultState(), 3);
                     var9 = true;
                  }
               }

               if (var9) {
                  --var8.stackSize;
                  if (var8.stackSize <= 0) {
                     var6.setInventorySlotContents(var7, (ItemStack)null);
                  }
                  break;
               }
            }
         }

         this.D = -1;
         this.runDelay = (int)c;
      }

   }

   public boolean shouldMoveTo(World var1, BlockPos var2) {
      Block var3 = var1.getBlockState(var2).getBlock();
      if (var3 == Blocks.farmland) {
         var2 = var2.up();
         IBlockState var4 = var1.getBlockState(var2);
         var3 = var4.getBlock();
         if (var3 instanceof BlockCrops && (Integer)var4.getValue(BlockCrops.AGE) == 7 && this.B && (this.D == 0 || this.D < 0)) {
            this.D = 0;
            return true;
         }

         if (var3 == Blocks.air && this.hasFarmItem && (this.D == 1 || this.D < 0)) {
            this.D = 1;
            return true;
         }
      }

      return false;
   }
}
