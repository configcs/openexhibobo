package net.minecraft.network.play.server;

public enum S44PacketWorldBorder$Action {
   SET_SIZE,
   LERP_SIZE,
   SET_CENTER,
   INITIALIZE,
   SET_WARNING_TIME,
   SET_WARNING_BLOCKS;

   public static final S44PacketWorldBorder$Action[] $VALUES = Y();

   public static S44PacketWorldBorder$Action[] Y() {
      return new S44PacketWorldBorder$Action[]{SET_SIZE, LERP_SIZE, SET_CENTER, INITIALIZE, SET_WARNING_TIME, SET_WARNING_BLOCKS};
   }
}
