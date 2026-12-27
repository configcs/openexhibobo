package net.minecraft.item;

import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.world.World;

public class ItemEnderEye extends Item {
   public ItemEnderEye() {
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      IBlockState var10 = var3.getBlockState(var4);
      if (var2.canPlayerEdit(var4.offset(var5), var5, var1) && var10.getBlock() == Blocks.end_portal_frame && !(Boolean)var10.getValue(BlockEndPortalFrame.EYE)) {
         if (var3.isRemote) {
            return true;
         } else {
            var3.setBlockState(var4, var10.withProperty(BlockEndPortalFrame.EYE, true), 2);
            var3.updateComparatorOutputLevel(var4, Blocks.end_portal_frame);
            --var1.stackSize;

            for(int var11 = 0; var11 < 16; ++var11) {
               double var12 = (double)((float)var4.getX() + (5.0F + itemRand.nextFloat() * 6.0F) / 16.0F);
               double var14 = (double)((float)var4.getY() + 0.8125F);
               double var16 = (double)((float)var4.getZ() + (5.0F + itemRand.nextFloat() * 6.0F) / 16.0F);
               double var18 = (double)0.0F;
               double var20 = (double)0.0F;
               double var22 = (double)0.0F;
               var3.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var12, var14, var16, var18, var20, var22, new int[0]);
            }

            EnumFacing var24 = (EnumFacing)var10.getValue(BlockEndPortalFrame.FACING);
            int var25 = 0;
            int var13 = 0;
            boolean var26 = false;
            boolean var15 = true;
            EnumFacing var27 = var24.rotateY();

            for(int var17 = -2; var17 <= 2; ++var17) {
               BlockPos var31 = var4.offset(var27, var17);
               IBlockState var19 = var3.getBlockState(var31);
               if (var19.getBlock() == Blocks.end_portal_frame) {
                  if (!(Boolean)var19.getValue(BlockEndPortalFrame.EYE)) {
                     var15 = false;
                     break;
                  }

                  var13 = var17;
                  if (!var26) {
                     var25 = var17;
                     var26 = true;
                  }
               }
            }

            if (var15 && var13 == var25 + 2) {
               BlockPos var28 = var4.offset(var24, 4);

               for(int var32 = var25; var32 <= var13; ++var32) {
                  BlockPos var35 = var28.offset(var27, var32);
                  IBlockState var38 = var3.getBlockState(var35);
                  if (var38.getBlock() != Blocks.end_portal_frame || !(Boolean)var38.getValue(BlockEndPortalFrame.EYE)) {
                     var15 = false;
                     break;
                  }
               }

               for(int var33 = var25 - 1; var33 <= var13 + 1; var33 += 4) {
                  var28 = var4.offset(var27, var33);

                  for(int var36 = 1; var36 <= 3; ++var36) {
                     BlockPos var39 = var28.offset(var24, var36);
                     IBlockState var21 = var3.getBlockState(var39);
                     if (var21.getBlock() != Blocks.end_portal_frame || !(Boolean)var21.getValue(BlockEndPortalFrame.EYE)) {
                        var15 = false;
                        break;
                     }
                  }
               }

               if (var15) {
                  for(int var34 = var25; var34 <= var13; ++var34) {
                     var28 = var4.offset(var27, var34);

                     for(int var37 = 1; var37 <= 3; ++var37) {
                        BlockPos var40 = var28.offset(var24, var37);
                        var3.setBlockState(var40, Blocks.end_portal.getDefaultState(), 2);
                     }
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public ItemStack onItemRightClick(ItemStack var1, World var2, EntityPlayer var3) {
      MovingObjectPosition var4 = this.getMovingObjectPositionFromPlayer(var2, var3, false);
      if (var4 != null && var4.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK && var2.getBlockState(var4.getBlockPos()).getBlock() == Blocks.end_portal_frame) {
         return var1;
      } else {
         if (!var2.isRemote) {
            BlockPos var5 = var2.getStrongholdPos("Stronghold", new BlockPos(var3));
            if (var5 != null) {
               EntityEnderEye var6 = new EntityEnderEye(var2, var3.posX, var3.posY, var3.posZ);
               var6.moveTowards(var5);
               var2.spawnEntityInWorld(var6);
               var2.playSoundAtEntity(var3, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
               var2.playAuxSFXAtEntity((EntityPlayer)null, 1002, new BlockPos(var3), 0);
               if (!var3.capabilities.isCreativeMode) {
                  --var1.stackSize;
               }

               var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
            }
         }

         return var1;
      }
   }
}
