package net.minecraft.client.stream;

import tv.twitch.ErrorCode;
import tv.twitch.chat.IChatAPIListener;

public class ChatController$1 implements IChatAPIListener {
   final ChatController w;

   ChatController$1(ChatController var1) {
      this.w = var1;
   }

   public void chatInitializationCallback(ErrorCode var1) {
      if (ErrorCode.succeeded(var1)) {
         this.w.u.setMessageFlushInterval(this.w.y);
         this.w.u.setUserChangeEventInterval(this.w.G);
         this.w.r();
         this.w.w(ChatController$ChatState.Initialized);
      } else {
         this.w.w(ChatController$ChatState.Uninitialized);
      }

      try {
         if (this.w.Q != null) {
            this.w.Q.onChatInitialization(var1);
         }
      } catch (Exception var4) {
         this.w.k(var4.toString());
      }

   }

   public void chatShutdownCallback(ErrorCode var1) {
      if (ErrorCode.succeeded(var1)) {
         ErrorCode var3 = this.w.U.shutdown();
         if (ErrorCode.failed(var3)) {
            String var4 = ErrorCode.getString(var3);
            this.w.k(String.format("Error shutting down the Twitch sdk: %s", var4));
         }

         this.w.w(ChatController$ChatState.Uninitialized);
      } else {
         this.w.w(ChatController$ChatState.Initialized);
         this.w.k(String.format("Error shutting down Twith chat: %s", var1));
      }

      try {
         if (this.w.Q != null) {
            this.w.Q.onChatShutdown(var1);
         }
      } catch (Exception var5) {
         this.w.k(var5.toString());
      }

   }

   public void chatEmoticonDataDownloadCallback(ErrorCode var1) {
      if (ErrorCode.succeeded(var1)) {
         this.w.X();
      }

   }
}
