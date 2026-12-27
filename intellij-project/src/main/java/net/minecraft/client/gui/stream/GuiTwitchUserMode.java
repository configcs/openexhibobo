package net.minecraft.client.gui.stream;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.stream.IStream;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

public class GuiTwitchUserMode extends GuiScreen {
   public static final EnumChatFormatting L;
   public static final EnumChatFormatting z;
   public static final EnumChatFormatting Z;
   public final ChatUserInfo q;
   public final IChatComponent y;
   public final List Q = Lists.newArrayList();
   public final IStream stream;
   public int d;

   public GuiTwitchUserMode(IStream var1, ChatUserInfo var2) {
      this.stream = var1;
      this.q = var2;
      this.y = new ChatComponentText(var2.displayName);
      this.Q.addAll(C(var2.modes, var2.subscriptions, var1));
   }

   public static List C(Set var0, Set var1, IStream var2) {
      String var4 = var2 == null ? null : var2.getChatChannelName();
      boolean var5 = var2 != null && var2.hasMatchingChatChannel();
      ArrayList var6 = Lists.newArrayList();

      for(ChatUserMode var8 : client.util.DecompilerRuntime.<ChatUserMode>asIterable(var0)) {
         IChatComponent var9 = F(var8, var4, var5);
         if (var9 != null) {
            ChatComponentText var10 = new ChatComponentText("- ");
            var10.appendSibling(var9);
            var6.add(var10);
         }
      }

      for(ChatUserSubscription var12 : client.util.DecompilerRuntime.<ChatUserSubscription>asIterable(var1)) {
         IChatComponent var13 = k(var12, var4, var5);
         if (var13 != null) {
            ChatComponentText var14 = new ChatComponentText("- ");
            var14.appendSibling(var13);
            var6.add(var14);
         }
      }

      return var6;
   }

   public static IChatComponent k(ChatUserSubscription var0, String var1, boolean var2) {
      ChatComponentTranslation var3 = null;
      if (var0 == ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) {
         if (var1 == null) {
            var3 = new ChatComponentTranslation("stream.user.subscription.subscriber", new Object[0]);
         } else if (var2) {
            var3 = new ChatComponentTranslation("stream.user.subscription.subscriber.self", new Object[0]);
         } else {
            var3 = new ChatComponentTranslation("stream.user.subscription.subscriber.other", new Object[]{var1});
         }

         var3.getChatStyle().setColor(L);
      } else if (var0 == ChatUserSubscription.TTV_CHAT_USERSUB_TURBO) {
         var3 = new ChatComponentTranslation("stream.user.subscription.turbo", new Object[0]);
         var3.getChatStyle().setColor(Z);
      }

      return var3;
   }

   public static IChatComponent F(ChatUserMode var0, String var1, boolean var2) {
      ChatComponentTranslation var3 = null;
      if (var0 == ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR) {
         var3 = new ChatComponentTranslation("stream.user.mode.administrator", new Object[0]);
         var3.getChatStyle().setColor(Z);
      } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_BANNED) {
         if (var1 == null) {
            var3 = new ChatComponentTranslation("stream.user.mode.banned", new Object[0]);
         } else if (var2) {
            var3 = new ChatComponentTranslation("stream.user.mode.banned.self", new Object[0]);
         } else {
            var3 = new ChatComponentTranslation("stream.user.mode.banned.other", new Object[]{var1});
         }

         var3.getChatStyle().setColor(z);
      } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_BROADCASTER) {
         if (var1 == null) {
            var3 = new ChatComponentTranslation("stream.user.mode.broadcaster", new Object[0]);
         } else if (var2) {
            var3 = new ChatComponentTranslation("stream.user.mode.broadcaster.self", new Object[0]);
         } else {
            var3 = new ChatComponentTranslation("stream.user.mode.broadcaster.other", new Object[0]);
         }

         var3.getChatStyle().setColor(L);
      } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_MODERATOR) {
         if (var1 == null) {
            var3 = new ChatComponentTranslation("stream.user.mode.moderator", new Object[0]);
         } else if (var2) {
            var3 = new ChatComponentTranslation("stream.user.mode.moderator.self", new Object[0]);
         } else {
            var3 = new ChatComponentTranslation("stream.user.mode.moderator.other", new Object[]{var1});
         }

         var3.getChatStyle().setColor(L);
      } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_STAFF) {
         var3 = new ChatComponentTranslation("stream.user.mode.staff", new Object[0]);
         var3.getChatStyle().setColor(Z);
      }

      return var3;
   }

   public void initGui() {
      int var2 = this.width / 3;
      int var3 = var2 - 130;
      this.buttonList.add(new GuiButton(1, var2 * 0 + var3 / 2, this.height - 70, 130, 20, I18n.format("stream.userinfo.timeout", new Object[0])));
      this.buttonList.add(new GuiButton(0, var2 * 1 + var3 / 2, this.height - 70, 130, 20, I18n.format("stream.userinfo.ban", new Object[0])));
      this.buttonList.add(new GuiButton(2, var2 * 2 + var3 / 2, this.height - 70, 130, 20, I18n.format("stream.userinfo.mod", new Object[0])));
      this.buttonList.add(new GuiButton(5, var2 * 0 + var3 / 2, this.height - 45, 130, 20, I18n.format("gui.cancel", new Object[0])));
      this.buttonList.add(new GuiButton(3, var2 * 1 + var3 / 2, this.height - 45, 130, 20, I18n.format("stream.userinfo.unban", new Object[0])));
      this.buttonList.add(new GuiButton(4, var2 * 2 + var3 / 2, this.height - 45, 130, 20, I18n.format("stream.userinfo.unmod", new Object[0])));
      int var4 = 0;

      for(IChatComponent var6 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.Q)) {
         var4 = Math.max(var4, this.fontRendererObj.getStringWidthCached(var6.getFormattedText()));
      }

      this.d = this.width / 2 - var4 / 2;
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 0) {
            this.stream.sendChatMessage("/ban " + this.q.displayName);
         } else if (var1.id == 3) {
            this.stream.sendChatMessage("/unban " + this.q.displayName);
         } else if (var1.id == 2) {
            this.stream.sendChatMessage("/mod " + this.q.displayName);
         } else if (var1.id == 4) {
            this.stream.sendChatMessage("/unmod " + this.q.displayName);
         } else if (var1.id == 1) {
            this.stream.sendChatMessage("/timeout " + this.q.displayName);
         }

         this.mc.displayGuiScreen((GuiScreen)null);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.y.getUnformattedText(), this.width / 2, 70, 16777215);
      int var5 = 80;

      for(IChatComponent var7 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.Q)) {
         this.Q(this.fontRendererObj, var7.getFormattedText(), this.d, var5, 16777215);
         var5 += this.fontRendererObj.FONT_HEIGHT;
      }

      super.drawScreen(var1, var2, var3);
   }

   static {
      L = EnumChatFormatting.DARK_GREEN;
      z = EnumChatFormatting.RED;
      Z = EnumChatFormatting.DARK_PURPLE;
   }
}
