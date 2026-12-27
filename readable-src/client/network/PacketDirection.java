package client.network;

import client.minecraft.MinecraftHolder;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.network.Packet;
import net.minecraft.network.ThreadQuickExitException;

public enum PacketDirection implements MinecraftHolder {
   INBOUND((java.lang.Object p0) -> PacketDirection.lambda$static$0(((net.minecraft.network.Packet) p0))),
   OUTBOUND((java.lang.Object p0) -> PacketDirection.lambda$static$1(((net.minecraft.network.Packet) p0)));

   public static final Set ONLY_INBOUND = EnumSet.of(INBOUND);
   public static final Set ONLY_OUTBOUND = EnumSet.of(OUTBOUND);
   public static final Set BIDIRECTIONAL = EnumSet.allOf(PacketDirection.class);
   public final Consumer consumer;
   public static final PacketDirection[] packetDirectionArray = getPacketDirectionArray();

   PacketDirection(Consumer arg2) {
      this.consumer = arg2;
   }

   public void processPacket(Packet var1) {
      this.consumer.accept(var1);
   }

   public static void lambda$static$1(Packet var0) {
      if (mc.getNetHandler() != null && mc.getNetHandler().getNetworkManager() != null) {
         mc.getNetHandler().getNetworkManager().Z(var0);
      }
   }

   public static void lambda$static$0(Packet var0) {
      try {
         var0.processPacket(mc.getNetHandler());
      } catch (ThreadQuickExitException var2) {
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public static PacketDirection[] getPacketDirectionArray() {
      return new PacketDirection[]{INBOUND, OUTBOUND};
   }

   public static int getMagicValue() {
      return 67;
   }
}
