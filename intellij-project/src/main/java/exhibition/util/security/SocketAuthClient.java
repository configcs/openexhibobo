package exhibition.util.security;

import client.management.OnlineUser;
import client.security.AuthResponse;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource.PSpecified;

public class SocketAuthClient {
   public static final String HOST = "103.97.200.103";
   public static final int PORT = 28452;
   public static final int TIMEOUT_MS = 10000;
   public Socket socket;
   public BufferedReader reader;
   public PrintWriter writer;
   public Gson gson = new Gson();
   public PublicKey serverPublicKey;

   public boolean connect() {
      try {
         this.socket = new Socket("103.97.200.103", 28452);
         this.socket.setSoTimeout(10000);
         this.reader = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
         this.writer = new PrintWriter(new OutputStreamWriter(this.socket.getOutputStream()), true);
         return true;
      } catch (Exception var2) {
         var2.printStackTrace();
         return false;
      }
   }

   public boolean fetchServerPublicKey() {
      try {
         JsonObject var1 = new JsonObject();
         var1.addProperty("type", "GET_PUBLIC_KEY");
         this.writer.println(this.gson.toJson(var1));
         this.writer.flush();
         String var2 = this.reader.readLine();
         if (var2 != null && !var2.isEmpty()) {
            JsonObject var3 = (JsonObject)this.gson.fromJson(var2, JsonObject.class);
            if (var3 != null && var3.has("code")) {
               String var4 = var3.get("code").getAsString();
               if (!"PUBLIC_KEY".equals(var4)) {
                  AuthLogger.errorAuth("RSA: unexpected response code: " + var4);
                  return false;
               } else if (var3.has("data") && var3.get("data").isJsonObject()) {
                  JsonObject var5 = var3.getAsJsonObject("data");
                  if (!var5.has("publicKey")) {
                     AuthLogger.errorAuth("RSA: missing publicKey field");
                     return false;
                  } else {
                     String var6 = var5.get("publicKey").getAsString();
                     this.serverPublicKey = this.parsePublicKey(var6);
                     return true;
                  }
               } else {
                  AuthLogger.errorAuth("RSA: missing data in public key response");
                  return false;
               }
            } else {
               AuthLogger.errorAuth("RSA: malformed public key response");
               return false;
            }
         } else {
            AuthLogger.errorAuth("RSA: no public key response");
            return false;
         }
      } catch (Exception var7) {
         AuthLogger.errorAuth("RSA: fetch public key failed: " + var7.getMessage());
         var7.printStackTrace();
         return false;
      }
   }

   public PublicKey parsePublicKey(String var1) throws Exception {
      String var2 = var1.replaceAll("\\s", "");
      byte[] var3 = Base64.getDecoder().decode(var2);
      X509EncodedKeySpec var4 = new X509EncodedKeySpec(var3);
      KeyFactory var5 = KeyFactory.getInstance("RSA");
      return var5.generatePublic(var4);
   }

