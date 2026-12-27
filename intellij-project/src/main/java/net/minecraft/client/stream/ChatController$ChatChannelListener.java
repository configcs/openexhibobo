package net.minecraft.client.stream;

import com.google.common.collect.Lists;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import tv.twitch.ErrorCode;
import tv.twitch.chat.ChatBadgeData;
import tv.twitch.chat.ChatChannelInfo;
import tv.twitch.chat.ChatEvent;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.IChatChannelListener;

public class ChatController$ChatChannelListener implements IChatChannelListener {
   public String P;
   public boolean v;
   public ChatController$EnumChannelState z;
   public List S;
   public LinkedList x;
   public LinkedList K;
   public ChatBadgeData m;
   final ChatController C;

   public ChatController$ChatChannelListener(final ChatController var1, String nullx) {
      this.C = var1;
      this.P = null;
      this.v = false;
      this.z = ChatController$EnumChannelState.Created;
      this.S = Lists.newArrayList();
      this.x = new LinkedList();
      this.K = new LinkedList();
      this.m = null;
      this.P = nullx;
   }

   public ChatController$EnumChannelState r() {
      return this.z;
   }

   public boolean H(boolean var1) {
      this.v = var1;
      ErrorCode var3 = ErrorCode.TTV_EC_SUCCESS;
      if (var1) {
         var3 = this.C.u.connectAnonymous(this.P, this);
      } else {
         var3 = this.C.u.connect(this.P, this.C.Z, this.C.A.data, this);
      }

      if (ErrorCode.failed(var3)) {
         String var4 = ErrorCode.getString(var3);
         this.C.k(String.format("Error connecting: %s", var4));
         this.l(this.P);
         return false;
      } else {
         this.K(ChatController$EnumChannelState.Connecting);
         this.t();
         return true;
      }
   }

   public boolean p() {
      switch (this.z) {
         case Created:
         case Disconnecting:
         case Disconnected:
         default:
            return false;
         case Connecting:
         case Connected:
            ErrorCode var1 = this.C.u.disconnect(this.P);
            if (ErrorCode.failed(var1)) {
               String var2 = ErrorCode.getString(var1);
               this.C.k(String.format("Error disconnecting: %s", var2));
               return false;
            } else {
               this.K(ChatController$EnumChannelState.Disconnecting);
               return true;
            }
      }
   }

   public void K(ChatController$EnumChannelState var1) {
      if (var1 != this.z) {
         this.z = var1;
      }
   }

   public void I(String var1) {
      if (this.C.S == ChatController$EnumEmoticonMode.None) {
         this.x.clear();
         this.K.clear();
      } else {
         if (this.x.size() > 0) {
            ListIterator var3 = this.x.listIterator();

            while (var3.hasNext()) {
               ChatRawMessage var4 = (ChatRawMessage)var3.next();
               if (var4.userName.equals(var1)) {
                  var3.remove();
               }
            }
         }

         if (this.K.size() > 0) {
            ListIterator var6 = this.K.listIterator();

            while (var6.hasNext()) {
               ChatTokenizedMessage var7 = (ChatTokenizedMessage)var6.next();
               if (var7.displayName.equals(var1)) {
                  var6.remove();
               }
            }
         }
      }

      try {
         if (this.C.Q != null) {
            this.C.Q.onChatCleared(this.P, var1);
         }
      } catch (Exception var5) {
         this.C.k(var5.toString());
      }
   }

   public boolean c(String var1) {
      if (this.z != ChatController$EnumChannelState.Connected) {
         return false;
      } else {
         ErrorCode var2 = this.C.u.sendMessage(this.P, var1);
         if (ErrorCode.failed(var2)) {
            String var3 = ErrorCode.getString(var2);
            this.C.k(String.format("Error sending chat message: %s", var3));
            return false;
         } else {
            return true;
         }
      }
   }

