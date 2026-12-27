package client.util;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import org.lwjgl.BufferUtils;

public class RenderPoint {
   public FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(3);
   public IntBuffer intBuffer = BufferUtils.createIntBuffer(16);
   public FloatBuffer floatBuffer_2 = BufferUtils.createFloatBuffer(16);
   public FloatBuffer floatBuffer_3 = BufferUtils.createFloatBuffer(16);
   public double[] valArray = new double[3];

   public RenderPoint(double[] var1) {
      this.valArray[0] = var1[0];
      this.valArray[1] = var1[1];
      this.valArray[2] = var1[2];
   }
}
