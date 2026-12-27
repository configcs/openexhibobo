package net.minecraft.network.play.server;

public enum S38PacketPlayerListItem$Action {
   ADD_PLAYER,
   UPDATE_GAME_MODE,
   UPDATE_LATENCY,
   UPDATE_DISPLAY_NAME,
   REMOVE_PLAYER;

   public static final S38PacketPlayerListItem$Action[] $VALUES = P();

   public static S38PacketPlayerListItem$Action[] P() {
      return new S38PacketPlayerListItem$Action[]{ADD_PLAYER, UPDATE_GAME_MODE, UPDATE_LATENCY, UPDATE_DISPLAY_NAME, REMOVE_PLAYER};
   }
}
