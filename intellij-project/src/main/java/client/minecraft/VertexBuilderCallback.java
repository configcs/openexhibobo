package client.minecraft;

import client.misc.MatrixState;
import net.minecraft.util.EnumFacing;

public interface VertexBuilderCallback {
   MatrixState getMatrixState();

   EnumFacing rotate(EnumFacing var1);

   int rotate(EnumFacing var1, int var2);
}
