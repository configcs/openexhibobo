package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.util.EnumFacing$Axis;

public abstract class BlockRotatedPillar extends Block {
   public static final PropertyEnum AXIS;

   public BlockRotatedPillar(Material var1) {
      super(var1, var1.getMaterialMapColor());
   }

   public BlockRotatedPillar(Material var1, MapColor var2) {
      super(var1, var2);
   }

   static {
      String var0 = "axis";
      AXIS = PropertyEnum.create(var0, EnumFacing$Axis.class);
   }
}
