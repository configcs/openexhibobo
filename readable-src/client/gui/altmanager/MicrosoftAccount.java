package client.gui.altmanager;

import client.gui.screen.MicrosoftLoginCallback;
import client.management.NotificationType;
import client.security.AuthenticationException;
import client.security.MicrosoftOAuthConfig;
import client.security.MicrosoftOAuthServer;
import client.util.GsonHelpers;
import client.util.HttpConnectionReader;
import client.util.SessionData;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.security.Connector;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import net.minecraft.client.Minecraft;

public class MicrosoftAccount extends AbstractAltAccount {
   public String username = "";
   public String uuid = "";
   public String accessToken = "";
   public String refreshToken = "";
   public MicrosoftOAuthConfig microsoftOAuthConfig;
   public static final String OAUTH_AUTHORIZE_URL = "https://login.live.com/oauth20_authorize.srf?client_id=<client_id>&redirect_uri=<redirect_uri>&response_type=code&display=touch&scope=<scope>&prompt=select_account";
   public static final String OAUTH_TOKEN_URL = "https://login.live.com/oauth20_token.srf";
   public static final String XBOX_AUTH_URL = "https://user.auth.xboxlive.com/user/authenticate";
   public static final String XSTS_AUTH_URL = "https://xsts.auth.xboxlive.com/xsts/authorize";
   public static final String MINECRAFT_LOGIN_URL = "https://api.minecraftservices.com/authentication/login_with_xbox";
   public static final String MINECRAFT_PROFILE_URL = "https://api.minecraftservices.com/minecraft/profile";
   public static final String AUTH_CODE_BODY_PREFIX = "client_id=<client_id>&redirect_uri=<redirect_uri>&grant_type=authorization_code&code=";
   public static final String REFRESH_TOKEN_BODY_PREFIX = "client_id=<client_id>&scope=<scope>&grant_type=refresh_token&redirect_uri=<redirect_uri>&refresh_token=";
   public static final String XBOX_AUTH_PAYLOAD = "{\"Properties\":{\"AuthMethod\":\"RPS\",\"SiteName\":\"user.auth.xboxlive.com\",\"RpsTicket\":\"<rps_ticket>\"},\"RelyingParty\":\"http://auth.xboxlive.com\",\"TokenType\":\"JWT\"}";
   public static final String XSTS_AUTH_PAYLOAD = "{\"Properties\":{\"SandboxId\":\"RETAIL\",\"UserTokens\":[\"<xbl_token>\"]},\"RelyingParty\":\"rp://api.minecraftservices.com/\",\"TokenType\":\"JWT\"}";
   public static final String MINECRAFT_LOGIN_PAYLOAD = "{\"identityToken\":\"XBL3.0 x=<userhash>;<xsts_token>\"}";

   public String getText_4() {
      return this.refreshToken;
   }

   public MicrosoftAccount() {
      super("Microsoft");
      this.microsoftOAuthConfig = MicrosoftOAuthConfig.INSTANCE;
   }

   public String getText() {
      return this.username;
   }

   public void setUsername(String var1) {
      this.username = var1;
      this.loadHeadResource(var1);
   }

   public SessionData getSessionData() {
      if (this.uuid.isEmpty() || this.accessToken.isEmpty()) {
         try {
            this.refreshSession();
         } catch (Exception var2) {
            var2.printStackTrace();
         }
      }

      return new SessionData(this.username, this.uuid, this.accessToken, "mojang");
   }

