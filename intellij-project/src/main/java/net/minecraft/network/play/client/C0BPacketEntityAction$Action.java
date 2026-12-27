package net.minecraft.network.play.client;

public enum C0BPacketEntityAction$Action {
   START_SNEAKING,
   STOP_SNEAKING,
   STOP_SLEEPING,
   START_SPRINTING,
   STOP_SPRINTING,
   RIDING_JUMP,
   OPEN_INVENTORY;

   public static final C0BPacketEntityAction$Action[] $VALUES = X();

   public static C0BPacketEntityAction$Action[] X() {
      return new C0BPacketEntityAction$Action[]{START_SNEAKING, STOP_SNEAKING, STOP_SLEEPING, START_SPRINTING, STOP_SPRINTING, RIDING_JUMP, OPEN_INVENTORY};
   }
}
