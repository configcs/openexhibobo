package net.minecraft.client.stream;

import java.util.HashMap;
import java.util.HashSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.Core;
import tv.twitch.ErrorCode;
import tv.twitch.StandardCoreAPI;
import tv.twitch.chat.Chat;
import tv.twitch.chat.ChatEmoticonData;
import tv.twitch.chat.ChatTokenizationOption;
import tv.twitch.chat.IChatAPIListener;
import tv.twitch.chat.StandardChatAPI;

public class ChatController {
   public static final Logger LOGGER = LogManager.getLogger();
   public ChatController$ChatListener Q = null;
   public String Z = "";
   public String X = "";
   public String q = "";
   public Core U = null;
   public Chat u = null;
   public ChatController$ChatState V;
   public AuthToken A;
   public HashMap E;
   public int B;
   public ChatController$EnumEmoticonMode c;
   public ChatController$EnumEmoticonMode S;
   public ChatEmoticonData m;
   public int y;
   public int G;
   public IChatAPIListener h;
   public static final long f = 200L;

   public void i(ChatController$ChatListener var1) {
      this.Q = var1;
   }

   public void q(AuthToken var1) {
      this.A = var1;
   }

   public void g(String var1) {
      this.X = var1;
   }

   public void E(String var1) {
      this.Z = var1;
   }

   public ChatController$ChatState L() {
      return this.V;
   }

   public boolean C(String var1) {
      if (!this.E.containsKey(var1)) {
         return false;
      } else {
         ChatController$ChatChannelListener var2 = (ChatController$ChatChannelListener)this.E.get(var1);
         return var2.r() == ChatController$EnumChannelState.Connected;
      }
   }

   public ChatController$EnumChannelState L(String var1) {
      if (!this.E.containsKey(var1)) {
         return ChatController$EnumChannelState.Disconnected;
      } else {
         ChatController$ChatChannelListener var2 = (ChatController$ChatChannelListener)this.E.get(var1);
         return var2.r();
      }
   }

   public ChatController() {
      this.V = ChatController$ChatState.Uninitialized;
      this.A = new AuthToken();
      this.E = new HashMap();
      this.B = 128;
      this.c = ChatController$EnumEmoticonMode.None;
      this.S = ChatController$EnumEmoticonMode.None;
      this.m = null;
      this.y = 500;
      this.G = 2000;
      this.h = new ChatController$1(this);
      this.U = Core.getInstance();
      if (this.U == null) {
         this.U = new Core(new StandardCoreAPI());
      }

      this.u = new Chat(new StandardChatAPI());
   }

   public boolean G() {
      if (this.V != ChatController$ChatState.Uninitialized) {
         return false;
      } else {
         this.w(ChatController$ChatState.Initializing);
         ErrorCode var2 = this.U.initialize(this.X, (String)null);
         if (ErrorCode.failed(var2)) {
            this.w(ChatController$ChatState.Uninitialized);
            String var6 = ErrorCode.getString(var2);
            this.k(String.format("Error initializing Twitch sdk: %s", var6));
            return false;
         } else {
            this.S = this.c;
            HashSet var3 = new HashSet();
            switch (this.c.ordinal()) {
               case 0 -> var3.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_NONE);
               case 1 -> var3.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_URLS);
               case 2 -> var3.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_TEXTURES);
            }

