package client.minecraft;

import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumFacing;

public interface VertexBuilder {
   VertexFormat getVertexFormat();

   void setQuadTint(int var1);

   void processEnumFacing(EnumFacing var1);

   void setQuadColored();

   void put(int var1, float[] var2);
}
