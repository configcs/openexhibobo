package net.minecraft.client.renderer.vertex;

public enum VertexFormatElement$EnumUsage {
   POSITION("Position"),
   NORMAL("Normal"),
   COLOR("Vertex Color"),
   UV("UV"),
   MATRIX("Bone Matrix"),
   BLEND_WEIGHT("Blend Weight"),
   PADDING("Padding");

   public final String displayName;
   public static final VertexFormatElement$EnumUsage[] $VALUES = x();

   VertexFormatElement$EnumUsage(String arg2) {
      this.displayName = arg2;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public static VertexFormatElement$EnumUsage[] x() {
      return new VertexFormatElement$EnumUsage[]{POSITION, NORMAL, COLOR, UV, MATRIX, BLEND_WEIGHT, PADDING};
   }
}
