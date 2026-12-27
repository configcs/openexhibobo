package client.misc;

import client.network.PacketGateCondition;
import java.util.Set;
import org.jetbrains.annotations.NotNull;

public final class PathContext {
   public final @NotNull Set directions;
   public final @NotNull PacketGateCondition packetGateCondition;

   public PathContext(@NotNull Set var1, @NotNull PacketGateCondition var2) {
      super();
      if (var1 == null) {
         throwNullCheck(0);
      }

      if (var2 == null) {
         throwNullCheck(1);
      }

      this.directions = var1;
      this.packetGateCondition = var2;
   }

   public @NotNull Set getDirections() {
      Set var10000 = this.directions;
      if (var10000 == null) {
         throwNullCheck(2);
      }

      return var10000;
   }

   public @NotNull PacketGateCondition getPacketGateCondition() {
      PacketGateCondition var10000 = this.packetGateCondition;
      if (var10000 == null) {
         throwNullCheck(3);
      }

      return var10000;
   }

   // $FF: synthetic method
   public static void throwNullCheck(int var0) {
      String var10000;
      switch (var0) {
         case 0:
         case 1:
         default:
            var10000 = "Argument for @NotNull parameter '%s' of %s.%s must not be null";
            break;
         case 2:
         case 3:
            var10000 = "@NotNull method %s.%s must not return null";
      }

      byte var10001;
      switch (var0) {
         case 0:
         case 1:
         default:
            var10001 = 3;
            break;
         case 2:
         case 3:
            var10001 = 2;
      }

      Object[] var3 = new Object[var10001];
      switch (var0) {
         case 0:
         default:
            ((Object[])var3)[0] = "directions";
            break;
         case 1:
            ((Object[])var3)[0] = "timeout";
            break;
         case 2:
         case 3:
            ((Object[])var3)[0] = "yd";
      }

      switch (var0) {
         case 0:
         case 1:
         default:
            ((Object[])var3)[1] = "yd";
            break;
         case 2:
            ((Object[])var3)[1] = "getDirections";
            break;
         case 3:
            ((Object[])var3)[1] = "getTimeout";
      }

      switch (var0) {
         case 0:
         case 1:
         default:
            ((Object[])var3)[2] = "<init>";
         case 2:
         case 3:
            var10000 = String.format(var10000, var3);
            RuntimeException var2;
            switch (var0) {
               case 0:
               case 1:
               default:
                  IllegalArgumentException var6 = new IllegalArgumentException(var10000);
                  var2 = var6;
                  break;
               case 2:
               case 3:
                  IllegalStateException var10002 = new IllegalStateException(var10000);
                  var2 = var10002;
            }

            throw var2;
      }
   }
}
