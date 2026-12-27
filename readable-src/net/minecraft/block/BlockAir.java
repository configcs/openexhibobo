package net.minecraft.block;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockAir extends Block {
   public static Map D = new IdentityHashMap();

   public BlockAir() {
      super(Material.air);
   }

   public int getRenderType() {
      return -1;
   }

   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean canCollideCheck(IBlockState var1, boolean var2) {
      return false;
   }

   public void dropBlockAsItemWithChance(World var1, BlockPos var2, IBlockState var3, float var4, int var5) {
   }

   public boolean isReplaceable(World var1, BlockPos var2) {
      return true;
   }

   public static void Y(Block var0, int var1) {
      if (!D.containsKey(var0)) {
         D.put(var0, var0.lightOpacity);
      }

      var0.lightOpacity = var1;
   }

   public static void n(Block var0) {
      if (D.containsKey(var0)) {
         int var1 = (Integer)D.get(var0);
         Y(var0, var1);
      }

   }
}