   public void refreshSession() throws AuthenticationException, IOException {
      HashMap var2 = new HashMap();
      var2.put("Content-Type", "application/json");
      var2.put("Accept", "application/json");
      JsonObject var3 = (new JsonParser()).parse(HttpConnectionReader.computeInputStreamReader(Connector.computeHttpURLConnection("https://login.live.com/oauth20_token.srf", "POST", applyOAuthConfig(this.microsoftOAuthConfig, "client_id=<client_id>&scope=<scope>&grant_type=refresh_token&redirect_uri=<redirect_uri>&refresh_token=") + this.refreshToken, Collections.singletonMap("Content-Type", "application/x-www-form-urlencoded")))).getAsJsonObject();
      String var4 = GsonHelpers.getString(var3, "access_token");
      if (var4 == null) {
         throw new AuthenticationException("Microsoft access token is null");
      } else {
         this.refreshToken = GsonHelpers.getString(var3, "refresh_token");
         if (this.refreshToken == null) {
            throw new AuthenticationException("Microsoft new refresh token is null");
         } else {
            JsonObject var5 = (new JsonParser()).parse(HttpConnectionReader.computeInputStreamReader(Connector.computeHttpURLConnection("https://user.auth.xboxlive.com/user/authenticate", "POST", "{\"Properties\":{\"AuthMethod\":\"RPS\",\"SiteName\":\"user.auth.xboxlive.com\",\"RpsTicket\":\"<rps_ticket>\"},\"RelyingParty\":\"http://auth.xboxlive.com\",\"TokenType\":\"JWT\"}".replace("<rps_ticket>", this.microsoftOAuthConfig.rpsTicketTemplate.replace("<access_token>", var4)), var2))).getAsJsonObject();
            String var6 = GsonHelpers.getString(var5, "Token");
            if (var6 == null) {
               throw new AuthenticationException("Microsoft XBL token is null");
            } else {
               String var7 = GsonHelpers.getString(GsonHelpers.computeJsonArray(GsonHelpers.computeJsonObject(var5, "DisplayClaims"), "xui").get(0).getAsJsonObject(), "uhs");
               if (var7 == null) {
                  throw new AuthenticationException("Microsoft XBL userhash is null");
               } else {
                  JsonObject var8 = (new JsonParser()).parse(HttpConnectionReader.computeInputStreamReader(Connector.computeHttpURLConnection("https://xsts.auth.xboxlive.com/xsts/authorize", "POST", "{\"Properties\":{\"SandboxId\":\"RETAIL\",\"UserTokens\":[\"<xbl_token>\"]},\"RelyingParty\":\"rp://api.minecraftservices.com/\",\"TokenType\":\"JWT\"}".replace("<xbl_token>", var6), var2))).getAsJsonObject();
                  String var9 = GsonHelpers.getString(var8, "Token");
                  if (var9 == null) {
                     throw new AuthenticationException("Microsoft XSTS token is null");
                  } else {
                     JsonObject var10 = (new JsonParser()).parse(HttpConnectionReader.computeInputStreamReader(Connector.computeHttpURLConnection("https://api.minecraftservices.com/authentication/login_with_xbox", "POST", "{\"identityToken\":\"XBL3.0 x=<userhash>;<xsts_token>\"}".replace("<userhash>", var7).replace("<xsts_token>", var9), var2))).getAsJsonObject();
                     this.accessToken = GsonHelpers.getString(var10, "access_token");
                     if (this.accessToken == null) {
                        throw new AuthenticationException("Minecraft access token is null");
                     } else {
                        JsonObject var11 = (new JsonParser()).parse(HttpConnectionReader.computeInputStreamReader(Connector.computeHttpURLConnection("https://api.minecraftservices.com/minecraft/profile", "GET", "", Collections.singletonMap("Authorization", "Bearer " + this.accessToken)))).getAsJsonObject();
                        this.setUsername(GsonHelpers.getString(var11, "name"));
                        this.uuid = GsonHelpers.getString(var11, "id");
                        if (this.username == null || this.uuid == null) {
                           JsonObject var12 = (new JsonParser()).parse(HttpConnectionReader.computeInputStreamReader(Connector.computeHttpURLConnection("https://api.minecraftservices.com/entitlements/mcstore", "GET", "", Collections.singletonMap("Authorization", "Bearer " + this.accessToken)))).getAsJsonObject();
                           if (var12.has("items")) {
                              AtomicBoolean var13 = new AtomicBoolean(false);
                              JsonArray var14 = var12.getAsJsonArray("items");
                              var14.forEach((java.lang.Object p0) -> MicrosoftAccount.lambda$update$0((java.util.concurrent.atomic.AtomicBoolean)null, ((com.google.gson.JsonElement) p0)));
                              if (!var13.get()) {
                                 throw new AuthenticationException("This Microsoft account dont have minecraft.");
                              }
                           }

                           try {
                              JFrame var20 = new JFrame();
                              var20.setAlwaysOnTop(true);
                              String var22 = JOptionPane.showInputDialog(var20, "No minecraft profile found, please set a new name.");
                              if (var22 == null) {
                                 throw new AuthenticationException("Minecraft name is null");
                              }

                              var20.dispose();
                              String var15 = "https://api.minecraftservices.com/minecraft/profile/name/" + var22;
                              HashMap var16 = new HashMap();
                              var16.put("Accept", "*/*");
                              var16.put("Authorization", "Bearer " + this.accessToken);
                              var16.put("User-Agent", "MojangSharp/0.1");
                              var16.put("Content-Type", "application/json");
                              HttpResponse var17 = ((HttpRequest)HttpRequest.put(var15).headerMap(var16, true)).execute();
                              if (var17.getStatus() != 200 && var17.getStatus() != 204) {
                                 String var18 = "Unknown";
                                 switch (var17.getStatus()) {
                                    case 400 -> var18 = "Name is invaild";
                                    case 401 -> var18 = "Unauthorized";
                                    case 403 -> var18 = "Name is unlivable";
                                    case 429 -> var18 = "Too many requests";
                                    case 500 -> var18 = "Mojang API lags";
                                 }

                                 NotificationManager.getInstance().postNotification("Oops", "Failed to change name due to " + var18, 2000L, NotificationType.notificationType_2);
                                 Minecraft.logger.error(var17);
                              } else {
                                 NotificationManager.getInstance().postNotification("Success", "Name Change Success!", 2000L, NotificationType.notificationType_4);
                              }
                           } catch (Exception var19) {
                              NotificationManager.getInstance().postNotification("Oops", "Failed to change name", 2000L, NotificationType.notificationType_2);
                              var19.printStackTrace();
                           }

                           JsonObject var21 = (new JsonParser()).parse(HttpConnectionReader.computeInputStreamReader(Connector.computeHttpURLConnection("https://api.minecraftservices.com/authentication/login_with_xbox", "POST", "{\"identityToken\":\"XBL3.0 x=<userhash>;<xsts_token>\"}".replace("<userhash>", var7).replace("<xsts_token>", var9), var2))).getAsJsonObject();
                           this.accessToken = GsonHelpers.getString(var10, "access_token");
                           if (this.accessToken == null) {
                              throw new AuthenticationException("Minecraft access token is null");
                           }

                           (new JsonParser()).parse(HttpConnectionReader.computeInputStreamReader(Connector.computeHttpURLConnection("https://api.minecraftservices.com/minecraft/profile", "GET", "", Collections.singletonMap("Authorization", "Bearer " + this.accessToken)))).getAsJsonObject();
                           this.setUsername(GsonHelpers.getString(var11, "name"));
                           this.uuid = GsonHelpers.getString(var11, "id");
                        }

                     }
                  }
               }
            }
         }
      }
   }

