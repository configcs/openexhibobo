package net.minecraft.server.network;

public enum NetHandlerLoginServer$LoginState {
   HELLO,
   KEY,
   AUTHENTICATING,
   READY_TO_ACCEPT,
   DELAY_ACCEPT,
   ACCEPTED;

   public static final NetHandlerLoginServer$LoginState[] $VALUES = t();

   public static NetHandlerLoginServer$LoginState[] t() {
      return new NetHandlerLoginServer$LoginState[]{HELLO, KEY, AUTHENTICATING, READY_TO_ACCEPT, DELAY_ACCEPT, ACCEPTED};
   }
}
