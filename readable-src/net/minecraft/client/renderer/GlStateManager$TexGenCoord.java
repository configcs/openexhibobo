package net.minecraft.client.renderer;

public class GlStateManager$TexGenCoord {
   public GlStateManager$BooleanState textureGen;
   public int coord;
   public int param = -1;

   public GlStateManager$TexGenCoord(int var1, int var2) {
      this.coord = var1;
      this.textureGen = new GlStateManager$BooleanState(var2);
   }
}
