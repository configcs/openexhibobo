package net.minecraft.tileentity;

public class TileEntityBeacon$BeamSegment {
   public final float[] colors;
   public int height;

   public TileEntityBeacon$BeamSegment(float[] var1) {
      this.colors = var1;
      this.height = 1;
   }

   public void incrementHeight() {
      ++this.height;
   }

   public float[] getColors() {
      return this.colors;
   }

   public int getHeight() {
      return this.height;
   }
}
