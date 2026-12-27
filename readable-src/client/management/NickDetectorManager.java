package client.management;

import client.util.HttpUtil;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import exhibition.management.UUIDResolver;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.security.Connection;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class NickDetectorManager {
   public static NickDetectorManager INSTANCE = new NickDetectorManager();
   public boolean isResolving;
   public Gson gson = new Gson();
   public HashMap hashMap = new HashMap();
   public HashMap hashMap_2 = new HashMap();
   public HashMap hashMap_3 = new HashMap();
   public final HashMap hashMap_4 = new HashMap();
   public final HashMap hashMap_5 = new HashMap();
   public boolean isRateLimitNotified;

   public boolean isNickname(String var1) {
      if (!this.hashMap_3.containsKey(var1)) {
         return false;
      } else {
         return !this.hashMap.containsKey(var1);
      }
   }

   public boolean isUUID(UUID var1) {
      String var3 = null;

      for(Map.Entry var5 : client.util.DecompilerRuntime.<Map.Entry>asIterable((new HashMap(this.hashMap_3)).entrySet())) {
         if (((UUID)var5.getValue()).equals(var1)) {
            var3 = (String)var5.getKey();
         }
      }

      if (var3 == null) {
         return false;
      } else if (!this.hashMap.containsKey(var3)) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isGameProfile(GameProfile var1) {
      PropertyMap var3 = var1.getProperties();
      if (var3.containsKey("textures")) {
         for(Property var6 : var3.get("textures")) {
            String var7 = new String(Base64.getDecoder().decode(var6.getValue()));
            JsonObject var8 = (JsonObject)JsonParser.parseString(var7);
            long var9 = var8.get("timestamp").getAsLong();
            String var11 = var8.get("profileName").getAsString();
            if (!var6.hasSignature() || var9 < System.currentTimeMillis() - 1209600000L) {
               return false;
            }

            if (!var11.equalsIgnoreCase(var1.getName())) {
               this.hashMap_2.put(var1.getName(), var11);
               return false;
            }
         }
      }

      return true;
   }

   public void processHashMap(HashMap var1) {
      try {
         Iterator var3 = this.hashMap.entrySet().iterator();
         if (var3.hasNext()) {
            Map.Entry var4 = (Map.Entry)var3.next();
            if ((Long)var4.getValue() + 1800000L < System.currentTimeMillis()) {
               this.hashMap_3.remove(var4.getKey());
               var3.remove();
            }
         }

         Iterator var9 = this.hashMap_4.entrySet().iterator();
         if (var9.hasNext()) {
            Map.Entry var5 = (Map.Entry)var9.next();
            if ((Long)var5.getValue() + 600000L < System.currentTimeMillis()) {
               var9.remove();
            }
         }

         Iterator var10 = this.hashMap_5.entrySet().iterator();
         if (var10.hasNext()) {
            Map.Entry var6 = (Map.Entry)var10.next();
            if ((Long)var6.getValue() + 60000L < System.currentTimeMillis()) {
               var10.remove();
            }
         }
      } catch (Exception var7) {
         var7.printStackTrace();
      }

      if (this.hashMap_4.size() < 600) {
         if (this.isRateLimitNotified && this.hashMap_4.size() < 550) {
            this.isRateLimitNotified = false;
            NotificationManager.getInstance().postNotification("Nick Detector", "No longer rate limited. Checking again.", 1500L, NotificationType.notificationType_4);
         }

         if (this.isRateLimitNotified) {
            return;
         }

         UUIDResolver var8 = new UUIDResolver(this, var1);
         var8.start();
      }

      if (!this.isRateLimitNotified) {
         this.isRateLimitNotified = true;
         NotificationManager.getInstance().postNotification("Nick Detector", "Rate limit reached. Waiting for requests to expire.", 2500L, NotificationType.notificationType);
      }

   }

   public void processHashMap_2(HashMap var1) {
      try {
         Connection var3 = new Connection("https://api.mojang.com/profiles/minecraft");
         var3.computeConnection_3("application/json");
         JsonArray var4 = new JsonArray();

         for(Map.Entry var6 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entrySet())) {
            var4.add((String)var6.getKey());
         }

         var3.computeConnection_4(this.gson.toJson(var4));
         HttpUtil.processConnection_2(var3);
         JsonArray var13 = JsonParser.parseString(var3.getText_3()).getAsJsonArray();
         long var14 = System.currentTimeMillis();

         for(JsonElement var9 : var13) {
            JsonObject var10 = (JsonObject)var9;
            String var11 = var10.get("name").getAsString();
            this.hashMap.put(var11, var14);
         }

         this.hashMap_4.put(var1.toString().hashCode(), var14);

         for(Map.Entry var16 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entrySet())) {
            if (!this.hashMap.containsKey(var16.getKey()) && !this.hashMap_3.containsKey(var16.getKey())) {
               NotificationManager.getInstance().postNotification("Nick Detector", (String)var16.getKey() + " is not a real player name!", 2500L, NotificationType.notificationType);
            }

            this.hashMap_3.put((String)var16.getKey(), (UUID)var16.getValue());
         }
      } catch (Exception var12) {
      }

   }
}
