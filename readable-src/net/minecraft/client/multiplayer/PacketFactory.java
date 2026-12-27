package net.minecraft.client.multiplayer;

import net.minecraft.network.Packet;

@FunctionalInterface
public interface PacketFactory {
   Packet h(int var1);
}
