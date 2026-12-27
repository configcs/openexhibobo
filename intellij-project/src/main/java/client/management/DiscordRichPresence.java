package client.management;

import club.minnced.discord.rpc.DiscordEventHandlers;
import club.minnced.discord.rpc.DiscordRPC;
import club.minnced.discord.rpc.DiscordUser;
import exhibition.Client;

public final class DiscordRichPresence {
   public final club.minnced.discord.rpc.DiscordRichPresence discordRichPresence = new club.minnced.discord.rpc.DiscordRichPresence();
   public final DiscordEventHandlers discordEventHandlers = new DiscordEventHandlers();
   public long startTime;

   boolean start() {
      DiscordRPC var2 = DiscordRPC.INSTANCE;
      String var3 = "1515336079438385152";
      this.discordEventHandlers.ready = DiscordRichPresence::lambda$start$0;
      var2.Discord_Initialize(var3, this.discordEventHandlers, true, "");
      this.startTime = System.currentTimeMillis();
      this.discordRichPresence.startTimestamp = System.currentTimeMillis() / 1000L;
      this.discordRichPresence.state = "In GameMenu";
      this.discordRichPresence.details = "Testing RPC";
      var2.Discord_UpdatePresence(this.discordRichPresence);
      Thread var4 = new Thread(() -> DiscordRichPresence.lambda$start$1((club.minnced.discord.rpc.DiscordRPC)null), "RPC-Callback-Handler");
      var4.setDaemon(true);
      var4.start();
      return true;
   }

   void updatePresence(String var1, String var2) {
      this.discordRichPresence.startTimestamp = Client.sessionStartTime != -1L ? Client.sessionStartTime : this.startTime;
      this.discordRichPresence.state = var1;
      this.discordRichPresence.details = var2;
      DiscordRPC.INSTANCE.Discord_UpdatePresence(this.discordRichPresence);
   }

   public static void lambda$start$1(DiscordRPC var0) {
      while(!Thread.currentThread().isInterrupted()) {
         var0.Discord_RunCallbacks();

         try {
            Thread.sleep(1000L);
         } catch (InterruptedException var3) {
            Thread.currentThread().interrupt();
         }
      }

   }

   public static void lambda$start$0(DiscordUser var0) {
      System.out.println("Ready!");
   }
}
