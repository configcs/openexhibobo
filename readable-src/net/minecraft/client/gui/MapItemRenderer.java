package net.minecraft.client.gui;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;

public class MapItemRenderer {
   public static final ResourceLocation mapIcons;
   public final TextureManager textureManager;
   public final Map loadedMaps = Maps.newHashMap();

   public MapItemRenderer(TextureManager var1) {
      this.textureManager = var1;
   }

   public void updateMapTexture(MapData var1) {
      this.getMapRendererInstance(var1).updateMapTexture();
   }

   public void renderMap(MapData var1, boolean var2) {
      this.getMapRendererInstance(var1).render(var2);
   }

   public MapItemRenderer$Instance getMapRendererInstance(MapData var1) {
      MapItemRenderer$Instance var2 = (MapItemRenderer$Instance)this.loadedMaps.get(var1.mapName);
      if (var2 == null) {
         var2 = new MapItemRenderer$Instance(this, var1);
         this.loadedMaps.put(var1.mapName, var2);
      }

      return var2;
   }

   public void clearLoadedMaps() {
      for(MapItemRenderer$Instance var3 : client.util.DecompilerRuntime.<MapItemRenderer$Instance>asIterable(this.loadedMaps.values())) {
         this.textureManager.deleteTexture(var3.location);
      }

      this.loadedMaps.clear();
   }

   static {
      String var0 = "textures/map/map_icons.png";
      mapIcons = new ResourceLocation(var0);
   }
}
