package client.management.spotify;

public final class SpotifyPlaybackState {
   public static final SpotifyPlaybackState INSTANCE;
   public final boolean isConnected;
   public final boolean hasTrack;
   public final String trackName;
   public final String artists;
   public final boolean isPlaying;
   public final long progressMs;
   public final long timestamp;
   public final long durationMs;
   public final boolean isShuffled;
   public final String repeatState;
   public final long syncLatencyMs;
   public final long syncedProgressMs;

   public SpotifyPlaybackState(boolean var1, boolean var2, String var3, String var4, boolean var5, long var6, long var8, long var10, boolean var12, String var13, long var14, long var16) {
      this.isConnected = var1;
      this.hasTrack = var2;
      this.trackName = var3 != null ? var3 : "";
      this.artists = var4 != null ? var4 : "";
      this.isPlaying = var5;
      this.progressMs = var6;
      this.timestamp = var8;
      this.durationMs = var10;
      this.isShuffled = var12;
      this.repeatState = var13 != null ? var13 : "off";
      this.syncLatencyMs = var14;
      this.syncedProgressMs = var16;
   }

   public boolean isConnected() {
      return this.isConnected;
   }

   public boolean hasTrack() {
      return this.hasTrack;
   }

   public String getText() {
      return this.trackName;
   }

   public String getText_2() {
      return this.artists;
   }

   public boolean isPlaying() {
      return this.isPlaying;
   }

   public long getTime() {
      return this.progressMs;
   }

   public long getTime_2() {
      return this.timestamp;
   }

   public long getTime_3() {
      return this.durationMs;
   }

   public boolean isShuffled() {
      return this.isShuffled;
   }

   public String getText_3() {
      return this.repeatState;
   }

   public long getTime_4() {
      return this.syncLatencyMs;
   }

   public long getTime_5() {
      return this.syncedProgressMs;
   }

   static {
      long var0 = 1000L;
      INSTANCE = new SpotifyPlaybackState(false, false, "", "", false, 0L, 0L, var0, false, "off", 0L, 0L);
   }
}
