package net.minecraft.client.stream;

import tv.twitch.ErrorCode;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;

public interface ChatController$ChatListener {
   void onChatInitialization(ErrorCode var1);

   void onChatShutdown(ErrorCode var1);

   void onEmoticonDataReady();

   void onEmoticonDataCleared();

   void onChatStateChanged(ChatController$ChatState var1);

   void onChatTokenizedMessage(String var1, ChatTokenizedMessage[] var2);

   void onChatRawMessage(String var1, ChatRawMessage[] var2);

   void onChatUserChange(String var1, ChatUserInfo[] var2, ChatUserInfo[] var3, ChatUserInfo[] var4);

   void onChatConnected(String var1);

   void onChatDisconnected(String var1);

   void onChatCleared(String var1, String var2);

   void onChatBadgesReady(String var1);

   void onChatBadgesCleared(String var1);
}
