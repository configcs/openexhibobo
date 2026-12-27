package net.minecraft.client.stream;

public enum ChatController$ChatState {
   Uninitialized,
   Initializing,
   Initialized,
   ShuttingDown;

   public static final ChatController$ChatState[] $VALUES = H();

   public static ChatController$ChatState[] H() {
      return new ChatController$ChatState[]{Uninitialized, Initializing, Initialized, ShuttingDown};
   }
}
