package client.minecraft;

import client.minecraft.optifine.PlayerConfigCallback;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import net.minecraft.src.Config;

public class CustomModelConfigLoader implements PlayerConfigCallback {
   public String playerName = null;

   public CustomModelConfigLoader(String var1) {
      this.playerName = var1;
   }

   public void onPlayerConfigDownloaded(String var1, byte[] var2, Throwable var3) {
      if (var2 != null) {
         try {
            String var4 = new String(var2, StandardCharsets.US_ASCII);
            JsonParser var5 = new JsonParser();
            JsonElement var6 = var5.parse(var4);
            PlayerItemParser var7 = new PlayerItemParser(this.playerName);
            PlayerLayerRenderer var8 = var7.getPlayerLayerRendererForJsonElement(var6);
            if (var8 != null) {
               var8.setEnabled(true);
               PlayerConfigurations.putPlayerLayerRenderer(this.playerName, var8);
            }
         } catch (Exception var12) {
            String var10001 = var12.getClass().getName();
            String var9 = var12.getMessage();
            String var10 = var10001;
            Config.info("Error parsing configuration: " + var1 + ", " + var10 + ": " + var9);
         }
      }

   }
}
