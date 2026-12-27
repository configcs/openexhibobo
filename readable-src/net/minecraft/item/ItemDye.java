package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class ItemDye extends Item {
   public static final int[] dyeColors = new int[]{(int)8149878715369528091L, (int)3623059631518200108L, (int)-5117155144622190310L, (int)2785561521555583002L, (int)657974442695405970L, (int)538533588337635262L, (int)7272123172573968023L, (int)-8787810869256148053L, (int)-7219285381084921021L, (int)6440712723504857496L, (int)1919278884377972020L, (int)3842184464916467498L, (int)-6812667800534480429L, (int)-5260662564751977267L, (int)7896431290791725124L, (int)7375186281563746544L};

   public ItemDye() {
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      this.setCreativeTab(CreativeTabs.tabMaterials);
   }

   public String getUnlocalizedName(ItemStack var1) {
      int var2 = var1.getMetadata();
      String var10000 = super.getUnlocalizedName();
      return var10000 + "." + EnumDyeColor.byDyeDamage(var2).I();
   }

   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      if (!var2.canPlayerEdit(var4.offset(var5), var5, var1)) {
         return false;
      } else {
         EnumDyeColor var9 = EnumDyeColor.byDyeDamage(var1.getMetadata());
         if (var9 == EnumDyeColor.WHITE) {
            if (O(var1, var3, var4)) {
               if (!var3.isRemote) {
                  var3.playAuxSFX(2005, var4, 0);
               }

               return true;
            }
         } else if (var9 == EnumDyeColor.BROWN) {
            IBlockState var10 = var3.getBlockState(var4);
            Block var11 = var10.getBlock();
            if (var11 == Blocks.log && var10.getValue(BlockPlanks.VARIANT) == BlockPlanks$EnumType.JUNGLE) {
               if (var5 == EnumFacing.DOWN) {
                  return false;
               }

               if (var5 == EnumFacing.UP) {
                  return false;
               }

               var4 = var4.offset(var5);
               if (var3.isAirBlock(var4)) {
                  IBlockState var12 = Blocks.cocoa.onBlockPlaced(var3, var4, var5, var6, var7, var8, 0, var2);
                  var3.setBlockState(var4, var12, 2);
                  if (!var2.capabilities.isCreativeMode) {
                     --var1.stackSize;
                  }
               }

               return true;
            }
         }

         return false;
      }
   }

   public static boolean O(ItemStack var0, World var1, BlockPos var2) {
      IBlockState var3 = var1.getBlockState(var2);
      if (var3.getBlock() instanceof IGrowable) {
         IGrowable var4 = (IGrowable)var3.getBlock();
         if (var4.canGrow(var1, var2, var3, var1.isRemote)) {
            if (!var1.isRemote) {
               if (var4.canUseBonemeal(var1, var1.rand, var2, var3)) {
                  var4.grow(var1, var1.rand, var2, var3);
               }

               --var0.stackSize;
            }

            return true;
         }
      }

      return false;
   }

   public static void spawnBonemealParticles(World var0, BlockPos var1, int var2) {
      if (var2 == 0) {
         var2 = 15;
      }

      Block var4 = var0.getBlockState(var1).getBlock();
      if (var4.getMaterial() != Material.air) {
         var4.setBlockBoundsBasedOnState(var0, var1);

         for(int var5 = 0; var5 < var2; ++var5) {
            double var6 = itemRand.nextGaussian() * 0.02;
            double var8 = itemRand.nextGaussian() * 0.02;
            double var10 = itemRand.nextGaussian() * 0.02;
            var0.spawnParticle(EnumParticleTypes.VILLAGER_HAPPY, (double)((float)var1.getX() + itemRand.nextFloat()), (double)var1.getY() + (double)itemRand.nextFloat() * var4.getBlockBoundsMaxY(), (double)((float)var1.getZ() + itemRand.nextFloat()), var6, var8, var10, new int[0]);
         }
      }

   }

   public boolean itemInteractionForEntity(ItemStack var1, EntityPlayer var2, EntityLivingBase var3) {
      if (var3 instanceof EntitySheep var4) {
         EnumDyeColor var5 = EnumDyeColor.byDyeDamage(var1.getMetadata());
         if (!var4.getSheared() && var4.getFleeceColor() != var5) {
            var4.setFleeceColor(var5);
            --var1.stackSize;
         }

         return true;
      } else {
         return false;
      }
   }

   public void getSubItems(Item var1, CreativeTabs var2, List var3) {
      for(int var5 = 0; var5 < 16; ++var5) {
         var3.add(new ItemStack(var1, 1, var5));
      }

   }
}
