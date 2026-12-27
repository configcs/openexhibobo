package client.util;

import org.lwjgl.opengl.GL11;

public class FontGlyph {
   public char ch;
   public float width;
   public float height;
   public int textureId;

   public FontGlyph(final exhibition.management.font.TTFFontRenderer var1, char var2, float var3, float var4, int var5) {
      this.ch = var2;
      this.width = var3;
      this.height = var4;
      this.textureId = var5;
   }

   public void bindTexture() {
      GL11.glBindTexture(3553, this.textureId);
   }
}
