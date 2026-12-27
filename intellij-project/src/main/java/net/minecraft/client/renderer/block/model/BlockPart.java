package net.minecraft.client.renderer.block.model;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.EnumFacing;
import org.lwjgl.util.vector.Vector3f;

public class BlockPart {
   public final Vector3f H;
   public final Vector3f V;
   public final Map mapFaces;
   public final BlockPartRotation partRotation;
   public final boolean shade;

   public BlockPart(Vector3f var1, Vector3f var2, Map var3, BlockPartRotation var4, boolean var5) {
      this.H = var1;
      this.V = var2;
      this.mapFaces = var3;
      this.partRotation = var4;
      this.shade = var5;
      this.setDefaultUvs();
   }

   public void setDefaultUvs() {
      for (Entry var3 : client.util.DecompilerRuntime.<Entry>asIterable(this.mapFaces.entrySet())) {
         float[] var4 = this.getFaceUvs((EnumFacing)var3.getKey());
         ((BlockPartFace)var3.getValue()).blockFaceUV.setUvs(var4);
      }
   }

   public float[] getFaceUvs(EnumFacing var1) {
      return switch (BlockPart$1.A[var1.ordinal()]) {
         case 1, 2 -> new float[]{this.H.x, this.H.z, this.V.x, this.V.z};
         case 3, 4 -> new float[]{this.H.x, 16.0F - this.V.y, this.V.x, 16.0F - this.H.y};
         case 5, 6 -> new float[]{this.H.z, 16.0F - this.V.y, this.V.z, 16.0F - this.H.y};
         default -> throw new NullPointerException();
      };
   }
}
