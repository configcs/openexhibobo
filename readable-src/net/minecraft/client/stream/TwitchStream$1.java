package net.minecraft.client.stream;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.JsonUtils;
import tv.twitch.AuthToken;

public class TwitchStream$1 extends Thread {
   final Property J;
   final TwitchStream o;

   TwitchStream$1(TwitchStream var1, String var2, Property var3) {
      super(var2);
      this.o = var1;
      this.J = var3;
   }

   public void run() {
      try {
         URL var2 = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(this.J.getValue(), "UTF-8"));
         String var3 = HttpUtil.get(var2);
         JsonObject var4 = JsonUtils.getJsonObject((new JsonParser()).parse(var3), "Response");
         JsonObject var5 = JsonUtils.getJsonObject(var4, "token");
         if (JsonUtils.getBoolean(var5, "valid")) {
            String var6 = JsonUtils.getString(var5, "user_name");
            TwitchStream.LOGGER.debug(TwitchStream.STREAM_MARKER, "Authenticated with twitch; username is {}", new Object[]{var6});
            AuthToken var7 = new AuthToken();
            var7.data = this.J.getValue();
            this.o.broadcastController.setAuthToken(var6, var7);
            this.o.chatController.E(var6);
            this.o.chatController.q(var7);
            Runtime.getRuntime().addShutdownHook(new TwitchStream$1$1(this, "Twitch shutdown hook"));
            this.o.broadcastController.initializeCore();
            this.o.chatController.G();
         } else {
            this.o.authFailureReason = IStream$AuthFailureReason.INVALID_TOKEN;
            TwitchStream.LOGGER.error(TwitchStream.STREAM_MARKER, "Given twitch access token is invalid");
         }
      } catch (IOException var8) {
         this.o.authFailureReason = IStream$AuthFailureReason.ERROR;
         TwitchStream.LOGGER.error(TwitchStream.STREAM_MARKER, "Could not authenticate with twitch", var8);
      }

   }
}
