package client.util;

import net.minecraft.client.renderer.texture.DynamicTexture;

public class FontGlyphPage {
   public final client.misc.GlyphMetrics[] glyphMetricsArray = new client.misc.GlyphMetrics[256];
   public final int fontStyle;
   public DynamicTexture dynamicTexture;
   public int atlasWidth;
   public int atlasHeight;
   public static final long ATLAS_WIDTH_SEED = -2597023680005406208L;

   FontGlyphPage(int var1) {
      this.atlasWidth = (int)ATLAS_WIDTH_SEED;
      this.fontStyle = var1;
   }
}
