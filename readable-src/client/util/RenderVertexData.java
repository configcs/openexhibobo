package client.util;

import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumType;

public class RenderVertexData {
   public int elementIndex;
   public int elementCount;
   public VertexFormatElement$EnumType enumType;
   public int byteOffset;

   public RenderVertexData(int var1, int var2, VertexFormatElement$EnumType var3) {
      this.elementIndex = var1;
      this.elementCount = var2;
      this.enumType = var3;
   }
}
