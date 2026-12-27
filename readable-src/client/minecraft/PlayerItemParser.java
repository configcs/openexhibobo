package client.minecraft;

import client.minecraft.optifine.ModelJsonParser;
import client.minecraft.optifine.PlayerModelHttpClient;
import client.network.HttpRequestUtil;
import client.util.JsonUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class PlayerItemParser {
   public String playerName = null;
   public static final String ITEMS = "items";
   public static final String TYPE_KEY = "type";
   public static final String ACTIVE = "active";

   public PlayerItemParser(String var1) {
      this.playerName = var1;
   }

   public PlayerLayerRenderer getPlayerLayerRendererForJsonElement(JsonElement var1) {
      if (var1 == null) {
         throw new JsonParseException("JSON object is null, player: " + this.playerName);
      } else {
         JsonObject var3 = (JsonObject)var1;
         PlayerLayerRenderer var4 = new PlayerLayerRenderer();
         JsonArray var5 = (JsonArray)var3.get("items");
         if (var5 != null) {
            for(int var6 = 0; var6 < var5.size(); ++var6) {
               JsonObject var7 = (JsonObject)var5.get(var6);
               boolean var8 = JsonUtil.isJsonObject(var7, "active", true);
               if (var8) {
                  String var9 = JsonUtil.getString(var7, "type");
                  if (var9 == null) {
                     Config.warn("Item type is null, player: " + this.playerName);
                  } else {
                     String var10 = JsonUtil.getString(var7, "model");
                     if (var10 == null) {
                        var10 = "items/" + var9 + "/model.cfg";
                     }

                     PlayerItemModel var11 = this.computePlayerItemModel(var10);
                     if (var11 != null) {
                        if (!var11.isUsePlayerSkin()) {
                           String var12 = JsonUtil.getString(var7, "texture");
                           if (var12 == null) {
                              var12 = "items/" + var9 + "/users/" + this.playerName + ".png";
                           }

                           BufferedImage var13 = this.computeBufferedImage(var12);
                           if (var13 == null) {
                              continue;
                           }

                           var11.setBufferedImage(var13);
                           ResourceLocation var14 = new ResourceLocation("optifine.net", var12);
                           var11.setResource(var14);
                        }

                        var4.processPlayerItemModel(var11);
                     }
                  }
               }
            }
         }

         return var4;
      }
   }

   public BufferedImage computeBufferedImage(String var1) {
      String var10000 = PlayerModelHttpClient.getBaseUrl();
      String var2 = var10000 + "/" + var1;

      try {
         byte[] var3 = HttpRequestUtil.computeByteValArray(var2, Minecraft.getMinecraft().getProxy());
         BufferedImage var4 = ImageIO.read(new ByteArrayInputStream(var3));
         return var4;
      } catch (IOException var8) {
         String var10001 = var8.getClass().getName();
         String var5 = var8.getMessage();
         String var6 = var10001;
         Config.warn("Error loading item texture " + var1 + ": " + var6 + ": " + var5);
         return null;
      }
   }

   public PlayerItemModel computePlayerItemModel(String var1) {
      String var10000 = PlayerModelHttpClient.getBaseUrl();
      String var2 = var10000 + "/" + var1;

      try {
         byte[] var3 = HttpRequestUtil.computeByteValArray(var2, Minecraft.getMinecraft().getProxy());
         String var4 = new String(var3, StandardCharsets.US_ASCII);
         JsonParser var5 = new JsonParser();
         JsonObject var6 = (JsonObject)var5.parse(var4);
         PlayerItemModel var7 = ModelJsonParser.getPlayerItemModelForJsonObject(var6);
         return var7;
      } catch (Exception var11) {
         String var10001 = var11.getClass().getName();
         String var8 = var11.getMessage();
         String var9 = var10001;
         Config.warn("Error loading item model " + var1 + ": " + var9 + ": " + var8);
         return null;
      }
   }
}
