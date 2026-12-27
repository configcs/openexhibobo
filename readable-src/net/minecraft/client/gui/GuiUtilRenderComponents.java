package net.minecraft.client.gui;

import client.management.FriendManager;
import com.google.common.collect.Lists;
import exhibition.Client;
import exhibition.module.impl.other.StreamerMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class GuiUtilRenderComponents {
   public static String M(String var0, boolean var1) {
      return !var1 && !Minecraft.getMinecraft().gameSettings.chatColours ? EnumChatFormatting.getTextWithoutFormattingCodes(var0) : var0;
   }

   public static List splitText(IChatComponent var0, int var1, FontRenderer var2, boolean var3, boolean var4) {
      int var6 = 0;
      ChatComponentText var7 = new ChatComponentText("");
      ArrayList var8 = Lists.newArrayList();
      ArrayList var9 = Lists.newArrayList(var0);

      for(int var10 = 0; var10 < var9.size(); ++var10) {
         IChatComponent var11 = (IChatComponent)var9.get(var10);
         String var12 = var11.getUnformattedTextForChat();
         if (Client.getModuleManager().isClass(StreamerMode.class) && (Boolean)((StreamerMode)Client.getModuleManager().getObjectForClass(StreamerMode.class)).computeSetting("PROTECT").getValue() && Minecraft.getMinecraft().thePlayer != null) {
            if (var12.contains(Minecraft.getMinecraft().session.getProfile().getName())) {
               var12 = var12.replace(Minecraft.getMinecraft().session.getProfile().getName(), "§d§l" + Client.getAuthenticatedUser().getForumUsername() + "§r");
            }

            for(Map.Entry var14 : client.util.DecompilerRuntime.<Map.Entry>asIterable(FriendManager.hashMap.entrySet())) {
               String var15 = (String)var14.getKey();
               String var16 = (String)var14.getValue();
               if (var12.contains(var15) && var15.length() >= 3) {
                  var12 = var12.replace(var15, "§d§l" + var16 + "§r");
               }
            }
         }

         boolean var22 = false;
         if (var12.contains("\n")) {
            int var23 = var12.indexOf(10);
            String var25 = var12.substring(var23 + 1);
            var12 = var12.substring(0, var23 + 1);
            ChatComponentText var27 = new ChatComponentText(var25);
            var27.setChatStyle(var11.getChatStyle().createShallowCopy());
            var9.add(var10 + 1, var27);
            var22 = true;
         }

         String var24 = M(var11.getChatStyle().getFormattingCode() + var12, var4);
         String var26 = var24.endsWith("\n") ? var24.substring(0, var24.length() - 1) : var24;
         int var28 = var2.getStringWidthCached(var26);
         ChatComponentText var17 = new ChatComponentText(var26);
         var17.setChatStyle(var11.getChatStyle().createShallowCopy());
         if (var6 + var28 > var1) {
            String var18 = var2.trimStringToWidth(var24, var1 - var6, false);
            String var19 = var18.length() < var24.length() ? var24.substring(var18.length()) : null;
            if (var19 != null && var19.length() > 0) {
               int var20 = var18.lastIndexOf(" ");
               if (var20 >= 0 && var2.getStringWidthCached(var24.substring(0, var20)) > 0) {
                  var18 = var24.substring(0, var20);
                  if (var3) {
                     ++var20;
                  }

                  var19 = var24.substring(var20);
               } else if (var6 > 0 && !var24.contains(" ")) {
                  var18 = "";
                  var19 = var24;
               }

               ChatComponentText var21 = new ChatComponentText(var19);
               var21.setChatStyle(var11.getChatStyle().createShallowCopy());
               var9.add(var10 + 1, var21);
            }

            var28 = var2.getStringWidthCached(var18);
            var17 = new ChatComponentText(var18);
            var17.setChatStyle(var11.getChatStyle().createShallowCopy());
            var22 = true;
         }

         if (var6 + var28 <= var1) {
            var6 += var28;
            var7.appendSibling(var17);
         } else {
            var22 = true;
         }

         if (var22) {
            var8.add(var7);
            var6 = 0;
            var7 = new ChatComponentText("");
         }
      }

      var8.add(var7);
      return var8;
   }
}