   public void serialize(Map var1) {
      var1.put("name", this.getText());
      var1.put("refreshToken", this.refreshToken);
      var1.put("authMethod", (String)((Map.Entry)MicrosoftOAuthConfig.CONFIG_BY_AUTH_METHOD.entrySet().stream().filter((java.lang.Object p0) -> this.lambda$toRawYML$1(((java.util.Map.Entry) p0))).findFirst().orElse((Object)null)).getKey());
   }

   public void deserialize(Map var1) {
      this.setUsername((String)var1.get("name"));
      this.refreshToken = (String)var1.get("refreshToken");
      this.microsoftOAuthConfig = (MicrosoftOAuthConfig)MicrosoftOAuthConfig.CONFIG_BY_AUTH_METHOD.get(var1.get("authMethod"));
   }

   public static MicrosoftAccount computeMicrosoftAccount(String var0, MicrosoftOAuthConfig var1) throws AuthenticationException, IOException {
      JsonObject var2 = (new JsonParser()).parse(new InputStreamReader(Connector.computeHttpURLConnection("https://login.live.com/oauth20_token.srf", "POST", applyOAuthConfig(var1, "client_id=<client_id>&redirect_uri=<redirect_uri>&grant_type=authorization_code&code=") + var0, Collections.singletonMap("Content-Type", "application/x-www-form-urlencoded")).getInputStream(), StandardCharsets.UTF_8)).getAsJsonObject();
      if (var2.has("refresh_token")) {
         MicrosoftAccount var3 = new MicrosoftAccount();
         var3.refreshToken = var2.get("refresh_token").getAsString();
         var3.microsoftOAuthConfig = var1;
         var3.refreshSession();
         return var3;
      } else {
         throw new AuthenticationException("Failed to get refresh token");
      }
   }

