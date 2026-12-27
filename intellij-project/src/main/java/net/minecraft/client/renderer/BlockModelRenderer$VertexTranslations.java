package net.minecraft.client.renderer;

import net.minecraft.util.EnumFacing;

public enum BlockModelRenderer$VertexTranslations {
   DOWN(0, 1, 2, 3),
   UP(2, 3, 0, 1),
   NORTH(3, 0, 1, 2),
   SOUTH(0, 1, 2, 3),
   WEST(3, 0, 1, 2),
   EAST(1, 2, 3, 0);

   public final int B;
   public final int v;
   public final int H;
   public final int Z;
   public static final BlockModelRenderer$VertexTranslations[] VALUES = new BlockModelRenderer$VertexTranslations[6];
   public static final BlockModelRenderer$VertexTranslations[] y = i();

   BlockModelRenderer$VertexTranslations(int arg2, int arg3, int arg4, int arg5) {
      this.B = arg2;
      this.v = arg3;
      this.H = arg4;
      this.Z = arg5;
   }

   public static BlockModelRenderer$VertexTranslations getVertexTranslations(EnumFacing var0) {
      return VALUES[var0.getIndex()];
   }

   public static BlockModelRenderer$VertexTranslations[] i() {
      return new BlockModelRenderer$VertexTranslations[]{DOWN, UP, NORTH, SOUTH, WEST, EAST};
   }

   static {
      VALUES[EnumFacing.DOWN.getIndex()] = DOWN;
      VALUES[EnumFacing.UP.getIndex()] = UP;
      VALUES[EnumFacing.NORTH.getIndex()] = NORTH;
      VALUES[EnumFacing.SOUTH.getIndex()] = SOUTH;
      VALUES[EnumFacing.WEST.getIndex()] = WEST;
      VALUES[EnumFacing.EAST.getIndex()] = EAST;
   }
}
