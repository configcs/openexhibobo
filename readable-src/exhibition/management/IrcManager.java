package exhibition.management;

import client.management.IrcMessage;
import client.management.IrcMusicPlayer;
import client.network.IrcEventListener;
import client.network.IrcWebSocketClient;
import exhibition.Client;
import exhibition.util.security.AuthLogger;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class IrcManager implements IrcEventListener {
   public static final int MAX_QUEUED_MESSAGES = 32;
   public static final long HEARTBEAT_TIMEOUT_MS = 120000L;
   public static final long HEARTBEAT_INTERVAL_SECONDS = 60L;
   public static final long RECONNECT_BASE_DELAY_MS = 3000L;
   public static final long RECONNECT_MAX_DELAY_MS = 60000L;
   public static final long RECONNECT_COOLDOWN_MS = 45000L;
   public static IrcManager INSTANCE;
   public IrcWebSocketClient ircWebSocketClient;
   public String username;
   public String password;
   public volatile boolean connected = false;
   public volatile boolean disabled = false;
   public final ConcurrentLinkedQueue concurrentLinkedQueue = new ConcurrentLinkedQueue();
   public final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
   public final AtomicInteger counter = new AtomicInteger(0);
   public volatile long lastReconnectAttempt = 0L;
   public volatile long lastActivityTime = 0L;
   public ScheduledExecutorService scheduledExecutorService;
   public static final Long[] longValArray = new Long[]{60000L, 60L, 3000L, null, null, null, null, null, 120000L, 45000L, null, null};

   public IrcManager() {
   }

   public static IrcManager getIrcManager() {
      if (INSTANCE == null) {
         INSTANCE = new IrcManager();
      }

      return INSTANCE;
   }

   public void ensureScheduler() {
      if (this.scheduledExecutorService == null || this.scheduledExecutorService.isShutdown()) {
         this.scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(IrcManager::lambda$ensureScheduler$0);
         this.scheduledExecutorService.scheduleAtFixedRate(this::performHealthCheck, 60L, 60L, TimeUnit.SECONDS);
      }

   }

   public void login(String var1, String var2) {
      if (Client.offlineMode) {
         AuthLogger.errorIrc("IRC unavailable in offline login mode");
      } else if (var1 != null && !var1.isEmpty() && var2 != null && !var2.isEmpty()) {
         this.username = var1;
         this.password = var2;
         this.disabled = false;
         this.ensureScheduler();
         this.connect(true);
      } else {
         AuthLogger.errorIrc("Invalid credentials");
      }
   }

   public void connect(boolean var1) {
      if (!this.disabled) {
         String var3 = this.getEffectiveUsername();
         String var4 = this.getEffectivePassword();
         if (var3 != null && var4 != null) {
            this.closeWebSocket();

            try {
               this.ircWebSocketClient = new IrcWebSocketClient();
               this.ircWebSocketClient.setIrcConnectionCallback(this::lambda$connectInternal$1);
               this.ircWebSocketClient.setRunnable(this::lambda$connectInternal$2);
               if (this.ircWebSocketClient.connect()) {
                  if (this.ircWebSocketClient.authenticate(var3, var4)) {
                     this.ircWebSocketClient.processIrcEventListener(this);
                     this.connected = true;
                     this.counter.set(0);
                     this.atomicBoolean.set(false);
                     this.lastActivityTime = System.currentTimeMillis();
                     this.username = var3;
                     this.password = var4;
                     if (var1) {
                        this.printChatMessage("§a[IRC] Connected successfully", EnumChatFormatting.GREEN);
                     }

                     AuthLogger.debugIrc("Connected and authenticated");
                     this.flushQueue();
                     OnlineUsersManager.getInstance().sync();
                  } else {
                     AuthLogger.errorIrc("Authentication failed");
                     this.ircWebSocketClient.disconnect();
                     this.ircWebSocketClient = null;
                     this.scheduleReconnect("auth failed", false);
                  }
               } else {
                  AuthLogger.errorIrc("Failed to connect to WebSocket server");
                  this.ircWebSocketClient = null;
                  this.scheduleReconnect("connect failed", false);
               }
            } catch (Exception var6) {
               AuthLogger.errorIrc("Initialization failed: " + var6.getMessage());
               this.ircWebSocketClient = null;
               this.scheduleReconnect("init exception", false);
            }

         } else {
            AuthLogger.errorIrc("No credentials for connection");
         }
      }
   }

   public String getEffectiveUsername() {
      return this.username != null && !this.username.isEmpty() ? this.username : Client.accountUsername;
   }

   public String getEffectivePassword() {
      return this.password != null && !this.password.isEmpty() ? this.password : Client.accountPassword;
   }

   public boolean sendMessage(String var1) {
      if (this.disabled) {
         this.printChatMessage("§c[IRC] Disconnected by user", EnumChatFormatting.RED);
         return false;
      } else if (var1 != null && !var1.trim().isEmpty()) {
         String var2 = this.getEffectiveUsername();
         String var3 = this.getEffectivePassword();
         if (var2 != null && var3 != null) {
            Minecraft var4 = Minecraft.getMinecraft();
            String var5 = "Unknown";
            if (var4 != null && var4.thePlayer != null) {
               var5 = var4.thePlayer.getName();
            }

            if (this.ircWebSocketClient != null && this.ircWebSocketClient.isConnected()) {
               boolean var6 = this.ircWebSocketClient.sendIrcMessage(var2, var3, var5, var1);
               if (!var6) {
                  this.enqueueMessage(var1, var5);
                  this.scheduleReconnect("send failed", true);
                  this.printChatMessage("§e[IRC] Send failed, message queued for retry", EnumChatFormatting.YELLOW);
                  return false;
               } else {
                  return true;
               }
            } else {
               this.enqueueMessage(var1, var5);
               if (!this.connected) {
                  this.connected = true;
               }

               this.scheduleReconnect("send while disconnected", true);
               this.printChatMessage("§e[IRC] Offline — message queued, reconnecting...", EnumChatFormatting.YELLOW);
               return true;
            }
         } else {
            this.printChatMessage("§c[IRC] Not logged in", EnumChatFormatting.RED);
            return false;
         }
      } else {
         return false;
      }
   }

   public void enqueueMessage(String var1, String var2) {
      while(this.concurrentLinkedQueue.size() >= 32) {
         this.concurrentLinkedQueue.poll();
      }

      this.concurrentLinkedQueue.offer(new IrcMessage(var1, var2));
   }

   public void flushQueue() {
      if (this.ircWebSocketClient != null && this.ircWebSocketClient.isConnected()) {
         String var2 = this.getEffectiveUsername();
         String var3 = this.getEffectivePassword();
         if (var2 != null && var3 != null) {
            int var4 = 0;

            IrcMessage var5;
            while((var5 = (IrcMessage)this.concurrentLinkedQueue.poll()) != null) {
               if (System.currentTimeMillis() - var5.timestamp <= TimeUnit.MINUTES.toMillis(10L)) {
                  if (!this.ircWebSocketClient.sendIrcMessage(var2, var3, var5.playerName, var5.message)) {
                     this.concurrentLinkedQueue.offer(var5);
                     break;
                  }

                  ++var4;
               }
            }

            if (var4 > 0) {
               this.printChatMessage("§a[IRC] Resent " + var4 + " queued message(s)", EnumChatFormatting.GREEN);
               AuthLogger.debugIrc("Flushed " + var4 + " pending message(s)");
            }

         }
      }
   }

   public void onMessage(String var1, String var2, String var3, String var4) {
      this.lastActivityTime = System.currentTimeMillis();
      if (var4.trim().startsWith(".music ")) {
         this.handleMusicCommand(var4.trim());
      }

      String var5 = this.formatMessage(var1, var2, var3, var4);
      this.printChatMessage(var5, EnumChatFormatting.WHITE);
   }

   public void handleMusicCommand(String var1) {
      try {
         String var2 = var1.substring(7).trim();
         if (!var2.startsWith("http://") && !var2.startsWith("https://")) {
            this.printChatMessage("§c[Music] Invalid URL format", EnumChatFormatting.RED);
            return;
         }

         if (!var2.toLowerCase().endsWith(".mp3") && !var2.toLowerCase().endsWith(".wav")) {
            this.printChatMessage("§c[Music] Only MP3 and WAV files are supported", EnumChatFormatting.RED);
            return;
         }

         this.printChatMessage("§e[Music] Downloading: " + var2, EnumChatFormatting.YELLOW);
         (new Thread(() -> this.lambda$handleMusicCommand$3((java.lang.String)null))).start();
      } catch (Exception var3) {
         this.printChatMessage("§c[Music] Error: " + var3.getMessage(), EnumChatFormatting.RED);
         var3.printStackTrace();
      }

   }

   public void onSuccess() {
      this.lastActivityTime = System.currentTimeMillis();
      OnlineUsersManager.getInstance().sync();
   }

   public void onError(String var1) {
      AuthLogger.errorIrc("Error: " + var1);
      String var2 = var1.toLowerCase();
      if (var2.contains("password") || var2.contains("banned") || var2.contains("not found")) {
         this.printChatMessage("§c[IRC] Auth error: " + var1, EnumChatFormatting.RED);
      }
   }

   public void scheduleReconnect(String var1, boolean var2) {
      if (!this.disabled) {
         if (this.getEffectiveUsername() != null && this.getEffectivePassword() != null) {
            long var3 = System.currentTimeMillis();
            if (var3 - this.lastReconnectAttempt < 45000L) {
               AuthLogger.debugIrc("Reconnect skipped (cooldown): " + var1);
            } else if (this.atomicBoolean.compareAndSet(false, true)) {
               this.lastReconnectAttempt = var3;
               int var5 = this.counter.incrementAndGet();
               long var6 = Math.min(3000L * (1L << Math.min(var5 - 1, 5)), 60000L);
               AuthLogger.debugIrc("Reconnect in " + var6 + "ms (attempt " + var5 + "): " + var1);
               this.ensureScheduler();
               this.scheduledExecutorService.schedule(() -> this.lambda$scheduleReconnect$4(false), var6, TimeUnit.MILLISECONDS);
            }
         } else {
            AuthLogger.errorIrc("Skip reconnect — no credentials (" + var1 + ")");
         }
      }
   }

   public void performHealthCheck() {
      if (!this.disabled && this.connected) {
         if (this.getEffectiveUsername() != null && this.getEffectivePassword() != null) {
            if (this.ircWebSocketClient != null && this.ircWebSocketClient.isConnected()) {
               long var2 = System.currentTimeMillis() - this.lastActivityTime;
               if (var2 < 120000L) {
                  return;
               }

               AuthLogger.debugIrc("Health check: stale (" + var2 + "ms idle)");
            } else {
               AuthLogger.debugIrc("Health check: socket down");
            }

            this.scheduleReconnect("stale connection", false);
         }
      }
   }

   public String formatMessage(String var1, String var2, String var3, String var4) {
      String var6;
      switch (var3.toLowerCase()) {
         case "admin":
            var6 = "§c";
            break;
         case "beta":
            var6 = "§9";
            break;
         case "user":
         default:
            var6 = "§7";
      }

      return String.format("§a[IRC]§f%s§7(%s%s§7)§f: %s", var1, var6, var2, var4);
   }

   public void printChatMessage(String var1, EnumChatFormatting var2) {
      Minecraft var3 = Minecraft.getMinecraft();
      if (var3 != null && var3.thePlayer != null) {
         var3.thePlayer.addChatMessage(new ChatComponentText(var1));
      }

   }

   public void reconnect() {
      this.disabled = false;
      this.counter.set(0);
      this.lastReconnectAttempt = 0L;
      this.printChatMessage("§e[IRC] Reconnecting...", EnumChatFormatting.YELLOW);
      this.scheduleReconnect("manual reconnect", true);
   }

   public void closeWebSocket() {
      if (this.ircWebSocketClient != null) {
         this.ircWebSocketClient.disconnect();
         this.ircWebSocketClient = null;
      }

   }

   public void disconnect() {
      this.disabled = true;
      this.atomicBoolean.set(false);
      this.counter.set(0);
      this.connected = false;
      this.concurrentLinkedQueue.clear();
      this.closeWebSocket();
      if (this.scheduledExecutorService != null) {
         this.scheduledExecutorService.shutdownNow();
         this.scheduledExecutorService = null;
      }

      AuthLogger.debugIrc("Disconnected");
   }

   public boolean isConnected() {
      return this.connected && this.ircWebSocketClient != null && this.ircWebSocketClient.isConnected();
   }

   public String getUsername() {
      return this.getEffectiveUsername();
   }

   public void checkHealth() {
      this.performHealthCheck();
   }

   public int getQueuedCount() {
      return this.concurrentLinkedQueue.size();
   }

   public String getStatus() {
      if (this.disabled) {
         return "§c[IRC] Disabled";
      } else if (!this.connected) {
         return "§c[IRC] Not initialized";
      } else if (this.ircWebSocketClient != null && this.ircWebSocketClient.isConnected()) {
         int var2 = this.concurrentLinkedQueue.size();
         return var2 > 0 ? "§a[IRC] Connected (flushing " + var2 + " queued)" : "§a[IRC] Connected";
      } else {
         int var1 = this.concurrentLinkedQueue.size();
         return this.atomicBoolean.get() ? "§e[IRC] Reconnecting... (queued: " + var1 + ")" : "§c[IRC] Disconnected (queued: " + var1 + ")";
      }
   }

   public void lambda$scheduleReconnect$4(boolean var1) {
      try {
         if (!this.disabled) {
            if (this.ircWebSocketClient != null && this.ircWebSocketClient.isConnected()) {
               this.atomicBoolean.set(false);
               return;
            }

            if (var1) {
               this.printChatMessage("§e[IRC] Reconnecting...", EnumChatFormatting.YELLOW);
            }

            this.connect(false);
            return;
         }
      } finally {
         this.atomicBoolean.set(false);
      }

   }

   public void lambda$handleMusicCommand$3(String var1) {
      try {
         IrcMusicPlayer.playUrl(var1);
      } catch (Exception var3) {
         this.printChatMessage("§c[Music] Failed to play: " + var3.getMessage(), EnumChatFormatting.RED);
         var3.printStackTrace();
      }

   }

   public void lambda$connectInternal$2() {
      this.lastActivityTime = System.currentTimeMillis();
   }

   public void lambda$connectInternal$1(String var1) {
      this.scheduleReconnect("disconnect: " + var1, false);
   }

   public static Thread lambda$ensureScheduler$0(Runnable var0) {
      Thread var1 = new Thread(var0, "IRC-Manager");
      var1.setDaemon(true);
      return var1;
   }
}
