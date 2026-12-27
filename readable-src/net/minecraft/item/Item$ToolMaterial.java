package net.minecraft.item;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;

public enum Item$ToolMaterial {
   WOOD(0, 59, 2.0F, 0.0F, 15),
   STONE(1, 131, 4.0F, 1.0F, 5),
   IRON(2, 250, 6.0F, 2.0F, 14),
   EMERALD(3, 1561, 8.0F, 3.0F, 10),
   GOLD(0, 32, 12.0F, 0.0F, 22);

   public final int N;
   public final int Z;
   public final float c;
   public final float A;
   public final int r;
   public static final Item$ToolMaterial[] $VALUES = t();

   Item$ToolMaterial(int arg2, int arg3, float arg4, float arg5, int arg6) {
      this.N = arg2;
      this.Z = arg3;
      this.c = arg4;
      this.A = arg5;
      this.r = arg6;
   }

   public int k() {
      return this.Z;
   }

   public float N() {
      return this.c;
   }

   public float Q() {
      return this.A;
   }

   public int v() {
      return this.N;
   }

   public int R() {
      return this.r;
   }

   public Item getRepairItem() {
      return this == WOOD
         ? Item.getItemFromBlock(Blocks.planks)
         : (
            this == STONE
               ? Item.getItemFromBlock(Blocks.cobblestone)
               : (this == GOLD ? Items.gold_ingot : (this == IRON ? Items.iron_ingot : (this == EMERALD ? Items.diamond : null)))
         );
   }

   public static Item$ToolMaterial[] t() {
      return new Item$ToolMaterial[]{WOOD, STONE, IRON, EMERALD, GOLD};
   }
}
