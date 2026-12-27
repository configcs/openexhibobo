package exhibition.management.command.impl;

import client.command.Command;
import client.management.FriendManager;
import client.util.ChatUtil;
import java.util.Map;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent$Action;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;

public class Friend extends Command {
   public Friend(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 != null && var1.length >= 1) {
         try {
            if ((var1[0].equalsIgnoreCase("add") || var1[0].equalsIgnoreCase("a")) && var1.length > 1) {
               if (FriendManager.isFriend(var1[1])) {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var1[1] + " is already your friend.");
                  return;
               }

               FriendManager.removeFriend(var1[1]);
               FriendManager.addFriend(var1[1], var1.length == 3 ? var1[2] : var1[1]);
               String var20 = var1[1];
               String var10 = var1.length == 3 ? " §8as §b" + var1[2] : "";
               String var11 = var20;
               ChatUtil.sendClientMessage("§4[§cE§4]§7 Added §b" + var11 + var10);
            } else if ((var1[0].equalsIgnoreCase("del") || var1[0].equalsIgnoreCase("d") || var1[0].equalsIgnoreCase("remove") || var1[0].equalsIgnoreCase("rem") || var1[0].equalsIgnoreCase("r")) && var1.length > 1) {
               if (FriendManager.isFriend(var1[1])) {
                  FriendManager.removeFriend(var1[1]);
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 Removed §b" + var1[1]);
               } else {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var1[1] + " is not your friend.");
               }
            } else if (var1[0].equalsIgnoreCase("list") || var1[0].equalsIgnoreCase("l")) {
               this.sendMessage("Friends [§b" + FriendManager.hashMap.size() + "§7]");

               for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(FriendManager.hashMap.entrySet())) {
                  String var5 = (String)var4.getKey();
                  String var6 = (String)var4.getValue();
                  ChatComponentText var7 = new ChatComponentText(" [Remove]");
                  var7.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent$Action.RUN_COMMAND, ".friend remove " + var5));
                  var7.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent$Action.SHOW_TEXT, new ChatComponentText("Unfriend " + var5)));
                  var7.getChatStyle().setColor(EnumChatFormatting.RED);
                  var7.getChatStyle().setBold(true);
                  ChatComponentText var8 = new ChatComponentText("[Re-Add]");
                  ChatStyle var10000 = var8.getChatStyle();
                  ClickEvent$Action var10003 = ClickEvent$Action.RUN_COMMAND;
                  String var12 = var6.equalsIgnoreCase(var5) ? "" : " " + var6;
                  var10000.setChatClickEvent(new ClickEvent(var10003, ".friend add " + var5 + var12));
                  var10000 = var8.getChatStyle();
                  HoverEvent$Action var21 = HoverEvent$Action.SHOW_TEXT;
                  String var14 = var6.equalsIgnoreCase(var5) ? "" : " as \"" + var6 + "\"";
                  var10000.setChatHoverEvent(new HoverEvent(var21, new ChatComponentText("Re-Friend " + var5 + var14)));
                  var8.getChatStyle().setColor(EnumChatFormatting.GREEN);
                  var8.getChatStyle().setBold(true);
                  String var16 = var5.equals(var6) ? "" : " §7=> §9" + var6;
                  ChatComponentTranslation var9 = new ChatComponentTranslation("§7- §b" + var5 + var16 + " %s %s", new Object[]{var7, var8});
                  this.mc.ingameGUI.getChatGUI().printChatMessage(var9);
               }
            }
         } catch (NullPointerException var18) {
            this.showUsage();
         }

      } else {
         this.showUsage();
      }
   }

   public String getHow() {
      return "friend <add/del> " + String.valueOf(EnumChatFormatting.RESET) + "<name> " + String.valueOf(EnumChatFormatting.RESET) + "<alias>";
   }
}
