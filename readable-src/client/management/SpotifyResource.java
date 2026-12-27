package client.management;

import client.management.spotify.SpotifyResourceData;

public class SpotifyResource {
   public String name;
   public String uri;
   public SpotifyResourceData spotifyResourceData;
   public static final String SPOTIFY_URI_PREFIX = "spotify:";

   public SpotifyResource() {
   }

   public SpotifyResource(String var1, String var2, SpotifyResourceData var3) {
      this.name = var1;
      this.uri = var2;
      this.spotifyResourceData = var3;
   }

   public String getText() {
      return this.name;
   }

   public String getId() {
      if (this.uri != null && this.uri.startsWith("spotify:")) {
         String[] var1 = this.uri.split(":");
         return var1.length != 3 ? null : var1[2];
      } else {
         return null;
      }
   }

   public String getText_2() {
      return this.uri;
   }

   public SpotifyResourceData getSpotifyResourceData() {
      return this.spotifyResourceData;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         SpotifyResource var2 = (SpotifyResource)var1;
         if (this.name != null) {
            if (!this.name.equals(var2.name)) {
               return false;
            }
         } else if (var2.name != null) {
            return false;
         }

         if (this.uri != null) {
            if (!this.uri.equals(var2.uri)) {
               return false;
            }
         } else if (var2.uri != null) {
            return false;
         }

         return var2.spotifyResourceData == null ? true : (this.spotifyResourceData != null ? this.spotifyResourceData.equals(var2.spotifyResourceData) : false);
      } else {
         return false;
      }
   }

   public int hashCode() {
      int var1 = this.name != null ? this.name.hashCode() : 0;
      var1 = 31 * var1 + (this.uri != null ? this.uri.hashCode() : 0);
      var1 = 31 * var1 + (this.spotifyResourceData != null ? this.spotifyResourceData.hashCode() : 0);
      return var1;
   }
}
