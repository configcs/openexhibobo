package client.network;

import net.minecraft.network.Packet;

@FunctionalInterface
public interface PacketFactory {
   Packet computePacket(int var1);
}
