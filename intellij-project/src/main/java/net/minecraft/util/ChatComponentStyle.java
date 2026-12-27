package net.minecraft.util;

import client.management.FriendManager;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import exhibition.Client;
import exhibition.module.impl.other.StreamerMode;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;

public abstract class ChatComponentStyle implements IChatComponent {
   public List siblings = Lists.newArrayList();
   public ChatStyle style;

   public IChatComponent appendSibling(IChatComponent var1) {
      var1.getChatStyle().setParentStyle(this.getChatStyle());
      this.siblings.add(var1);
      return this;
   }

   public List getSiblings() {
      return this.siblings;
   }

   public IChatComponent appendText(String var1) {
      return this.appendSibling(new ChatComponentText(var1));
   }

   public IChatComponent setChatStyle(ChatStyle var1) {
      this.style = var1;

      for(IChatComponent var4 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.siblings)) {
         var4.getChatStyle().setParentStyle(this.getChatStyle());
      }

      return this;
   }

   public ChatStyle getChatStyle() {
      if (this.style == null) {
         this.style = new ChatStyle();

         for(IChatComponent var2 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.siblings)) {
            var2.getChatStyle().setParentStyle(this.style);
         }
      }

      return this.style;
   }

   public Iterator iterator() {
      return Iterators.concat(Iterators.forArray(new ChatComponentStyle[]{this}), createDeepCopyIterator(this.siblings));
   }

   public final String getUnformattedText() {
      StringBuilder var2 = new StringBuilder();

      for(IChatComponent var4 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this)) {
         var2.append(var4.getUnformattedTextForChat());
      }

      return var2.toString();
   }

   public final String getFormattedText() {
      StringBuilder var2 = new StringBuilder();

      for(IChatComponent var4 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this)) {
         var2.append(var4.getChatStyle().getFormattingCode());
         var2.append(var4.getUnformattedTextForChat());
         var2.append(EnumChatFormatting.RESET);
      }

      String var9 = var2.toString();
      if (Client.getModuleManager().isClass(StreamerMode.class) && (Boolean)((StreamerMode)Client.getModuleManager().getObjectForClass(StreamerMode.class)).computeSetting("PROTECT").getValue() && Minecraft.getMinecraft().thePlayer != null) {
         String var10 = this.getUnformattedText();
         if (var10.contains(Minecraft.getMinecraft().session.getProfile().getName())) {
            var9 = var9.replace(Minecraft.getMinecraft().session.getProfile().getName(), "§d§l" + Client.getAuthenticatedUser().getForumUsername() + "§r");
         }

         for(Map.Entry var6 : client.util.DecompilerRuntime.<Map.Entry>asIterable(FriendManager.hashMap.entrySet())) {
            String var7 = (String)var6.getKey();
            String var8 = (String)var6.getValue();
            if (var10.contains(var7) && var7.length() >= 3) {
               var9 = var9.replace(var7, "§d§l" + var8 + "§r");
            }
         }
      }

      return var9;
   }

   public static Iterator createDeepCopyIterator(Iterable var0) {
      Iterator var1 = Iterators.concat(Iterators.transform(var0.iterator(), new ChatComponentStyle$1()));
      var1 = Iterators.transform(var1, new ChatComponentStyle$2());
      return var1;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof ChatComponentStyle)) {
         return false;
      } else {
         ChatComponentStyle var2 = (ChatComponentStyle)var1;
         return this.siblings.equals(var2.siblings) && this.getChatStyle().equals(var2.getChatStyle());
      }
   }

   public int hashCode() {
      return 31 * this.style.hashCode() + this.siblings.hashCode();
   }

   public String toString() {
      return "BaseComponent{style=" + String.valueOf(this.style) + ", siblings=" + String.valueOf(this.siblings) + "}";
   }
}
