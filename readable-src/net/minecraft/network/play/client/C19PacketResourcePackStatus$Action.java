package net.minecraft.network.play.client;

public enum C19PacketResourcePackStatus$Action {
   SUCCESSFULLY_LOADED,
   DECLINED,
   FAILED_DOWNLOAD,
   ACCEPTED;

   public static final C19PacketResourcePackStatus$Action[] $VALUES = v();

   public static C19PacketResourcePackStatus$Action[] v() {
      return new C19PacketResourcePackStatus$Action[]{SUCCESSFULLY_LOADED, DECLINED, FAILED_DOWNLOAD, ACCEPTED};
   }
}
