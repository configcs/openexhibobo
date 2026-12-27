package exhibition.management.spotify;

import client.management.SpotifyResource;
import com.google.gson.annotations.SerializedName;

public class SpotifyTrack {
   @SerializedName("track_resource")
   public SpotifyResource spotifyResource;
   @SerializedName("artist_resource")
   public SpotifyResource spotifyResource_2;
   @SerializedName("album_resource")
   public SpotifyResource spotifyResource_3;
   public int duration;
   public String displayText;

   public SpotifyTrack() {
   }

   public SpotifyTrack(SpotifyResource var1, SpotifyResource var2, SpotifyResource var3, int var4) {
      this.spotifyResource = var1;
      this.spotifyResource_2 = var2;
      this.spotifyResource_3 = var3;
      this.duration = var4;
   }

   public SpotifyResource getSpotifyResource() {
      return this.spotifyResource;
   }

   public SpotifyResource getSpotifyResource_2() {
      return this.spotifyResource_2;
   }

   public SpotifyResource getSpotifyResource_3() {
      return this.spotifyResource_3;
   }

   public int getDuration() {
      return this.duration;
   }

   public String getText() {
      return this.displayText;
   }

   public void setText(String var1) {
      this.displayText = var1;
   }

   public boolean hasResources() {
      return this.getSpotifyResource() != null && this.getSpotifyResource_3() != null && this.getSpotifyResource_2() != null;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         SpotifyTrack var2 = (SpotifyTrack)var1;
         if (this.duration != var2.duration) {
            return false;
         } else {
            if (this.spotifyResource != null) {
               if (!this.spotifyResource.equals(var2.spotifyResource)) {
                  return false;
               }
            } else if (var2.spotifyResource != null) {
               return false;
            }

            if (this.spotifyResource_2 != null) {
               if (!this.spotifyResource_2.equals(var2.spotifyResource_2)) {
                  return false;
               }
            } else if (var2.spotifyResource_2 != null) {
               return false;
            }

            if (this.spotifyResource_3 != null) {
               if (!this.spotifyResource_3.equals(var2.spotifyResource_3)) {
                  return false;
               }
            } else if (var2.spotifyResource_3 != null) {
               return false;
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public int hashCode() {
      int var1 = this.spotifyResource != null ? this.spotifyResource.hashCode() : 0;
      var1 = 31 * var1 + (this.spotifyResource_2 != null ? this.spotifyResource_2.hashCode() : 0);
      var1 = 31 * var1 + (this.spotifyResource_3 != null ? this.spotifyResource_3.hashCode() : 0);
      var1 = 31 * var1 + this.duration;
      return var1;
   }
}
