package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class BlockLog extends BlockRotatedPillar {
   public static final PropertyEnum LOG_AXIS;

   public BlockLog() {
      super(Material.wood);
      this.setCreativeTab(CreativeTabs.tabBlock);
      this.setHardness(2.0F);
      this.setStepSound(soundTypeWood);
   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      byte var5 = 4;
      int var6 = var5 + 1;
      if (var1.isAreaLoaded(var2.add(-var6, -var6, -var6), var2.add(var6, var6, var6))) {
         for(BlockPos var8 : client.util.DecompilerRuntime.<BlockPos>asIterable(BlockPos.getAllInBox(var2.add(-var5, -var5, -var5), var2.add(var5, var5, var5)))) {
            IBlockState var9 = var1.getBlockState(var8);
            if (var9.getBlock().getMaterial() == Material.leaves && !(Boolean)var9.getValue(BlockLeaves.CHECK_DECAY)) {
               var1.setBlockState(var8, var9.withProperty(BlockLeaves.CHECK_DECAY, true), 4);
            }
         }
      }

   }

   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return super.onBlockPlaced(var1, var2, var3, var4, var5, var6, var7, var8).withProperty(LOG_AXIS, BlockLog$EnumAxis.fromFacingAxis(var3.getAxis()));
   }

   static {
      String var0 = "axis";
      LOG_AXIS = PropertyEnum.create(var0, BlockLog$EnumAxis.class);
   }
}
