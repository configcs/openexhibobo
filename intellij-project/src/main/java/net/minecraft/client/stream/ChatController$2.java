package net.minecraft.client.stream;

import tv.twitch.chat.ChatEvent;

// $FF: synthetic class
public class ChatController$2 {
   static final int[] K = new int[ChatEvent.values().length];

   static {
      try {
         K[ChatEvent.TTV_CHAT_JOINED_CHANNEL.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         K[ChatEvent.TTV_CHAT_LEFT_CHANNEL.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }

   }
}
