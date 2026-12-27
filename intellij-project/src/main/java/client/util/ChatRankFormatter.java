package client.util;

import client.management.OnlineUser;
import client.misc.TextReplacementResult;
import exhibition.management.OnlineUsersManager;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public final class ChatRankFormatter {
   public static final String GRAY_COLOR = "§7";

   public ChatRankFormatter() {
   }

   public static String getRankColorCode(String var0) {
      if (var0 == null) {
         return "§a";
      } else {
         switch (var0.toLowerCase()) {
            case "admin":
               return "§c";
            case "beta":
               return "§9";
            case "user":
            default:
               return "§a";
         }
      }
   }

   public static EnumChatFormatting computeEnumChatFormatting(String var0) {
      if (var0 == null) {
         return EnumChatFormatting.GREEN;
      } else {
         switch (var0.toLowerCase()) {
            case "admin":
               return EnumChatFormatting.RED;
            case "beta":
               return EnumChatFormatting.BLUE;
            case "user":
            default:
               return EnumChatFormatting.GREEN;
         }
      }
   }

   public static String insertRankTag(String var0, String var1, String var2, String var3) {
      if (var0 != null && !var0.isEmpty()) {
         if (var1 != null && !var1.isEmpty() && var2 != null && !var2.isEmpty()) {
            return !var0.contains(var1) ? var0 : replaceUsernameOccurrences(var0, var1, var2, var3);
         } else {
            return var0;
         }
      } else {
         return var0;
      }
   }

   public static IChatComponent getIChatComponentForIChatComponent(IChatComponent var0) {
      if (var0 == null) {
         return null;
      } else {
         try {
            OnlineUser[] var1 = OnlineUsersManager.getInstance().getOnlineUsers();
            if (var1 != null && var1.length != 0) {
               IChatComponent var2 = var0.createCopy();
               TextReplacementResult var3 = computeTextReplacementResult(var2, var1);
               return var3.isModified ? var3.iChatComponent : var0;
            } else {
               return var0;
            }
         } catch (Exception var4) {
            return var0;
         }
      }
   }

   public static TextReplacementResult computeTextReplacementResult(IChatComponent var0, OnlineUser[] var1) {
      boolean var3 = false;
      List var4 = var0.getSiblings();

      for(int var5 = 0; var5 < var4.size(); ++var5) {
         TextReplacementResult var6 = computeTextReplacementResult((IChatComponent)var4.get(var5), var1);
         if (var6.isModified) {
            var4.set(var5, var6.iChatComponent);
            var3 = true;
         }
      }

      if (var0 instanceof ChatComponentText var12) {
         String var13 = var12.e();
         OnlineUser var7 = computeOnlineUser(var13, var1);
         if (var7 != null) {
            if (!isIChatComponent(var0)) {
               appendRankTag(var0, var7);
               return new TextReplacementResult(true, var0);
            }

            return new TextReplacementResult(var3, var0);
         }

         String var8 = formatUsernames(var13, var1);
         if (!var8.equals(var13)) {
            ChatComponentText var9 = new ChatComponentText(var8);
            var9.setChatStyle(var12.getChatStyle().createShallowCopy());

            for(IChatComponent var11 : client.util.DecompilerRuntime.<IChatComponent>asIterable(var4)) {
               var9.appendSibling(var11);
            }

            return new TextReplacementResult(true, var9);
         }
      }

      return new TextReplacementResult(var3, var0);
   }

   public static void appendRankTag(IChatComponent var0, OnlineUser var1) {
      ChatComponentText var2 = new ChatComponentText("(");
      var2.getChatStyle().setColor(EnumChatFormatting.GRAY);
      ChatComponentText var3 = new ChatComponentText(var1.username);
      var3.getChatStyle().setColor(computeEnumChatFormatting(var1.rank));
      ChatComponentText var4 = new ChatComponentText(")");
      var4.getChatStyle().setColor(EnumChatFormatting.GRAY);
      var0.appendSibling(var2);
      var0.appendSibling(var3);
      var0.appendSibling(var4);
   }

   public static boolean isIChatComponent(IChatComponent var0) {
      List var1 = var0.getSiblings();
      return !var1.isEmpty() && isIChatComponent_2((IChatComponent)var1.get(0));
   }

   public static boolean isIChatComponent_2(IChatComponent var0) {
      return var0 instanceof ChatComponentText && "(".equals(((ChatComponentText)var0).e());
   }

   public static OnlineUser computeOnlineUser(String var0, OnlineUser[] var1) {
      if (var0 != null && !var0.isEmpty()) {
         for(OnlineUser var6 : var1) {
            if (var6 != null && var6.playerName != null && var6.playerName.equals(var0) && var6.username != null && !var6.username.isEmpty()) {
               return var6;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static String formatUsernames(String var0, OnlineUser[] var1) {
      if (var0 != null && !var0.isEmpty()) {
         String var3 = var0;
         OnlineUser[] var4 = computeOnlineUserArray(var1);

         for(OnlineUser var8 : var4) {
            if (var8 != null && var8.playerName != null && !var8.playerName.isEmpty() && var8.username != null && !var8.username.isEmpty() && !var8.playerName.equals(var3) && var3.contains(var8.playerName)) {
               var3 = replaceUsernameOccurrences(var3, var8.playerName, var8.username, var8.rank);
            }
         }

         return var3;
      } else {
         return var0;
      }
   }

   public static String replaceUsernameOccurrences(String var0, String var1, String var2, String var3) {
      if (var0 != null && !var0.isEmpty() && var0.contains(var1)) {
         StringBuilder var5 = new StringBuilder(var0.length() + 24);
         int var6 = 0;

         while(var6 < var0.length()) {
            int var7 = var0.indexOf(var1, var6);
            if (var7 < 0) {
               var5.append(var0.substring(var6));
               break;
            }

            int var8 = var7 + var1.length();
            if (var8 < var0.length() && var0.charAt(var8) == '(') {
               var5.append(var0, var6, var8);
               var6 = var8;
            } else {
               var5.append(var0, var6, var7);
               var5.append(var1);
               var5.append(buildRankSuffix(var0, var8, var2, var3));
               var6 = var8;
            }
         }

         return var5.toString();
      } else {
         return var0;
      }
   }

   public static String buildRankSuffix(String var0, int var1, String var2, String var3) {
      String var7 = getRankColorCode(var3);
      String var4 = "§7(" + var7 + var2 + "§7)";
      String var5 = getColorCodeAt(var0, var1);
      if (var5 == null) {
         var5 = getPreviousColorCode(var0, var1);
      }

      return var5 != null ? var4 + var5 : var4;
   }

   public static String getColorCodeAt(String var0, int var1) {
      if (var1 >= 0 && var1 < var0.length() - 1 && var0.charAt(var1) == 167) {
         char var2 = var0.charAt(var1 + 1);
         if (matches(var2)) {
            return var0.substring(var1, var1 + 2);
         }
      }

      return null;
   }

   public static String getPreviousColorCode(String var0, int var1) {
      for(int var3 = var1 - 2; var3 >= 0; --var3) {
         if (var0.charAt(var3) == 167 && var3 + 1 < var1 && matches(var0.charAt(var3 + 1))) {
            return var0.substring(var3, var3 + 2);
         }
      }

      return null;
   }

   public static boolean matches(char var0) {
      return var0 >= '0' && var0 <= '9' || var0 >= 'a' && var0 <= 'f' || var0 >= 'k' && var0 <= 'o' || var0 == 'r';
   }

   public static OnlineUser[] computeOnlineUserArray(OnlineUser[] var0) {
      OnlineUser[] var1 = (OnlineUser[])Arrays.copyOf(var0, var0.length);
      Arrays.sort(var1, new PlayerNameComparator());
      return var1;
   }
}
