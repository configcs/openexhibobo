package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockRedstoneOre extends Block {
   public final boolean isOn;

   public BlockRedstoneOre(boolean var1) {
      super(Material.rock);
      if (var1) {
         this.setTickRandomly(true);
      }

      this.isOn = var1;
   }

   public int tickRate(World var1) {
      return 30;
   }

   public void onBlockClicked(World var1, BlockPos var2, EntityPlayer var3) {
      this.activate(var1, var2);
      super.onBlockClicked(var1, var2, var3);
   }

   public void onEntityCollidedWithBlock(World var1, BlockPos var2, Entity var3) {
      this.activate(var1, var2);
      super.onEntityCollidedWithBlock(var1, var2, var3);
   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      this.activate(var1, var2);
      return super.onBlockActivated(var1, var2, var3, var4, var5, var6, var7, var8);
   }

   public void activate(World var1, BlockPos var2) {
      this.spawnParticles(var1, var2);
      if (this == Blocks.redstone_ore) {
         var1.setBlockState(var2, Blocks.lit_redstone_ore.getDefaultState());
      }

   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (this == Blocks.lit_redstone_ore) {
         var1.setBlockState(var2, Blocks.redstone_ore.getDefaultState());
      }

   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Items.redstone;
   }

   public int quantityDroppedWithBonus(int var1, Random var2) {
      return this.quantityDropped(var2) + var2.nextInt(var1 + 1);
   }

   public int quantityDropped(Random var1) {
      return 4 + var1.nextInt(2);
   }

   public void dropBlockAsItemWithChance(World var1, BlockPos var2, IBlockState var3, float var4, int var5) {
      super.dropBlockAsItemWithChance(var1, var2, var3, var4, var5);
      if (this.getItemDropped(var3, var1.rand, var5) != Item.getItemFromBlock(this)) {
         int var6 = 1 + var1.rand.nextInt(5);
         this.dropXpOnBlockBreak(var1, var2, var6);
      }

   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (this.isOn) {
         this.spawnParticles(var1, var2);
      }

   }

   public void spawnParticles(World var1, BlockPos var2) {
      Random var4 = var1.rand;
      double var5 = (double)0.0625F;

      for(int var7 = 0; var7 < 6; ++var7) {
         double var8 = (double)((float)var2.getX() + var4.nextFloat());
         double var10 = (double)((float)var2.getY() + var4.nextFloat());
         double var12 = (double)((float)var2.getZ() + var4.nextFloat());
         if (var7 == 0 && !var1.getBlockState(var2.up()).getBlock().isOpaqueCube()) {
            var10 = (double)var2.getY() + var5 + (double)1.0F;
         }

         if (var7 == 1 && !var1.getBlockState(var2.down()).getBlock().isOpaqueCube()) {
            var10 = (double)var2.getY() - var5;
         }

         if (var7 == 2 && !var1.getBlockState(var2.south()).getBlock().isOpaqueCube()) {
            var12 = (double)var2.getZ() + var5 + (double)1.0F;
         }

         if (var7 == 3 && !var1.getBlockState(var2.north()).getBlock().isOpaqueCube()) {
            var12 = (double)var2.getZ() - var5;
         }

         if (var7 == 4 && !var1.getBlockState(var2.east()).getBlock().isOpaqueCube()) {
            var8 = (double)var2.getX() + var5 + (double)1.0F;
         }

         if (var7 == 5 && !var1.getBlockState(var2.west()).getBlock().isOpaqueCube()) {
            var8 = (double)var2.getX() - var5;
         }

         if (var8 < (double)var2.getX() || var8 > (double)(var2.getX() + 1) || var10 < (double)0.0F || var10 > (double)(var2.getY() + 1) || var12 < (double)var2.getZ() || var12 > (double)(var2.getZ() + 1)) {
            var1.spawnParticle(EnumParticleTypes.REDSTONE, var8, var10, var12, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }
      }

   }

   public ItemStack createStackedBlock(IBlockState var1) {
      return new ItemStack(Blocks.redstone_ore);
   }
}
