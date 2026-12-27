package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockPressurePlate extends BlockBasePressurePlate {
   public static final PropertyBool POWERED;
   public final BlockPressurePlate$Sensitivity sensitivity;

   public BlockPressurePlate(Material var1, BlockPressurePlate$Sensitivity var2) {
      super(var1);
      this.setDefaultState(this.blockState.getBaseState().withProperty(POWERED, false));
      this.sensitivity = var2;
   }

   public int getRedstoneStrength(IBlockState var1) {
      return (Boolean)var1.getValue(POWERED) ? 15 : 0;
   }

   public IBlockState setRedstoneStrength(IBlockState var1, int var2) {
      return var1.withProperty(POWERED, var2 > 0);
   }

   public int computeRedstoneStrength(World var1, BlockPos var2) {
      AxisAlignedBB var4 = this.getSensitiveAABB(var2);
      List var5;
      switch (this.sensitivity.ordinal()) {
         case 0 -> var5 = var1.getEntitiesWithinAABBExcludingEntity((Entity)null, var4);
         case 1 -> var5 = var1.getEntitiesWithinAABB(EntityLivingBase.class, var4);
         default -> {
            return 0;
         }
      }

      if (!var5.isEmpty()) {
         for(Entity var7 : client.util.DecompilerRuntime.<Entity>asIterable(var5)) {
            if (!var7.doesEntityNotTriggerPressurePlate()) {
               return 15;
            }
         }
      }

      return 0;
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(POWERED, var1 == 1);
   }

   public int getMetaFromState(IBlockState var1) {
      return (Boolean)var1.getValue(POWERED) ? 1 : 0;
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{POWERED});
   }

   static {
      String var0 = "powered";
      POWERED = PropertyBool.create(var0);
   }
}
