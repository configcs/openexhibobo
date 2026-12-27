package net.minecraft.network.play.server;

public enum S3CPacketUpdateScore$Action {
   CHANGE,
   REMOVE;

   public static final S3CPacketUpdateScore$Action[] $VALUES = x();

   public static S3CPacketUpdateScore$Action[] x() {
      return new S3CPacketUpdateScore$Action[]{CHANGE, REMOVE};
   }
}
