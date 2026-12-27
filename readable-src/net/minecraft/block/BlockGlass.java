package net.minecraft.block;

import exhibition.Client;
import exhibition.module.impl.render.Xray;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.EnumWorldBlockLayer;

public class BlockGlass extends BlockBreakable {
   public BlockGlass(Material var1, boolean var2) {
      super(var1, var2);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public int quantityDropped(Random var1) {
      return 0;
   }

   public EnumWorldBlockLayer getBlockLayer() {
      return Client.getModuleManager().isClass(Xray.class) ? super.getBlockLayer() : EnumWorldBlockLayer.CUTOUT;
   }

   public boolean isFullCube() {
      return false;
   }

   public boolean canSilkHarvest() {
      return true;
   }
}
