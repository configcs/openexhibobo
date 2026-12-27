package net.minecraft.client.stream;

import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StatType;

public class IngestServerTester$2 implements IStatCallbacks {
   final IngestServerTester z;

   IngestServerTester$2(IngestServerTester var1) {
      this.z = var1;
   }

   public void statCallback(StatType var1, long var2) {
      switch (IngestServerTester$3.o[var1.ordinal()]) {
         case 1:
            this.z.rtmpState = RTMPState.lookupValue((int)var2);
            break;
         case 2:
            this.z.bytesSent = var2;
      }
   }
}
