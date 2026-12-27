package net.minecraft.client.renderer.vertex;

public enum VertexFormatElement$EnumType {
   FLOAT(4, "Float", 5126),
   UBYTE(1, "Unsigned Byte", 5121),
   BYTE(1, "Byte", 5120),
   USHORT(2, "Unsigned Short", 5123),
   SHORT(2, "Short", 5122),
   UINT(4, "Unsigned Int", 5125),
   INT(4, "Int", 5124);

   public final int M;
   public final String displayName;
   public final int T;
   public static final VertexFormatElement$EnumType[] $VALUES = s();

   VertexFormatElement$EnumType(int arg2, String arg3, int arg4) {
      this.M = arg2;
      this.displayName = arg3;
      this.T = arg4;
   }

   public int z() {
      return this.M;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public int y() {
      return this.T;
   }

   public static VertexFormatElement$EnumType[] s() {
      return new VertexFormatElement$EnumType[]{FLOAT, UBYTE, BYTE, USHORT, SHORT, UINT, INT};
   }
}
