package net.minecraft.client.renderer;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;

public class WorldRenderer$State {
   public final int[] stateRawBuffer;
   public final VertexFormat stateVertexFormat;
   public TextureAtlasSprite[] u;

   public WorldRenderer$State(final WorldRenderer var1, int[] var2, VertexFormat var3, TextureAtlasSprite[] var4) {
      this.stateRawBuffer = var2;
      this.stateVertexFormat = var3;
      this.u = var4;
   }

   public WorldRenderer$State(final WorldRenderer var1, int[] var2, VertexFormat var3) {
      this.stateRawBuffer = var2;
      this.stateVertexFormat = var3;
   }

   public int[] getRawBuffer() {
      return this.stateRawBuffer;
   }

   public int getVertexCount() {
      return this.stateRawBuffer.length / this.stateVertexFormat.getIntegerSize();
   }

   public VertexFormat getVertexFormat() {
      return this.stateVertexFormat;
   }
}