   public static MicrosoftAccount computeMicrosoftAccount_2(String var0, MicrosoftOAuthConfig var1) throws AuthenticationException, IOException {
      MicrosoftAccount var2 = new MicrosoftAccount();
      var2.refreshToken = var0;
      var2.microsoftOAuthConfig = var1;
      var2.refreshSession();
      return var2;
   }

   public static String extractArgument(String var0, String var1) throws AuthenticationException {
      if (var0.contains(var1)) {
         String var2 = var0.substring(var0.indexOf(var1 + ":'") + var1.length() + 2);
         return var2.substring(0, var2.indexOf("',"));
      } else {
         throw new AuthenticationException("Failed to find argument in response " + var1);
      }
   }

   public static MicrosoftAccount computeMicrosoftAccount(String var0, String var1, MicrosoftOAuthConfig var2) throws AuthenticationException, IOException {
      HttpURLConnection var4 = Connector.computeHttpURLConnection(applyOAuthConfig(var2, "https://login.live.com/oauth20_authorize.srf?client_id=<client_id>&redirect_uri=<redirect_uri>&response_type=code&display=touch&scope=<scope>&prompt=select_account"), "GET");
      String var5 = HttpConnectionReader.readResponse(var4);
      Object var6 = (List)var4.getHeaderFields().get("Set-Cookie");
      if (var6 == null) {
         var6 = new ArrayList();
      }

      String var7 = String.join(";", (Iterable)var6);
      String var8 = extractArgument(var5, "urlPost");
      String var9 = extractArgument(var5, "sFTTag");
      String var10 = var9.substring(var9.indexOf("value=\"") + 7, var9.length() - 3);
      var4.disconnect();
      HashMap var11 = new HashMap();
      var11.put("Cookie", var7);
      var11.put("Content-Type", "application/x-www-form-urlencoded");
      HttpURLConnection var12 = Connector.computeHttpURLConnection(var8, "POST", "login=" + var0 + "&loginfmt=" + var0 + "&passwd=" + var1 + "&PPFT=" + var10, var11);
      HttpConnectionReader.readResponse(var12);
      String var13 = var12.getURL().toString();
      if (!var13.contains("code=")) {
         throw new AuthenticationException("Failed to get auth code from response");
      } else {
         String var15 = var13.substring(var13.indexOf("code=") + 5);
         String var14 = var15.substring(0, var15.indexOf("&"));
         var12.disconnect();
         return computeMicrosoftAccount(var14, var2);
      }
   }

   public static MicrosoftOAuthServer computeMicrosoftOAuthServer(MicrosoftLoginCallback var0, MicrosoftOAuthConfig var1) throws IOException, URISyntaxException {
      MicrosoftOAuthServer var2 = new MicrosoftOAuthServer(var0, var1);
      var2.start();
      return var2;
   }

   public static String applyOAuthConfig(MicrosoftOAuthConfig var0, String var1) {
      return var1.replace("<client_id>", var0.clientId).replace("<redirect_uri>", var0.redirectUri).replace("<scope>", var0.scope);
   }

   public boolean lambda$toRawYML$1(Map.Entry var1) {
      return var1.getValue() == this.microsoftOAuthConfig;
   }

   public static void lambda$update$0(AtomicBoolean var0, JsonElement var1) {
      if (var1.getAsJsonObject().has("name") && (var1.getAsJsonObject().get("name").getAsString().equals("product_minecraft") || var1.getAsJsonObject().get("name").getAsString().equals("game_minecraft"))) {
         var0.set(true);
      }

   }
}
