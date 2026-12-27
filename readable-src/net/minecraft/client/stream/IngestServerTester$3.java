package net.minecraft.client.stream;

import tv.twitch.broadcast.StatType;

// $FF: synthetic class
public class IngestServerTester$3 {
   static final int[] o = new int[StatType.values().length];

   static {
      try {
         o[StatType.TTV_ST_RTMPSTATE.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         o[StatType.TTV_ST_RTMPDATASENT.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }

   }
}
