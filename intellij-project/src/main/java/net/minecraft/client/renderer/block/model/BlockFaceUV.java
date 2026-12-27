package net.minecraft.client.renderer.block.model;

public class BlockFaceUV {
   public float[] uvs;
   public final int rotation;

   public BlockFaceUV(float[] var1, int var2) {
      this.uvs = var1;
      this.rotation = var2;
   }

   public float w(int var1) {
      if (this.uvs == null) {
         throw new NullPointerException("uvs");
      } else {
         int var2 = this.t(var1);
         return var2 != 0 && var2 != 1 ? this.uvs[2] : this.uvs[0];
      }
   }

   public float r(int var1) {
      if (this.uvs == null) {
         throw new NullPointerException("uvs");
      } else {
         int var2 = this.t(var1);
         return var2 != 0 && var2 != 3 ? this.uvs[3] : this.uvs[1];
      }
   }

   public int t(int var1) {
      return (var1 + this.rotation / 90) % 4;
   }

   public int Q(int var1) {
      return (var1 + (4 - this.rotation / 90)) % 4;
   }

   public void setUvs(float[] var1) {
      if (this.uvs == null) {
         this.uvs = var1;
      }

   }
}
