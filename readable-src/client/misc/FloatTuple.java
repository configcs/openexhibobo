package client.misc;

public final class FloatTuple {
   public final boolean isValid;
   public final float panelX;
   public final float viewTop;
   public final float viewBottom;
   public final float viewHeight;
   public final float thumbY;
   public final float thumbHeight;
   public final float maxScroll;

   public FloatTuple(boolean var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.isValid = var1;
      this.panelX = var2;
      this.viewTop = var3;
      this.viewBottom = var4;
      this.viewHeight = var5;
      this.thumbY = var6;
      this.thumbHeight = var7;
      this.maxScroll = var8;
   }

   public static FloatTuple getFloatTuple() {
      return new FloatTuple(false, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }
}
