package net.minecraft.client.renderer.block.model;

import net.minecraft.util.EnumFacing;

public enum ItemModelGenerator$SpanFacing {
   UP(EnumFacing.UP, 0, -1),
   DOWN(EnumFacing.DOWN, 0, 1),
   LEFT(EnumFacing.EAST, -1, 0),
   RIGHT(EnumFacing.WEST, 1, 0);

   public final EnumFacing facing;
   public final int I;
   public final int A;
   public static final ItemModelGenerator$SpanFacing[] $VALUES = B();

   ItemModelGenerator$SpanFacing(EnumFacing arg2, int arg3, int arg4) {
      this.facing = arg2;
      this.I = arg3;
      this.A = arg4;
   }

   public EnumFacing getFacing() {
      return this.facing;
   }

   public int o() {
      return this.I;
   }

   public int I() {
      return this.A;
   }

   public boolean z() {
      return this == DOWN || this == UP;
   }

   public static ItemModelGenerator$SpanFacing[] B() {
      return new ItemModelGenerator$SpanFacing[]{UP, DOWN, LEFT, RIGHT};
   }
}
