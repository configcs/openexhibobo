package client.util;

import client.management.OnlineUser;
import java.util.Comparator;

public class PlayerNameComparator implements Comparator {
   public int compareByNameLength(OnlineUser var1, OnlineUser var2) {
      int var3 = var1 != null && var1.playerName != null ? var1.playerName.length() : 0;
      int var4 = var2 != null && var2.playerName != null ? var2.playerName.length() : 0;
      return Integer.compare(var4, var3);
   }

   public int compare(Object var1, Object var2) {
      return this.compareByNameLength((OnlineUser)var1, (OnlineUser)var2);
   }
}
