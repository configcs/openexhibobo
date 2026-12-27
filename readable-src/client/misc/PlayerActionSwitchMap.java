package client.misc;

import net.minecraft.network.play.client.C02PacketUseEntity$Action;

// $FF: synthetic class
public class PlayerActionSwitchMap {
   public static final int[] valueArray = new int[C02PacketUseEntity$Action.values().length];

   static {
      try {
         valueArray[C02PacketUseEntity$Action.ATTACK.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[C02PacketUseEntity$Action.INTERACT_AT.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }

   }
}
