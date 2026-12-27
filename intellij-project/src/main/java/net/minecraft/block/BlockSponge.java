package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Tuple;
import net.minecraft.world.World;

public class BlockSponge extends Block {
   public static final PropertyBool WET = PropertyBool.create("wet");

   public BlockSponge() {
      super(Material.sponge);
      this.setDefaultState(this.blockState.getBaseState().withProperty(WET, false));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public String getLocalizedName() {
      String var10000 = this.getUnlocalizedName();
      return StatCollector.translateToLocal(var10000 + ".dry.name");
   }

   public int damageDropped(IBlockState var1) {
      return (Boolean)var1.getValue(WET) ? 1 : 0;
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      this.tryAbsorb(var1, var2, var3);
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      this.tryAbsorb(var1, var2, var3);
      super.onNeighborBlockChange(var1, var2, var3, var4);
   }

   public void tryAbsorb(World var1, BlockPos var2, IBlockState var3) {
      if (!(Boolean)var3.getValue(WET) && this.absorb(var1, var2)) {
         var1.setBlockState(var2, var3.withProperty(WET, true), 2);
         var1.playAuxSFX(2001, var2, Block.getIdFromBlock(Blocks.water));
      }

   }

   public boolean absorb(World var1, BlockPos var2) {
      LinkedList var4 = Lists.newLinkedList();
      ArrayList var5 = Lists.newArrayList();
      var4.add(new Tuple(var2, 0));
      int var6 = 0;

      while(!var4.isEmpty()) {
         Tuple var7 = (Tuple)var4.poll();
         BlockPos var8 = (BlockPos)var7.S();
         int var9 = (Integer)var7.H();

         for(EnumFacing var13 : EnumFacing.values()) {
            BlockPos var14 = var8.offset(var13);
            if (var1.getBlockState(var14).getBlock().getMaterial() == Material.water) {
               var1.setBlockState(var14, Blocks.air.getDefaultState(), 2);
               var5.add(var14);
               ++var6;
               if (var9 < 6) {
                  var4.add(new Tuple(var14, var9 + 1));
               }
            }
         }

         if (var6 > 64) {
            break;
         }
      }

      for(BlockPos var16 : client.util.DecompilerRuntime.<BlockPos>asIterable(var5)) {
         var1.notifyNeighborsOfStateChange(var16, Blocks.air);
      }

      return var6 > 0;
   }

   public void getSubBlocks(Item var1, CreativeTabs var2, List var3) {
      var3.add(new ItemStack(var1, 1, 0));
      var3.add(new ItemStack(var1, 1, 1));
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(WET, (var1 & 1) == 1);
   }

   public int getMetaFromState(IBlockState var1) {
      return (Boolean)var1.getValue(WET) ? 1 : 0;
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{WET});
   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if ((Boolean)var3.getValue(WET)) {
         EnumFacing var6 = EnumFacing.random(var4);
         if (var6 != EnumFacing.UP && !World.P(var1, var2.offset(var6))) {
            double var7 = (double)var2.getX();
            double var9 = (double)var2.getY();
            double var11 = (double)var2.getZ();
            if (var6 == EnumFacing.DOWN) {
               var9 -= 0.05;
               var7 += var4.nextDouble();
               var11 += var4.nextDouble();
            } else {
               var9 += var4.nextDouble() * 0.8;
               if (var6.getAxis() == EnumFacing$Axis.X) {
                  var11 += var4.nextDouble();
                  if (var6 == EnumFacing.EAST) {
                     ++var7;
                  } else {
                     var7 += 0.05;
                  }
               } else {
                  var7 += var4.nextDouble();
                  if (var6 == EnumFacing.SOUTH) {
                     ++var11;
                  } else {
                     var11 += 0.05;
                  }
               }
            }

            var1.spawnParticle(EnumParticleTypes.DRIP_WATER, var7, var9, var11, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }
      }

   }
}
