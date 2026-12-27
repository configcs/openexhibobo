package client.management.spotify;

import client.management.SpotifyResource;

public class SpotifyResourceData {
   public String data;

   public SpotifyResourceData(final SpotifyResource var1) {
   }

   public String getText() {
      return this.data;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         SpotifyResourceData var2 = (SpotifyResourceData)var1;
         return var2.data == null ? true : (this.data != null ? this.data.equals(var2.data) : false);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.data != null ? this.data.hashCode() : 0;
   }
}
