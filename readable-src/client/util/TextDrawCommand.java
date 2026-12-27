package client.util;

public final class TextDrawCommand {
   public final TTFFontRenderer tTFFontRenderer;
   public final String content;
   public final float x;
   public final float y;
   public final int color;
   public final boolean shadow;
   public final boolean smooth;

   TextDrawCommand(TTFFontRenderer var1, String var2, float var3, float var4, int var5, boolean var6, boolean var7) {
      this.tTFFontRenderer = var1;
      this.content = var2;
      this.x = var3;
      this.y = var4;
      this.color = var5;
      this.shadow = var6;
      this.smooth = var7;
   }
}
