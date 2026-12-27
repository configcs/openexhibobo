package net.minecraft.network.play.client;

public enum C02PacketUseEntity$Action {
   INTERACT,
   ATTACK,
   INTERACT_AT;

   public static final C02PacketUseEntity$Action[] $VALUES = A();

   public static C02PacketUseEntity$Action[] A() {
      return new C02PacketUseEntity$Action[]{INTERACT, ATTACK, INTERACT_AT};
   }
}
