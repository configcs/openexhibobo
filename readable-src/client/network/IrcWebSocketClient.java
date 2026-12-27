package client.network;

import client.management.NotificationType;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.security.AuthLogger;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class IrcWebSocketClient {
   public static final String HOST = "103.97.200.103";
   public static final int PORT = 29381;
   public static final int CONNECT_TIMEOUT_MS = 8000;
   public static final long KEEPALIVE_INTERVAL_MS = 30000L;
   public static final int OPCODE_CONTINUATION = 0;
   public static final int OPCODE_TEXT = 1;
   public static final int OPCODE_CLOSE = 8;
   public static final int OPCODE_PING = 9;
   public static final int OPCODE_PONG = 10;
   public Socket socket;
   public InputStream inputStream;
   public OutputStream outputStream;
   public final Gson gson = new Gson();
   public volatile boolean connected = false;
   public IrcEventListener ircEventListener;
   public IrcConnectionCallback ircConnectionCallback;
   public Runnable runnable;
   public Thread thread;
   public Thread thread_2;
   public final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
   public final Object lock = new Object();
   public static final Integer[] intValArray = new Integer[]{null, 8000, 8, 9, 10, 29381, null};
   public static final Long[] longValArray = new Long[]{null, null, 30000L};

   public void setIrcConnectionCallback(IrcConnectionCallback var1) {
      this.ircConnectionCallback = var1;
   }

   public void setRunnable(Runnable var1) {
      this.runnable = var1;
   }

   public void runCallback() {
      if (this.runnable != null) {
         this.runnable.run();
      }

   }

   public boolean connect() {
      this.atomicBoolean.set(false);

      try {
         this.socket = new Socket();
         this.socket.connect(new InetSocketAddress("103.97.200.103", 29381), 8000);
         this.socket.setTcpNoDelay(true);
         this.socket.setKeepAlive(true);
         this.socket.setSoTimeout(0);
         this.inputStream = this.socket.getInputStream();
         this.outputStream = this.socket.getOutputStream();
         if (this.performHandshake()) {
            this.connected = true;
            this.runCallback();
            this.startKeepalive();
            AuthLogger.debugIrc("[WS]  Connected successfully");
            return true;
         } else {
            this.performRequest();
            return false;
         }
      } catch (Exception var2) {
         AuthLogger.errorIrc("[WS]  Connection failed: " + var2.getMessage());
         this.performRequest();
         return false;
      }
   }

   public boolean performHandshake() throws Exception {
      byte[] var2 = new byte[16];
      (new Random()).nextBytes(var2);
      String var3 = Base64.getEncoder().encodeToString(var2);
      String var4 = "GET / HTTP/1.1\r\nHost: 103.97.200.103:29381\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Key: " + var3 + "\r\nSec-WebSocket-Version: 13\r\n\r\n";
      this.outputStream.write(var4.getBytes(StandardCharsets.US_ASCII));
      this.outputStream.flush();
      ByteArrayOutputStream var5 = new ByteArrayOutputStream();
      byte var6 = 0;

      int var7;
      while((var7 = this.inputStream.read()) != -1) {
         var5.write(var7);
         if (var6 == 0 && var7 == 13) {
            var6 = 1;
         } else if (var6 == 1 && var7 == 10) {
            var6 = 2;
         } else if (var6 == 2 && var7 == 13) {
            var6 = 3;
         } else {
            if (var6 == 3 && var7 == 10) {
               break;
            }

            if (var7 != 13) {
               var6 = 0;
            }
         }
      }

      String var8 = var5.toString(StandardCharsets.US_ASCII.name());
      return var8.contains("101") || var8.contains("Switching Protocols");
   }

   public void startKeepalive() {
      this.thread_2 = new Thread(this::lambda$startKeepalive$0, "IRC-WS-Keepalive");
      this.thread_2.setDaemon(true);
      this.thread_2.start();
   }

   public void sendPing() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("type", "PING");
      this.sendTextFrame(this.gson.toJson(var1));
   }

   public boolean authenticate(String var1, String var2) {
      JsonObject var3 = new JsonObject();
      var3.addProperty("type", "AUTH");
      var3.addProperty("username", var1);
      var3.addProperty("password", var2);
      return this.sendTextFrame(this.gson.toJson(var3));
   }

   public boolean sendIrcMessage(String var1, String var2, String var3, String var4) {
      JsonObject var6 = new JsonObject();
      var6.addProperty("type", "IRC_SEND");
      var6.addProperty("username", var1);
      var6.addProperty("password", var2);
      var6.addProperty("playerName", var3);
      var6.addProperty("message", var4);
      return this.sendTextFrame(this.gson.toJson(var6));
   }

   public boolean sendTextFrame(String var1) {
      synchronized(this.lock) {
         boolean var10000;
         try {
            if (!this.connected || this.socket == null || this.socket.isClosed()) {
               AuthLogger.errorIrc("[WS]  Not connected");
               var10000 = false;
               return var10000;
            }

            byte[] var4 = var1.getBytes(StandardCharsets.UTF_8);
            int var5 = var4.length;
            ByteBuffer var6 = ByteBuffer.allocate(14 + var5);
            var6.put((byte)-127);
            if (var5 < 126) {
               var6.put((byte)(128 | var5));
            } else if (var5 < 65536) {
               var6.put((byte)-2);
               var6.putShort((short)var5);
            } else {
               var6.put((byte)-1);
               var6.putLong((long)var5);
            }

            byte[] var7 = new byte[4];
            (new Random()).nextBytes(var7);
            var6.put(var7);

            for(int var8 = 0; var8 < var5; ++var8) {
               var6.put((byte)(var4[var8] ^ var7[var8 % 4]));
            }

            this.outputStream.write(var6.array(), 0, var6.position());
            this.outputStream.flush();
            this.runCallback();
            var10000 = true;
         } catch (Exception var10) {
            AuthLogger.errorIrc("[WS]  Failed to send message: " + var10.getMessage());
            this.notifyDisconnected("send failed: " + var10.getMessage());
            return false;
         }

         return var10000;
      }
   }

   public void performRequest(byte[] var1) {
      synchronized(this.lock) {
         try {
            if (!this.connected || this.socket == null || this.socket.isClosed()) {
               return;
            }

            int var4 = var1 != null ? var1.length : 0;
            ByteBuffer var5 = ByteBuffer.allocate(14 + var4);
            var5.put((byte)-118);
            if (var4 < 126) {
               var5.put((byte)(128 | var4));
            } else if (var4 < 65536) {
               var5.put((byte)-2);
               var5.putShort((short)var4);
            } else {
               var5.put((byte)-1);
               var5.putLong((long)var4);
            }

            byte[] var6 = new byte[4];
            (new Random()).nextBytes(var6);
            var5.put(var6);

            for(int var7 = 0; var7 < var4; ++var7) {
               var5.put((byte)(var1[var7] ^ var6[var7 % 4]));
            }

            this.outputStream.write(var5.array(), 0, var5.position());
            this.outputStream.flush();
            this.runCallback();
         } catch (Exception var9) {
            this.notifyDisconnected("pong failed: " + var9.getMessage());
         }

      }
   }

   public void processIrcEventListener(IrcEventListener var1) {
      this.ircEventListener = var1;
      this.thread = new Thread(this::lambda$startListening$1, "IRC-WS-Listener");
      this.thread.setDaemon(true);
      this.thread.start();
   }

   public String readFrame() {
      try {
         int var2 = this.inputStream.read();
         int var3 = this.inputStream.read();
         if (var2 != -1 && var3 != -1) {
            int var4 = var2 & 15;
            boolean var5 = (var3 & 128) != 0;
            int var6 = var3 & 127;
            if (var6 == 126) {
               int var7 = this.inputStream.read();
               int var8 = this.inputStream.read();
               if (var7 == -1 || var8 == -1) {
                  return null;
               }

               var6 = var7 << 8 | var8;
            } else if (var6 == 127) {
               for(int var13 = 0; var13 < 8; ++var13) {
                  if (this.inputStream.read() == -1) {
                     return null;
                  }
               }

               return this.readFrame();
            }

            byte[] var12 = null;
            if (var5) {
               var12 = new byte[4];
               int var14 = this.inputStream.read(var12);
               if (var14 != 4) {
                  return null;
               }
            }

            byte[] var15 = new byte[var6];

            int var10;
            for(int var9 = 0; var9 < var6; var9 += var10) {
               var10 = this.inputStream.read(var15, var9, var6 - var9);
               if (var10 == -1) {
                  return null;
               }
            }

            if (var5 && var12 != null) {
               for(int var16 = 0; var16 < var6; ++var16) {
                  var15[var16] ^= var12[var16 % 4];
               }
            }

            if (var4 == 8) {
               if (!this.atomicBoolean.get()) {
                  this.notifyDisconnected("server closed connection");
               }

               return null;
            } else if (var4 == 9) {
               this.performRequest(var15);
               return this.readFrame();
            } else if (var4 == 10) {
               this.runCallback();
               return this.readFrame();
            } else if (var4 != 1 && var4 != 0) {
               return this.readFrame();
            } else {
               return new String(var15, StandardCharsets.UTF_8);
            }
         } else {
            return null;
         }
      } catch (Exception var11) {
         if (!this.atomicBoolean.get()) {
            this.notifyDisconnected("read error: " + var11.getMessage());
         }

         return null;
      }
   }

   public void notifyDisconnected(String var1) {
      if (this.connected) {
         this.connected = false;
         AuthLogger.debugIrc("[WS]  Disconnected: " + var1);
         if (this.ircConnectionCallback != null) {
            this.ircConnectionCallback.onDisconnect(var1);
         }

      }
   }

   public void handleMessage(String var1) {
      try {
         JsonObject var3 = (JsonObject)this.gson.fromJson(var1, JsonObject.class);
         switch (var3.get("type").getAsString()) {
            case "IRC_RECEIVE":
               if (this.ircEventListener != null) {
                  String var17 = var3.has("playerName") ? var3.get("playerName").getAsString() : "Unknown";
                  String var8 = var3.get("username").getAsString();
                  String var9 = var3.get("rank").getAsString();
                  String var10 = var3.get("message").getAsString();
                  if (var9.equalsIgnoreCase("admin") && var10.startsWith("!")) {
                     String[] var11 = var10.split(" ");
                     if (var11.length > 0) {
                        ChatOutput var10000 = ChatOutput.getInstance();
                        String var10001 = var11[0];
                        String var10002 = var11[1];
                        String var10003 = var11[2];
                        String var12 = var11[3];
                        String var13 = var10003;
                        String var14 = var10002;
                        String var15 = var10001;
                        var10000.print("arg1 : " + var15 + " : " + var14 + " : " + var13 + " : " + var12);
                        if (var11[0].equalsIgnoreCase("!sendnoti") && var11[1].equalsIgnoreCase(Client.getAuthenticatedUser().getForumUsername())) {
                           NotificationManager.getInstance().postNotification(var11[2], var11[3], 5000L, NotificationType.notificationType_4);
                        }
                     }
                  } else {
                     this.ircEventListener.onMessage(var17, var8, var9, var10);
                  }
               }
               break;
            case "AUTH_SUCCESS":
               AuthLogger.debugIrc("[WS]  Authentication successful");
               if (this.ircEventListener != null) {
                  this.ircEventListener.onSuccess();
               }
               break;
            case "IRC_SEND_SUCCESS":
               AuthLogger.debugIrc("[WS]  Message sent successfully");
               if (this.ircEventListener != null) {
                  this.ircEventListener.onSuccess();
               }
               break;
            case "PONG":
               this.runCallback();
               break;
            case "ERROR":
               String var7 = var3.get("message").getAsString();
               AuthLogger.errorIrc("[WS]  Error: " + var7);
               if (this.ircEventListener != null) {
                  this.ircEventListener.onError(var7);
               }

               if (var7.toLowerCase().contains("password") || var7.toLowerCase().contains("banned") || var7.toLowerCase().contains("not found")) {
                  this.notifyDisconnected(var7);
               }
         }
      } catch (Exception var16) {
         AuthLogger.errorIrc("[WS]  Failed to handle message: " + var16.getMessage());
      }

   }

   public void disconnect() {
      this.atomicBoolean.set(true);
      this.connected = false;
      if (this.thread_2 != null) {
         this.thread_2.interrupt();
         this.thread_2 = null;
      }

      this.performRequest();
      AuthLogger.debugIrc("[WS]  Disconnected");
   }

   public void performRequest() {
      try {
         if (this.socket != null && !this.socket.isClosed()) {
            this.socket.close();
         }
      } catch (Exception var2) {
      }

      this.socket = null;
      this.inputStream = null;
      this.outputStream = null;
   }

   public boolean isConnected() {
      return this.connected && this.socket != null && !this.socket.isClosed();
   }

   public void lambda$startListening$1() {
      try {
         while(this.connected && this.socket != null && !this.socket.isClosed() && !this.atomicBoolean.get()) {
            String var2 = this.readFrame();
            if (var2 != null) {
               this.runCallback();
               this.handleMessage(var2);
            } else if (!this.atomicBoolean.get() && this.connected) {
               this.notifyDisconnected("connection closed");
               break;
            }
         }
      } catch (Exception var3) {
         if (!this.atomicBoolean.get()) {
            AuthLogger.errorIrc("[WS]  Listener error: " + var3.getMessage());
            this.notifyDisconnected("listener error: " + var3.getMessage());
         }
      }

   }

   public void lambda$startKeepalive$0() {
      while(true) {
         if (this.connected && !this.atomicBoolean.get()) {
            try {
               Thread.sleep(30000L);
               if (this.connected && !this.atomicBoolean.get()) {
                  this.sendPing();
                  continue;
               }
            } catch (InterruptedException var3) {
               Thread.currentThread().interrupt();
            } catch (Exception var4) {
               if (this.connected && !this.atomicBoolean.get()) {
                  this.notifyDisconnected("keepalive failed: " + var4.getMessage());
               }
            }
         }

         return;
      }
   }
}
