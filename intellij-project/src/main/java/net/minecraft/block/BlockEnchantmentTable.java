package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockEnchantmentTable extends BlockContainer {
   public BlockEnchantmentTable() {
      super(Material.rock, MapColor.redColor);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
      this.setLightOpacity(0);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   public boolean isFullCube() {
      return false;
   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      super.randomDisplayTick(var1, var2, var3, var4);

      for(int var6 = -2; var6 <= 2; ++var6) {
         for(int var7 = -2; var7 <= 2; ++var7) {
            if (var6 > -2 && var6 < 2 && var7 == -1) {
               var7 = 2;
            }

            if (var4.nextInt(16) == 0) {
               for(int var8 = 0; var8 <= 1; ++var8) {
                  BlockPos var9 = var2.add(var6, var8, var7);
                  if (var1.getBlockState(var9).getBlock() == Blocks.bookshelf) {
                     if (!var1.isAirBlock(var2.add(var6 / 2, 0, var7 / 2))) {
                        break;
                     }

                     var1.spawnParticle(EnumParticleTypes.ENCHANTMENT_TABLE, (double)var2.getX() + (double)0.5F, (double)var2.getY() + (double)2.0F, (double)var2.getZ() + (double)0.5F, (double)((float)var6 + var4.nextFloat()) - (double)0.5F, (double)((float)var8 - var4.nextFloat() - 1.0F), (double)((float)var7 + var4.nextFloat()) - (double)0.5F, new int[0]);
                  }
               }
            }
         }
      }

   }

   public boolean isOpaqueCube() {
      return false;
   }

   public int getRenderType() {
      return 3;
   }

   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntityEnchantmentTable();
   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var1.isRemote) {
         return true;
      } else {
         TileEntity var9 = var1.getTileEntity(var2);
         if (var9 instanceof TileEntityEnchantmentTable) {
            var4.displayGui((TileEntityEnchantmentTable)var9);
         }

         return true;
      }
   }

   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
      super.onBlockPlacedBy(var1, var2, var3, var4, var5);
      if (var5.hasDisplayName()) {
         TileEntity var6 = var1.getTileEntity(var2);
         if (var6 instanceof TileEntityEnchantmentTable) {
            ((TileEntityEnchantmentTable)var6).setCustomName(var5.getDisplayName());
         }
      }

   }
}
