package net.minecraft.inventory;

import net.minecraft.block.BlockAnvil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ContainerRepair$2 extends Slot {
   final World val$worldIn;
   final BlockPos val$blockPosIn;
   final ContainerRepair this$0;

   ContainerRepair$2(ContainerRepair var1, IInventory var2, int var3, int var4, int var5, World var6, BlockPos var7) {
      super(var2, var3, var4, var5);
      this.this$0 = var1;
      this.val$worldIn = var6;
      this.val$blockPosIn = var7;
   }

   public boolean isItemValid(ItemStack var1) {
      return false;
   }

   public boolean canTakeStack(EntityPlayer var1) {
      return (var1.capabilities.isCreativeMode || var1.experienceLevel >= this.this$0.maximumCost) && this.this$0.maximumCost > 0 && this.getHasStack();
   }

   public void onPickupFromSlot(EntityPlayer var1, ItemStack var2) {
      if (!var1.capabilities.isCreativeMode) {
         var1.addExperienceLevel(-this.this$0.maximumCost);
      }

      this.this$0.inputSlots.setInventorySlotContents(0, (ItemStack)null);
      if (this.this$0.materialCost > 0) {
         ItemStack var4 = this.this$0.inputSlots.getStackInSlot(1);
         if (var4 != null && var4.stackSize > this.this$0.materialCost) {
            var4.stackSize -= this.this$0.materialCost;
            this.this$0.inputSlots.setInventorySlotContents(1, var4);
         } else {
            this.this$0.inputSlots.setInventorySlotContents(1, (ItemStack)null);
         }
      } else {
         this.this$0.inputSlots.setInventorySlotContents(1, (ItemStack)null);
      }

      this.this$0.maximumCost = 0;
      IBlockState var6 = this.val$worldIn.getBlockState(this.val$blockPosIn);
      if (!var1.capabilities.isCreativeMode && !this.val$worldIn.isRemote && var6.getBlock() == Blocks.anvil && var1.getRNG().nextFloat() < 0.12F) {
         int var5 = (Integer)var6.getValue(BlockAnvil.DAMAGE);
         ++var5;
         if (var5 > 2) {
            this.val$worldIn.setBlockToAir(this.val$blockPosIn);
            this.val$worldIn.playAuxSFX(1020, this.val$blockPosIn, 0);
         } else {
            this.val$worldIn.setBlockState(this.val$blockPosIn, var6.withProperty(BlockAnvil.DAMAGE, var5), 2);
            this.val$worldIn.playAuxSFX(1021, this.val$blockPosIn, 0);
         }
      } else if (!this.val$worldIn.isRemote) {
         this.val$worldIn.playAuxSFX(1021, this.val$blockPosIn, 0);
      }

   }
}
