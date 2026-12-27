package client.network;

import client.minecraft.GameInstanceHolder;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.network.Packet;
import net.minecraft.network.ThreadQuickExitException;
import org.jetbrains.annotations.NotNull;

public enum ViaPacketDirection implements GameInstanceHolder {
   INBOUND((java.lang.Object p0) -> ViaPacketDirection.lambda$static$0(((net.minecraft.network.Packet) p0))),
   OUTBOUND((java.lang.Object p0) -> ViaPacketDirection.lambda$static$1(((net.minecraft.network.Packet) p0)));

   @NotNull
   public static final Set ONLY_INBOUND = EnumSet.of(INBOUND);
   @NotNull
   public static final Set ONLY_OUTBOUND = EnumSet.of(OUTBOUND);
   @NotNull
   public static final Set BIDIRECTIONAL = EnumSet.allOf(ViaPacketDirection.class);
   @NotNull
   public final Consumer consumer;
   public static final ViaPacketDirection[] viaPacketDirectionArray = getViaPacketDirectionArray();

   ViaPacketDirection(@NotNull Consumer arg2) {
      if (arg2 == null) {
         throwNullParameter(0);
      }

      this.consumer = arg2;
   }

   public void processPacket(@NotNull Packet var1) {
      if (var1 == null) {
         throwNullParameter(1);
      }

      this.consumer.accept(var1);
   }

   public static void lambda$static$1(Packet var0) {
      mc.getNetHandler().addToSendQueue(var0);
   }

   public static void lambda$static$0(Packet var0) {
      try {
         var0.processPacket(mc.getNetHandler());
      } catch (ThreadQuickExitException var2) {
      } catch (Exception var3) {
         System.out.println("error while handling packet: " + var0.getClass().getSimpleName());
      }
   }

   public static ViaPacketDirection[] getViaPacketDirectionArray() {
      return new ViaPacketDirection[]{INBOUND, OUTBOUND};
   }

   public static void throwNullParameter(int var0) {
      Object[] var10001 = new Object[3];
      switch (var0) {
         case 0:
         default:
            var10001[0] = "channel";
            break;
         case 1:
            var10001[0] = "packet";
      }

      var10001[1] = "r6";
      switch (var0) {
         case 0:
         default:
            var10001[2] = "<init>";
            break;
         case 1:
            var10001[2] = "passThroughChannel";
      }

      throw new IllegalArgumentException(String.format("Argument for @NotNull parameter '%s' of %s.%s must not be null", var10001));
   }
}
