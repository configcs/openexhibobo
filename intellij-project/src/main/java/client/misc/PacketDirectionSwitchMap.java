package client.misc;

import client.network.PacketDirection;

// $FF: synthetic class
public class PacketDirectionSwitchMap {
   public static final int[] valueArray = new int[PacketDirection.values().length];

   static {
      try {
         valueArray[PacketDirection.INBOUND.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[PacketDirection.OUTBOUND.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }

   }
}
