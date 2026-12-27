package client.util;

public enum GlTextureTarget {
   TEXTURE_1D(3552),
   TEXTURE_2D(3553),
   TEXTURE_3D((int)4118342229150433391L),
   TEXTURE_RECTANGLE((int)-371319872862255883L);

   public int glTarget;

   GlTextureTarget(int arg2) {
      this.glTarget = arg2;
   }

   public int getGlTarget() {
      return this.glTarget;
   }
}