   public String rsaEncrypt(String var1) throws Exception {
      if (this.serverPublicKey == null) {
         throw new Exception("Server public key not loaded");
      } else {
         try {
            Cipher var2 = Cipher.getInstance("RSA/ECB/OAEPPadding");
            MGF1ParameterSpec var3 = new MGF1ParameterSpec("SHA-256");
            OAEPParameterSpec var4 = new OAEPParameterSpec("SHA-256", "MGF1", var3, PSpecified.DEFAULT);
            var2.init(1, this.serverPublicKey, var4);
            byte[] var5 = var2.doFinal(var1.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(var5);
         } catch (Exception var6) {
            AuthLogger.errorAuth("RSA encryption failed: " + var6.getMessage());
            var6.printStackTrace();
            throw var6;
         }
      }
   }

   public AuthResponse login(String var1, String var2) {
      try {
         if ((this.socket == null || this.socket.isClosed()) && !this.connect()) {
            AuthResponse var12 = new AuthResponse();
            var12.code = "ERROR";
            var12.message = "Cannot connect to auth server";
            return var12;
         } else if (this.serverPublicKey == null && !this.fetchServerPublicKey()) {
            AuthResponse var11 = new AuthResponse();
            var11.code = "ERROR";
            var11.message = "Cannot retrieve server public key";
            return var11;
         } else {
            String var3 = this.rsaEncrypt(var1);
            String var13 = this.rsaEncrypt(var2);
            JsonObject var5 = new JsonObject();
            var5.addProperty("type", "LOGIN");
            JsonObject var6 = new JsonObject();
            var6.addProperty("username", var3);
            var6.addProperty("password", var13);
            var5.add("data", var6);
            String var7 = this.gson.toJson(var5);
            this.writer.println(var7);
            this.writer.flush();
            String var8 = this.reader.readLine();
            if (var8 == null) {
               AuthResponse var14 = new AuthResponse();
               var14.code = "ERROR";
               var14.message = "Server no response";
               return var14;
            } else {
               AuthResponse var9 = (AuthResponse)this.gson.fromJson(var8, AuthResponse.class);
               return var9;
            }
         }
      } catch (Exception var10) {
         var10.printStackTrace();
         AuthResponse var4 = new AuthResponse();
         var4.code = "ERROR";
         var4.message = "Communication error: " + var10.getMessage();
         return var4;
      }
   }

   public boolean sendHeartbeat(String var1, String var2) {
      try {
         if ((this.socket == null || this.socket.isClosed()) && !this.connect()) {
            return false;
         } else if (this.serverPublicKey == null && !this.fetchServerPublicKey()) {
            return false;
         } else {
            JsonObject var3 = new JsonObject();
            var3.addProperty("type", "HEARTBEAT");
            JsonObject var4 = new JsonObject();
            var4.addProperty("username", this.rsaEncrypt(var1));
            var4.addProperty("password", this.rsaEncrypt(var2));
            var3.add("data", var4);
            var3.addProperty("timestamp", System.currentTimeMillis());
            this.writer.println(this.gson.toJson(var3));
            this.writer.flush();
            String var5 = this.reader.readLine();
            if (var5 != null) {
               AuthResponse var6 = (AuthResponse)this.gson.fromJson(var5, AuthResponse.class);
               return var6.isSuccess();
            } else {
               return false;
            }
         }
      } catch (Exception var7) {
         var7.printStackTrace();
         return false;
      }
   }

   public String getChangelog() {
      try {
         if ((this.socket == null || this.socket.isClosed()) && !this.connect()) {
            return null;
         } else {
            JsonObject var1 = new JsonObject();
            var1.addProperty("type", "GET_CHANGELOG");
            this.writer.println(this.gson.toJson(var1));
            this.writer.flush();
            String var2 = this.reader.readLine();
            if (var2 == null) {
               return null;
            } else {
               AuthResponse var3 = (AuthResponse)this.gson.fromJson(var2, AuthResponse.class);
               return var3.isSuccess() && var3.jsonObject != null && var3.jsonObject.has("changelog") ? var3.jsonObject.get("changelog").getAsString() : null;
            }
         }
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   public String getAnnouncements() {
      try {
         if ((this.socket == null || this.socket.isClosed()) && !this.connect()) {
            return null;
         } else {
            JsonObject var1 = new JsonObject();
            var1.addProperty("type", "GET_ANNOUNCEMENTS");
            this.writer.println(this.gson.toJson(var1));
            this.writer.flush();
            String var2 = this.reader.readLine();
            if (var2 == null) {
               return null;
            } else {
               AuthResponse var3 = (AuthResponse)this.gson.fromJson(var2, AuthResponse.class);
               return var3.isSuccess() && var3.jsonObject != null && var3.jsonObject.has("announcements") ? var3.jsonObject.get("announcements").getAsString() : null;
            }
         }
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   public static String[] getChangelogStatic() {
      SocketAuthClient var0 = new SocketAuthClient();

      String[] var2;
      try {
         String var1 = var0.getChangelog();
         if (var1 == null || var1.isEmpty()) {
            return new String[]{"Failed to load changelog"};
         }

         var2 = var1.split("\n");
      } catch (Exception var6) {
         var6.printStackTrace();
         return new String[]{"Failed to load changelog"};
      } finally {
         var0.close();
      }

      return var2;
   }

   public static String[] getAnnouncementsStatic() {
      SocketAuthClient var0 = new SocketAuthClient();

      String[] var2;
      try {
         String var1 = var0.getAnnouncements();
         if (var1 == null || var1.isEmpty()) {
            return new String[]{"Failed to load announcements"};
         }

         var2 = var1.split("\n");
      } catch (Exception var6) {
         var6.printStackTrace();
         return new String[]{"Failed to load announcements"};
      } finally {
         var0.close();
      }

      return var2;
   }

   public boolean reportOnline(String var1, String var2, String var3) {
      try {
         if ((this.socket == null || this.socket.isClosed()) && !this.connect()) {
            return false;
         } else if (this.serverPublicKey == null && !this.fetchServerPublicKey()) {
            return false;
         } else {
            JsonObject var4 = new JsonObject();
            var4.addProperty("type", "REPORT_ONLINE");
            JsonObject var5 = new JsonObject();
            var5.addProperty("username", this.rsaEncrypt(var2));
            var5.addProperty("password", this.rsaEncrypt(var3));
            var5.addProperty("playerName", var1);
            var4.add("data", var5);
            this.writer.println(this.gson.toJson(var4));
            this.writer.flush();
            String var6 = this.reader.readLine();
            if (var6 == null) {
               return false;
            } else {
               AuthResponse var7 = (AuthResponse)this.gson.fromJson(var6, AuthResponse.class);
               return var7.isSuccess();
            }
         }
      } catch (Exception var8) {
         var8.printStackTrace();
         return false;
      }
   }

   public OnlineUser[] getOnlineUsers(String var1, String var2) {
      try {
         if ((this.socket == null || this.socket.isClosed()) && !this.connect()) {
            return new OnlineUser[0];
         } else if (this.serverPublicKey == null && !this.fetchServerPublicKey()) {
            return new OnlineUser[0];
         } else {
            JsonObject var4 = new JsonObject();
            var4.addProperty("type", "GET_ONLINE_USERS");
            JsonObject var5 = new JsonObject();
            var5.addProperty("username", this.rsaEncrypt(var1));
            var5.addProperty("password", this.rsaEncrypt(var2));
            var4.add("data", var5);
            this.writer.println(this.gson.toJson(var4));
            this.writer.flush();
            String var6 = this.reader.readLine();
            if (var6 == null) {
               return new OnlineUser[0];
            } else {
               AuthResponse var7 = (AuthResponse)this.gson.fromJson(var6, AuthResponse.class);
               if (var7.isSuccess() && var7.jsonObject != null && var7.jsonObject.has("users")) {
                  JsonArray var8 = var7.jsonObject.getAsJsonArray("users");
                  OnlineUser[] var9 = new OnlineUser[var8.size()];
                  int var10 = 0;
                  if (var10 < var8.size()) {
                     JsonObject var11 = var8.get(var10).getAsJsonObject();
                     String var12 = var11.get("playerName").getAsString();
                     String var13 = var11.get("username").getAsString();
                     String var14 = var11.get("rank").getAsString();
                     var9[var10] = new OnlineUser(var12, var13, var14);
                     ++var10;
                  }

                  return var9;
               } else {
                  return new OnlineUser[0];
               }
            }
         }
      } catch (Exception var15) {
         var15.printStackTrace();
         return new OnlineUser[0];
      }
   }

   public void close() {
      try {
         if (this.reader != null) {
            this.reader.close();
         }

         if (this.writer != null) {
            this.writer.close();
         }

         if (this.socket != null && !this.socket.isClosed()) {
            this.socket.close();
         }
      } catch (Exception var2) {
         var2.printStackTrace();
      }

   }

   public static AuthResponse loginStatic(String var0, String var1) {
      SocketAuthClient var2 = new SocketAuthClient();

      AuthResponse var4;
      try {
         AuthResponse var3 = var2.login(var0, var1);
         var4 = var3;
      } finally {
         var2.close();
      }

      return var4;
   }
}
