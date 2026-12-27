package net.minecraft.network.play.server;

public enum S42PacketCombatEvent$Event {
   ENTER_COMBAT,
   END_COMBAT,
   ENTITY_DIED;

   public static final S42PacketCombatEvent$Event[] $VALUES = i();

   public static S42PacketCombatEvent$Event[] i() {
      return new S42PacketCombatEvent$Event[]{ENTER_COMBAT, END_COMBAT, ENTITY_DIED};
   }
}