   public void t() {
      if (this.C.S != ChatController$EnumEmoticonMode.None && this.m == null) {
         ErrorCode var1 = this.C.u.downloadBadgeData(this.P);
         if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.C.k(String.format("Error trying to download badge data: %s", var2));
         }
      }
   }

   public void s() {
      if (this.m == null) {
         this.m = new ChatBadgeData();
         ErrorCode var2 = this.C.u.getBadgeData(this.P, this.m);
         if (ErrorCode.succeeded(var2)) {
            try {
               if (this.C.Q != null) {
                  this.C.Q.onChatBadgesReady(this.P);
               }
            } catch (Exception var4) {
               this.C.k(var4.toString());
            }
         } else {
            this.C.k("Error preparing badge data: " + ErrorCode.getString(var2));
         }
      }
   }

   public void D() {
      if (this.m != null) {
         ErrorCode var2 = this.C.u.clearBadgeData(this.P);
         if (ErrorCode.succeeded(var2)) {
            this.m = null;

            try {
               if (this.C.Q != null) {
                  this.C.Q.onChatBadgesCleared(this.P);
               }
            } catch (Exception var4) {
               this.C.k(var4.toString());
            }
         } else {
            this.C.k("Error releasing badge data: " + ErrorCode.getString(var2));
         }
      }
   }

   public void V(String var1) {
      try {
         if (this.C.Q != null) {
            this.C.Q.onChatConnected(var1);
         }
      } catch (Exception var3) {
         this.C.k(var3.toString());
      }
   }

   public void l(String var1) {
      try {
         if (this.C.Q != null) {
            this.C.Q.onChatDisconnected(var1);
         }
      } catch (Exception var3) {
         this.C.k(var3.toString());
      }
   }

   public void q() {
      if (this.z != ChatController$EnumChannelState.Disconnected) {
         this.K(ChatController$EnumChannelState.Disconnected);
         this.l(this.P);
         this.D();
      }
   }

   public void chatStatusCallback(String var1, ErrorCode var2) {
      if (!ErrorCode.succeeded(var2)) {
         this.C.E.remove(var1);
         this.q();
      }
   }

   public void chatChannelMembershipCallback(String var1, ChatEvent var2, ChatChannelInfo var3) {
      switch (ChatController$2.K[var2.ordinal()]) {
         case 1:
            this.K(ChatController$EnumChannelState.Connected);
            this.V(var1);
            break;
         case 2:
            this.q();
      }
   }

   public void chatChannelUserChangeCallback(String var1, ChatUserInfo[] var2, ChatUserInfo[] var3, ChatUserInfo[] var4) {
      for (int var6 = 0; var6 < var3.length; var6++) {
         int var7 = this.S.indexOf(var3[var6]);
         if (var7 >= 0) {
            this.S.remove(var7);
         }
      }

      for (int var9 = 0; var9 < var4.length; var9++) {
         int var11 = this.S.indexOf(var4[var9]);
         if (var11 >= 0) {
            this.S.remove(var11);
         }

         this.S.add(var4[var9]);
      }

      for (int var10 = 0; var10 < var2.length; var10++) {
         this.S.add(var2[var10]);
      }

      try {
         if (this.C.Q != null) {
            this.C.Q.onChatUserChange(this.P, var2, var3, var4);
         }
      } catch (Exception var8) {
         this.C.k(var8.toString());
      }
   }

   public void chatChannelRawMessageCallback(String var1, ChatRawMessage[] var2) {
      for (int var4 = 0; var4 < var2.length; var4++) {
         this.x.addLast(var2[var4]);
      }

      try {
         if (this.C.Q != null) {
            this.C.Q.onChatRawMessage(this.P, var2);
         }
      } catch (Exception var5) {
         this.C.k(var5.toString());
      }

      while (this.x.size() > this.C.B) {
         this.x.removeFirst();
      }
   }

   public void chatChannelTokenizedMessageCallback(String var1, ChatTokenizedMessage[] var2) {
      for (int var4 = 0; var4 < var2.length; var4++) {
         this.K.addLast(var2[var4]);
      }

      try {
         if (this.C.Q != null) {
            this.C.Q.onChatTokenizedMessage(this.P, var2);
         }
      } catch (Exception var5) {
         this.C.k(var5.toString());
      }

      while (this.K.size() > this.C.B) {
         this.K.removeFirst();
      }
   }

   public void chatClearCallback(String var1, String var2) {
      this.I(var2);
   }

   public void chatBadgeDataDownloadCallback(String var1, ErrorCode var2) {
      if (ErrorCode.succeeded(var2)) {
         this.s();
      }
   }
}
