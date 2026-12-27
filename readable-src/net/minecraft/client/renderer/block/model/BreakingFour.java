package net.minecraft.client.renderer.block.model;

import java.util.Arrays;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class BreakingFour extends BakedQuad {
   public final TextureAtlasSprite texture;

   public BreakingFour(BakedQuad var1, TextureAtlasSprite var2) {
      super(Arrays.copyOf(var1.getVertexData(), var1.getVertexData().length), var1.tintIndex, FaceBakery.getFacingFromVertexData(var1.getVertexData()));
      this.texture = var2;
      this.remapQuad();
      this.E();
   }

   public void remapQuad() {
      for (int var2 = 0; var2 < 4; var2++) {
         this.remapVert(var2);
      }
   }

   public void remapVert(int var1) {
      int var3 = this.vertexData.length / 4;
      int var4 = var3 * var1;
      float var5 = Float.intBitsToFloat(this.vertexData[var4]);
      float var6 = Float.intBitsToFloat(this.vertexData[var4 + 1]);
      float var7 = Float.intBitsToFloat(this.vertexData[var4 + 2]);
      float var8 = 0.0F;
      float var9 = 0.0F;
      switch (BreakingFour$1.q[this.face.ordinal()]) {
         case 1:
            var8 = var5 * 16.0F;
            var9 = (1.0F - var7) * 16.0F;
            break;
         case 2:
            var8 = var5 * 16.0F;
            var9 = var7 * 16.0F;
            break;
         case 3:
            var8 = (1.0F - var5) * 16.0F;
            var9 = (1.0F - var6) * 16.0F;
            break;
         case 4:
            var8 = var5 * 16.0F;
            var9 = (1.0F - var6) * 16.0F;
            break;
         case 5:
            var8 = var7 * 16.0F;
            var9 = (1.0F - var6) * 16.0F;
            break;
         case 6:
            var8 = (1.0F - var7) * 16.0F;
            var9 = (1.0F - var6) * 16.0F;
      }

      this.vertexData[var4 + 4] = Float.floatToRawIntBits(this.texture.getInterpolatedU(var8));
      this.vertexData[var4 + 4 + 1] = Float.floatToRawIntBits(this.texture.getInterpolatedV(var9));
   }
}
