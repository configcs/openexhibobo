package client.management;

import dsj.smtc.SmtcLoader;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.other.Spotify;

public class SpotifyMediaSession {
   public boolean isAvailable;
   public boolean isPolling;
   public volatile String title = "";
   public volatile String artist = "";
   public volatile long positionMs;
   public volatile long durationMs;
   public String albumArtHash = "";
   public volatile int albumArtVersion;
   public volatile boolean isPlaying;
   public String lastNotifiedTitle = "";

   public SpotifyMediaSession() {
      try {
         SmtcLoader.getSmtcInfo();
         this.isAvailable = true;
      } catch (Throwable var4) {
         String var3 = var4.getMessage();
         if (var4.getCause() != null && var4.getCause().getMessage() != null) {
            var3 = var4.getCause().getMessage();
         }

         NotificationManager.getInstance().postNotification("SMTC Unavailable", var3 != null ? var3 : "Failed to load SMTC native library.", 5000L, NotificationType.notificationType_2);
      }

   }

   public void startPolling() {
      if (this.isAvailable && !this.isPolling && Spotify.spotifyMediaSession != null) {
         this.isPolling = true;
         (new Thread(this::lambda$onEvent$0, "SMTC Poll Thread")).start();
      }
   }

   public void pollMediaInfo() {
      try {
         String var2 = SmtcLoader.getSmtcInfo();
         String[] var3 = var2.split("\\|", -1);
         if (var3.length >= 4 && !"No media".equals(var3[0])) {
            this.parseTrackInfo(var3[0]);
            this.positionMs = Long.parseLong(var3[1]) * 1000L;
            this.durationMs = Long.parseLong(var3[2]) * 1000L;
            String var4 = var3[3];
            if (!var4.equals(this.albumArtHash)) {
               this.albumArtHash = var4;
               this.albumArtVersion = var4.isEmpty() ? 0 : this.albumArtVersion + 1;
            }

            this.isPlaying = true;
            if (!this.title.equals(this.lastNotifiedTitle)) {
               this.lastNotifiedTitle = this.title;
               String var5 = this.artist.isEmpty() ? this.title : this.title + " by " + this.artist;
               NotificationManager.getInstance().postNotification("Now Playing", var5, 1250L, NotificationType.notificationType_5);
            }
         } else {
            this.title = "";
            this.artist = "";
            this.positionMs = 0L;
            this.durationMs = 0L;
            this.albumArtHash = "";
            this.albumArtVersion = 0;
            this.isPlaying = false;
            this.lastNotifiedTitle = "";
         }
      } catch (Exception var6) {
         System.out.println("SMTC Info Error: " + var6.getMessage());
      }

   }

   public void parseTrackInfo(String var1) {
      if (var1 == null) {
         this.title = "";
         this.artist = "";
      } else {
         int var3 = var1.indexOf(" - ");
         if (var3 > 0 && var3 < var1.length() - 3) {
            this.title = var1.substring(0, var3).trim();
            this.artist = var1.substring(var3 + 3).trim();
         } else {
            this.title = var1.trim();
            this.artist = "";
         }

      }
   }

   public void reset() {
      this.isAvailable = false;
      this.isPolling = false;
      this.title = "";
      this.artist = "";
      this.positionMs = 0L;
      this.durationMs = 0L;
      this.albumArtHash = "";
      this.albumArtVersion = 0;
      this.isPlaying = false;
      this.lastNotifiedTitle = "";
   }

   public boolean isAvailable() {
      return this.isAvailable;
   }

   public boolean isPlaying() {
      return this.isPlaying;
   }

   public String getText() {
      return this.title;
   }

   public String getText_2() {
      return this.artist;
   }

   public long getTime() {
      return this.positionMs;
   }

   public long getTime_2() {
      return this.durationMs;
   }

   public int getAlbumArtVersion() {
      return this.albumArtVersion;
   }

   public synchronized String getText_3() {
      return this.albumArtHash;
   }

   public void lambda$onEvent$0() {
      while(true) {
         if (this.isAvailable && Client.getModuleManager().isClass(Spotify.class) && Spotify.spotifyMediaSession != null) {
            synchronized(SpotifyMediaSession.class) {
               this.pollMediaInfo();
            }

            try {
               Thread.sleep(450L);
               continue;
            } catch (InterruptedException var4) {
            }
         }

         this.isAvailable = false;
         this.isPolling = false;
         return;
      }
   }
}
