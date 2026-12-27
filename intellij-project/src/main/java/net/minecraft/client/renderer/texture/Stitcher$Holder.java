package net.minecraft.client.renderer.texture;

public class Stitcher$Holder implements Comparable {
   public final TextureAtlasSprite theTexture;
   public final int width;
   public final int height;
   public final int g;
   public boolean rotated;
   public float scaleFactor = 1.0F;

   public Stitcher$Holder(TextureAtlasSprite var1, int var2) {
      this.theTexture = var1;
      this.width = var1.getIconWidth();
      this.height = var1.getIconHeight();
      this.g = var2;
      this.rotated = Stitcher.getMipmapDimension(this.height, var2) > Stitcher.getMipmapDimension(this.width, var2);
   }

   public TextureAtlasSprite getAtlasSprite() {
      return this.theTexture;
   }

   public int N() {
      return this.rotated ? Stitcher.getMipmapDimension((int)((float)this.height * this.scaleFactor), this.g) : Stitcher.getMipmapDimension((int)((float)this.width * this.scaleFactor), this.g);
   }

   public int d() {
      return this.rotated ? Stitcher.getMipmapDimension((int)((float)this.width * this.scaleFactor), this.g) : Stitcher.getMipmapDimension((int)((float)this.height * this.scaleFactor), this.g);
   }

   public void rotate() {
      this.rotated = !this.rotated;
   }

   public boolean isRotated() {
      return this.rotated;
   }

   public void setNewDimension(int var1) {
      if (this.width > var1 && this.height > var1) {
         this.scaleFactor = (float)var1 / (float)Math.min(this.width, this.height);
      }

   }

   public String toString() {
      return "Holder{width=" + this.width + ", height=" + this.height + "}";
   }

   public int compareTo(Stitcher$Holder var1) {
      int var3;
      if (this.d() == var1.d()) {
         if (this.N() == var1.N()) {
            if (this.theTexture.getIconName() == null) {
               return var1.theTexture.getIconName() == null ? 0 : -1;
            }

            return this.theTexture.getIconName().compareTo(var1.theTexture.getIconName());
         }

         var3 = this.N() < var1.N() ? 1 : -1;
      } else {
         var3 = this.d() < var1.d() ? 1 : -1;
      }

      return var3;
   }

   public int compareTo(Object var1) {
      return this.compareTo((Stitcher$Holder)var1);
   }
}
