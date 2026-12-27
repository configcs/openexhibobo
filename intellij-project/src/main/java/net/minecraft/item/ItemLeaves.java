package net.minecraft.item;

import net.minecraft.block.BlockLeaves;

public class ItemLeaves extends ItemBlock {
   public final BlockLeaves leaves;

   public ItemLeaves(BlockLeaves var1) {
      super(var1);
      this.leaves = var1;
      this.setMaxDamage(0);
      this.setHasSubtypes(true);
   }

   public int getMetadata(int var1) {
      return var1 | 4;
   }

   public int getColorFromItemStack(ItemStack var1, int var2) {
      return this.leaves.getRenderColor(this.leaves.getStateFromMeta(var1.getMetadata()));
   }

   public String getUnlocalizedName(ItemStack var1) {
      String var10000 = super.getUnlocalizedName();
      return var10000 + "." + this.leaves.getWoodType(var1.getMetadata()).q();
   }
}
