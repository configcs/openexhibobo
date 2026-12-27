package net.minecraft.client.stream;

public enum ChatController$EnumChannelState {
   Created,
   Connecting,
   Connected,
   Disconnecting,
   Disconnected;

   public static final ChatController$EnumChannelState[] $VALUES = E();

   public static ChatController$EnumChannelState[] E() {
      return new ChatController$EnumChannelState[]{Created, Connecting, Connected, Disconnecting, Disconnected};
   }
}
