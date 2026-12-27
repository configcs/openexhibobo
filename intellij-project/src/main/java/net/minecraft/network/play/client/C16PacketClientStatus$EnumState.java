package net.minecraft.network.play.client;

public enum C16PacketClientStatus$EnumState {
   PERFORM_RESPAWN,
   REQUEST_STATS,
   OPEN_INVENTORY_ACHIEVEMENT;

   public static final C16PacketClientStatus$EnumState[] $VALUES = r();

   public static C16PacketClientStatus$EnumState[] r() {
      return new C16PacketClientStatus$EnumState[]{PERFORM_RESPAWN, REQUEST_STATS, OPEN_INVENTORY_ACHIEVEMENT};
   }
}
