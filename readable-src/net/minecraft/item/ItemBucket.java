package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.world.World;

public class ItemBucket extends Item {
   public Block isFull;
   public static final String b = "random.fizz";

   public ItemBucket(Block var1) {
      this.maxStackSize = 1;
      this.isFull = var1;
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   public ItemStack onItemRightClick(ItemStack var1, World var2, EntityPlayer var3) {
      boolean var5 = this.isFull == Blocks.air;
      MovingObjectPosition var6 = this.getMovingObjectPositionFromPlayer(var2, var3, var5);
      if (var6 == null) {
         return var1;
      } else {
         if (var6.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
            BlockPos var7 = var6.getBlockPos();
            if (!var2.canMineBlockBody(var3, var7)) {
               return var1;
            }

            if (var5) {
               if (!var3.canPlayerEdit(var7.offset(var6.sideHit), var6.sideHit, var1)) {
                  return var1;
               }

               IBlockState var8 = var2.getBlockState(var7);
               Material var9 = var8.getBlock().getMaterial();
               if (var9 == Material.water && (Integer)var8.getValue(BlockLiquid.LEVEL) == 0) {
                  var2.setBlockToAir(var7);
                  var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
                  return this.fillBucket(var1, var3, Items.water_bucket);
               }

               if (var9 == Material.lava && (Integer)var8.getValue(BlockLiquid.LEVEL) == 0) {
                  var2.setBlockToAir(var7);
                  var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
                  return this.fillBucket(var1, var3, Items.lava_bucket);
               }
            } else {
               if (this.isFull == Blocks.air) {
                  return new ItemStack(Items.bucket);
               }

               BlockPos var10 = var7.offset(var6.sideHit);
               if (!var3.canPlayerEdit(var10, var6.sideHit, var1)) {
                  return var1;
               }

               if (this.tryPlaceContainedLiquid(var2, var10) && !var3.capabilities.isCreativeMode) {
                  var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
                  return new ItemStack(Items.bucket);
               }
            }
         }

         return var1;
      }
   }

   public ItemStack fillBucket(ItemStack var1, EntityPlayer var2, Item var3) {
      if (var2.capabilities.isCreativeMode) {
         return var1;
      } else if (--var1.stackSize <= 0) {
         return new ItemStack(var3);
      } else {
         if (!var2.inventory.addItemStackToInventory(new ItemStack(var3))) {
            var2.dropPlayerItemWithRandomChoice(new ItemStack(var3, 1, 0), false);
         }

         return var1;
      }
   }

   public boolean tryPlaceContainedLiquid(World var1, BlockPos var2) {
      if (this.isFull == Blocks.air) {
         return false;
      } else {
         Material var4 = var1.getBlockState(var2).getBlock().getMaterial();
         boolean var5 = !var4.isSolid();
         if (!var1.isAirBlock(var2) && !var5) {
            return false;
         } else {
            if (var1.provider.p() && this.isFull == Blocks.flowing_water) {
               int var6 = var2.getX();
               int var7 = var2.getY();
               int var8 = var2.getZ();
               var1.playSoundEffect((double)((float)var6 + 0.5F), (double)((float)var7 + 0.5F), (double)((float)var8 + 0.5F), "random.fizz", 0.5F, 2.6F + (var1.rand.nextFloat() - var1.rand.nextFloat()) * 0.8F);

               for(int var9 = 0; var9 < 8; ++var9) {
                  var1.spawnParticle(EnumParticleTypes.SMOKE_LARGE, (double)var6 + Math.random(), (double)var7 + Math.random(), (double)var8 + Math.random(), (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
               }
            } else {
               if (!var1.isRemote && var5 && !var4.isLiquid()) {
                  var1.destroyBlock(var2, true);
               }

               var1.setBlockState(var2, this.isFull.getDefaultState(), 3);
            }

            return true;
         }
      }
   }
}