            var2 = this.u.initialize(var3, this.h);
            if (ErrorCode.failed(var2)) {
               this.U.shutdown();
               this.w(ChatController$ChatState.Uninitialized);
               String var4 = ErrorCode.getString(var2);
               this.k(String.format("Error initializing Twitch chat: %s", var4));
               return false;
            } else {
               this.w(ChatController$ChatState.Initialized);
               return true;
            }
         }
      }
   }

   public boolean L2(String var1) {
      return this.Y(var1, false);
   }

   public boolean Y(String var1, boolean var2) {
      if (this.V != ChatController$ChatState.Initialized) {
         return false;
      } else if (this.E.containsKey(var1)) {
         this.k("Already in channel: " + var1);
         return false;
      } else if (var1 != null && !var1.equals("")) {
         ChatController$ChatChannelListener var3 = new ChatController$ChatChannelListener(this, var1);
         this.E.put(var1, var3);
         boolean var4 = var3.H(var2);
         if (!var4) {
            this.E.remove(var1);
         }

         return var4;
      } else {
         return false;
      }
   }

   public boolean H(String var1) {
      if (this.V != ChatController$ChatState.Initialized) {
         return false;
      } else if (!this.E.containsKey(var1)) {
         this.k("Not in channel: " + var1);
         return false;
      } else {
         ChatController$ChatChannelListener var2 = (ChatController$ChatChannelListener)this.E.get(var1);
         return var2.p();
      }
   }

   public boolean E() {
      if (this.V != ChatController$ChatState.Initialized) {
         return false;
      } else {
         ErrorCode var1 = this.u.shutdown();
         if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.k(String.format("Error shutting down chat: %s", var2));
            return false;
         } else {
            this.e();
            this.w(ChatController$ChatState.ShuttingDown);
            return true;
         }
      }
   }

   public void R() {
      if (this.L() != ChatController$ChatState.Uninitialized) {
         this.E();
         if (this.L() == ChatController$ChatState.ShuttingDown) {
            while(this.L() != ChatController$ChatState.Uninitialized) {
               try {
                  Thread.sleep(f);
                  this.C();
               } catch (InterruptedException var3) {
               }
            }
         }
      }

   }

   public void C() {
      if (this.V != ChatController$ChatState.Uninitialized) {
         ErrorCode var1 = this.u.flushEvents();
         if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.k(String.format("Error flushing chat events: %s", var2));
         }
      }

   }

   public boolean W(String var1, String var2) {
      if (this.V != ChatController$ChatState.Initialized) {
         return false;
      } else if (!this.E.containsKey(var1)) {
         this.k("Not in channel: " + var1);
         return false;
      } else {
         ChatController$ChatChannelListener var3 = (ChatController$ChatChannelListener)this.E.get(var1);
         return var3.c(var2);
      }
   }

   public void w(ChatController$ChatState var1) {
      if (var1 != this.V) {
         this.V = var1;

         try {
            if (this.Q != null) {
               this.Q.onChatStateChanged(var1);
            }
         } catch (Exception var3) {
            this.k(var3.toString());
         }
      }

   }

   public void r() {
      if (this.S != ChatController$EnumEmoticonMode.None && this.m == null) {
         ErrorCode var1 = this.u.downloadEmoticonData();
         if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.k(String.format("Error trying to download emoticon data: %s", var2));
         }
      }

   }

   public void X() {
      if (this.m == null) {
         this.m = new ChatEmoticonData();
         ErrorCode var2 = this.u.getEmoticonData(this.m);
         if (ErrorCode.succeeded(var2)) {
            try {
               if (this.Q != null) {
                  this.Q.onEmoticonDataReady();
               }
            } catch (Exception var4) {
               this.k(var4.toString());
            }
         } else {
            this.k("Error preparing emoticon data: " + ErrorCode.getString(var2));
         }
      }

   }

   public void e() {
      if (this.m != null) {
         ErrorCode var2 = this.u.clearEmoticonData();
         if (ErrorCode.succeeded(var2)) {
            this.m = null;

            try {
               if (this.Q != null) {
                  this.Q.onEmoticonDataCleared();
               }
            } catch (Exception var4) {
               this.k(var4.toString());
            }
         } else {
            this.k("Error clearing emoticon data: " + ErrorCode.getString(var2));
         }
      }

   }

   public void k(String var1) {
      LOGGER.error(TwitchStream.STREAM_MARKER, "[Chat controller] {}", new Object[]{var1});
   }
}
