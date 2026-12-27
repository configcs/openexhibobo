package net.minecraft.client.gui.spectator.categories;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.minecraft.client.network.NetworkPlayerInfo;

public class TeleportToPlayer$1 implements Comparator {
   public int compare(NetworkPlayerInfo var1, NetworkPlayerInfo var2) {
      return ComparisonChain.start().compare(var1.getGameProfile().getId(), var2.getGameProfile().getId()).result();
   }

   public int compare(Object var1, Object var2) {
      return this.compare((NetworkPlayerInfo)var1, (NetworkPlayerInfo)var2);
   }
}
