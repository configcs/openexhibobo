package client.misc;

import client.management.NickDetectorManager;
import java.io.Serializable;

public class ProfileCacheEntry implements Serializable {
   public long timestamp;
   public String profileText;
   final NickDetectorManager nickDetectorManager;

   public ProfileCacheEntry(final NickDetectorManager var1) {
      this.nickDetectorManager = var1;
   }
}
