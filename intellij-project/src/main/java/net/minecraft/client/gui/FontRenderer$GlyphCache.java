package net.minecraft.client.gui;

import java.util.LinkedHashMap;
import java.util.Map;

public class FontRenderer$GlyphCache extends LinkedHashMap {
   final FontRenderer W;

   FontRenderer$GlyphCache(FontRenderer var1, int var2, float var3, boolean var4) {
      super(var2, var3, var4);
      this.W = var1;
   }

   public boolean removeEldestEntry(Map.Entry var1) {
      return this.size() > 512;
   }
}
