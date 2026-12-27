package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneTorch extends BlockTorch {
   public static Map toggles = Maps.newHashMap();
   public final boolean isOn;
   public static final String p = "random.fizz";
   public static final long A = 60L;

   public boolean isBurnedOut(World var1, BlockPos var2, boolean var3) {
      if (!toggles.containsKey(var1)) {
         toggles.put(var1, Lists.newArrayList());
      }

      List var5 = (List)toggles.get(var1);
      if (var3) {
         var5.add(new BlockRedstoneTorch$Toggle(var2, var1.j()));
      }

      int var6 = 0;

      for(int var7 = 0; var7 < var5.size(); ++var7) {
         BlockRedstoneTorch$Toggle var8 = (BlockRedstoneTorch$Toggle)var5.get(var7);
         if (var8.pos.equals(var2)) {
            ++var6;
            if (var6 >= 8) {
               return true;
            }
         }
      }

      return false;
   }

   public BlockRedstoneTorch(boolean var1) {
      this.isOn = var1;
      this.setTickRandomly(true);
      this.setCreativeTab((CreativeTabs)null);
   }

   public int tickRate(World var1) {
      return 2;
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      if (this.isOn) {
         for(EnumFacing var8 : EnumFacing.values()) {
            var1.notifyNeighborsOfStateChange(var2.offset(var8), this);
         }
      }

   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      if (this.isOn) {
         for(EnumFacing var8 : EnumFacing.values()) {
            var1.notifyNeighborsOfStateChange(var2.offset(var8), this);
         }
      }

   }

   public int getWeakPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return this.isOn && var3.getValue(FACING) != var4 ? 15 : 0;
   }

   public boolean shouldBeOff(World var1, BlockPos var2, IBlockState var3) {
      EnumFacing var4 = ((EnumFacing)var3.getValue(FACING)).getOpposite();
      return var1.isSidePowered(var2.offset(var4), var4);
   }

   public void randomTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      boolean var6 = this.shouldBeOff(var1, var2, var3);
      List var7 = (List)toggles.get(var1);

      while(var7 != null && !var7.isEmpty() && var1.j() - ((BlockRedstoneTorch$Toggle)var7.get(0)).time > A) {
         var7.remove(0);
      }

      if (this.isOn) {
         if (var6) {
            var1.setBlockState(var2, Blocks.unlit_redstone_torch.getDefaultState().withProperty(FACING, (EnumFacing)var3.getValue(FACING)), 3);
            if (this.isBurnedOut(var1, var2, true)) {
               var1.playSoundEffect((double)((float)var2.getX() + 0.5F), (double)((float)var2.getY() + 0.5F), (double)((float)var2.getZ() + 0.5F), "random.fizz", 0.5F, 2.6F + (var1.rand.nextFloat() - var1.rand.nextFloat()) * 0.8F);

               for(int var8 = 0; var8 < 5; ++var8) {
                  double var9 = (double)var2.getX() + var4.nextDouble() * 0.6 + 0.2;
                  double var11 = (double)var2.getY() + var4.nextDouble() * 0.6 + 0.2;
                  double var13 = (double)var2.getZ() + var4.nextDouble() * 0.6 + 0.2;
                  var1.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var9, var11, var13, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
               }

               var1.scheduleUpdate(var2, var1.getBlockState(var2).getBlock(), 160);
            }
         }
      } else if (!var6 && !this.isBurnedOut(var1, var2, false)) {
         var1.setBlockState(var2, Blocks.redstone_torch.getDefaultState().withProperty(FACING, (EnumFacing)var3.getValue(FACING)), 3);
      }

   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (!this.onNeighborChangeInternal(var1, var2, var3) && this.isOn == this.shouldBeOff(var1, var2, var3)) {
         var1.scheduleUpdate(var2, this, this.tickRate(var1));
      }

   }

   public int getStrongPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return var4 == EnumFacing.DOWN ? this.getWeakPower(var1, var2, var3, var4) : 0;
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Item.getItemFromBlock(Blocks.redstone_torch);
   }

   public boolean canProvidePower() {
      return true;
   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (this.isOn) {
         double var5 = (double)var2.getX() + (double)0.5F + (var4.nextDouble() - (double)0.5F) * 0.2;
         double var7 = (double)var2.getY() + 0.7 + (var4.nextDouble() - (double)0.5F) * 0.2;
         double var9 = (double)var2.getZ() + (double)0.5F + (var4.nextDouble() - (double)0.5F) * 0.2;
         EnumFacing var11 = (EnumFacing)var3.getValue(FACING);
         if (var11.getAxis().h()) {
            EnumFacing var12 = var11.getOpposite();
            double var13 = 0.27;
            var5 += 0.27 * (double)var12.G();
            var7 += 0.22;
            var9 += 0.27 * (double)var12.m();
         }

         var1.spawnParticle(EnumParticleTypes.REDSTONE, var5, var7, var9, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

   }

   public Item getItem(World var1, BlockPos var2) {
      return Item.getItemFromBlock(Blocks.redstone_torch);
   }

   public boolean isAssociatedBlock(Block var1) {
      return var1 == Blocks.unlit_redstone_torch || var1 == Blocks.redstone_torch;
   }
}
