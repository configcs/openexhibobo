package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.util.EnumFacing$Plane;

public abstract class BlockDirectional extends Block {
   public static final PropertyDirection FACING;

   public BlockDirectional(Material var1) {
      super(var1);
   }

   public BlockDirectional(Material var1, MapColor var2) {
      super(var1, var2);
   }

   static {
      String var0 = "facing";
      FACING = PropertyDirection.create(var0, (Predicate)EnumFacing$Plane.HORIZONTAL);
   }
}
