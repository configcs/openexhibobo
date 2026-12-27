package client.management;

import client.management.spotify.SpotifyPlaybackState;
import exhibition.Client;
import exhibition.management.spotify.SpotifyManager;

public class SpotifyController {
   public static Boolean boolVal;
   public SpotifyManager spotifyManager;
   public static final String SPOTIFY_API_CLASS = "com.wrapper.spotify.SpotifyApi";

   public static boolean isSpotifyApiAvailable() {
      if (Client.isArmLinux()) {
         return false;
      } else {
         if (boolVal == null) {
            boolVal = detectSpotifyApi();
         }

         return boolVal;
      }
   }

   public static boolean detectSpotifyApi() {
      try {
         Class.forName("com.wrapper.spotify.SpotifyApi");
         return true;
      } catch (Throwable var1) {
         return false;
      }
   }

   public SpotifyController() {
      if (isSpotifyApiAvailable()) {
         try {
            this.spotifyManager = new SpotifyManager();
         } catch (Throwable var2) {
            this.spotifyManager = null;
            var2.printStackTrace();
         }

      }
   }

   public boolean isInitialized() {
      return this.spotifyManager != null;
   }

   public void authorize() {
      if (this.spotifyManager != null) {
         this.spotifyManager.startAuthThread();
      }

   }

   public void startPolling() {
      if (this.spotifyManager != null) {
         this.spotifyManager.startPollingThread();
      }

   }

   public void shutdown() {
      if (this.spotifyManager != null) {
         this.spotifyManager.cleanup();
         this.spotifyManager = null;
      }

   }

   public boolean isAuthenticated() {
      return this.spotifyManager != null && this.spotifyManager.isAuthorized();
   }

   public SpotifyPlaybackState getSpotifyPlaybackState() {
      return this.spotifyManager != null ? this.spotifyManager.getSpotifyPlaybackState() : SpotifyPlaybackState.INSTANCE;
   }

   public int getVolume() {
      return this.spotifyManager != null ? this.spotifyManager.getVolume() : 0;
   }

   public void togglePlayPause() {
      if (this.spotifyManager != null) {
         this.spotifyManager.togglePlayPause();
      }

   }

   public void previousOrRestart() {
      if (this.spotifyManager != null) {
         this.spotifyManager.restartOrPreviousTrack();
      }

   }

   public void nextTrack() {
      if (this.spotifyManager != null) {
         this.spotifyManager.skipToNextTrack();
      }

   }

   public void setShuffle(boolean var1) {
      if (this.spotifyManager != null) {
         this.spotifyManager.setShuffle(var1);
      }

   }

   public void cycleRepeatMode() {
      if (this.spotifyManager != null) {
         this.spotifyManager.cycleRepeatMode();
      }

   }

   public void setVolume(int var1) {
      if (this.spotifyManager != null) {
         this.spotifyManager.setVolume(var1);
      }

   }

   public void seekTo(long var1) {
      if (this.spotifyManager != null) {
         this.spotifyManager.seekToPosition(var1);
      }

   }
}
