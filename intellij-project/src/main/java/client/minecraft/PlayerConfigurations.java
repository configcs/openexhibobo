package client.minecraft;

import client.minecraft.optifine.PlayerModelHttpClient;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;

public class PlayerConfigurations {
   public static Map playerLayerMap = null;
   public static boolean reloadEnabled = false;
   public static long lastReloadTime = 1798291046616L;
   public static final long RELOAD_INTERVAL_MS = 5000L;

   public static void renderPlayerLayers(ModelBiped var0, AbstractClientPlayer var1, float var2, float var3) {
      PlayerLayerRenderer var4 = computePlayerLayerRenderer(var1);
      if (var4 != null) {
         var4.render(var0, var1, var2, var3);
      }

   }

   public static synchronized PlayerLayerRenderer computePlayerLayerRenderer(AbstractClientPlayer var0) {
      if (reloadEnabled && System.currentTimeMillis() > lastReloadTime + RELOAD_INTERVAL_MS) {
         EntityPlayerSP var1 = Minecraft.getMinecraft().thePlayer;
         if (var1 != null) {
            putPlayerLayerRenderer(((AbstractClientPlayer)var1).e(), (PlayerLayerRenderer)null);
            lastReloadTime = System.currentTimeMillis();
         }
      }

      String var6 = var0.e();
      if (var6 == null) {
         return null;
      } else {
         PlayerLayerRenderer var2 = (PlayerLayerRenderer)getPlayerLayerMap().get(var6);
         if (var2 == null) {
            var2 = new PlayerLayerRenderer();
            getPlayerLayerMap().put(var6, var2);
            CustomModelConfigLoader var3 = new CustomModelConfigLoader(var6);
            String var10000 = PlayerModelHttpClient.getBaseUrl();
            String var4 = var10000 + "/users/" + var6 + ".cfg";
            DownloadThread var5 = new DownloadThread(var4, var3);
            var5.start();
         }

         return var2;
      }
   }

   public static synchronized void putPlayerLayerRenderer(String var0, PlayerLayerRenderer var1) {
      getPlayerLayerMap().put(var0, var1);
   }

   public static Map getPlayerLayerMap() {
      if (playerLayerMap == null) {
         playerLayerMap = new HashMap();
      }

      return playerLayerMap;
   }

   static {
      reloadEnabled = Boolean.getBoolean("player.models.reload");
      lastReloadTime = System.currentTimeMillis();
   }
}
