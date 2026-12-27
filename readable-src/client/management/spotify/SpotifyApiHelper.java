package client.management.spotify;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.JsonElement;
import com.wrapper.spotify.model_objects.specification.Track;
import java.util.regex.Pattern;

public class SpotifyApiHelper {
   public static final String API_BASE_URL;
   public static final int REQUEST_TIMEOUT_MS;
   public static final Pattern PATTERN;
   public final Cache cache = CacheBuilder.newBuilder().maximumSize(500L).build();
   public final Cache cache_2 = CacheBuilder.newBuilder().maximumSize(500L).build();

   public void processTrack(Track var1) {
   }

   public boolean isTrack(Track var1, String var2, JsonElement var3) {
      return false;
   }

   static {
      String[] var12 = new String[]{"https://api.spotify.com/v1", "\\s+Spotify\\.Entity = (.*);"};
      API_BASE_URL = var12[0];
      long var8 = 2917308625447823120L;
      REQUEST_TIMEOUT_MS = (int)var8;
      PATTERN = Pattern.compile(var12[1]);
   }
}
