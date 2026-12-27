package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemReed extends Item {
   public Block block;

   public ItemReed(Block var1) {
      this.block = var1;
   }

   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      IBlockState var10 = var3.getBlockState(var4);
      Block var11 = var10.getBlock();
      if (var11 == Blocks.snow_layer && (Integer)var10.getValue(BlockSnow.LAYERS) < 1) {
         var5 = EnumFacing.UP;
      } else if (!var11.isReplaceable(var3, var4)) {
         var4 = var4.offset(var5);
      }

      if (!var2.canPlayerEdit(var4, var5, var1)) {
         return false;
      } else if (var1.stackSize == 0) {
         return false;
      } else {
         if (var3.canBlockBePlaced(this.block, var4, false, var5, (Entity)null, var1)) {
            IBlockState var12 = this.block.onBlockPlaced(var3, var4, var5, var6, var7, var8, 0, var2);
            if (var3.setBlockState(var4, var12, 3)) {
               var12 = var3.getBlockState(var4);
               if (var12.getBlock() == this.block) {
                  ItemBlock.setTileEntityNBT(var3, var2, var4, var1);
                  var12.getBlock().onBlockPlacedBy(var3, var4, var12, var2, var1);
               }

               var3.playSoundEffect((double)((float)var4.getX() + 0.5F), (double)((float)var4.getY() + 0.5F), (double)((float)var4.getZ() + 0.5F), this.block.stepSound.getPlaceSound(), (this.block.stepSound.v() + 1.0F) / 2.0F, this.block.stepSound.M() * 0.8F);
               --var1.stackSize;
               return true;
            }
         }

         return false;
      }
   }
}
