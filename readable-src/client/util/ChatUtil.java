package client.util;

import client.gui.click.ClickGuiSettings;
import client.minecraft.MinecraftHolder;
import client.network.PacketUtil;
import exhibition.management.ChatOutput;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.util.ChatComponentText;

public class ChatUtil implements MinecraftHolder {
   public static void sendClientMessage(String var0) {
      if (mc.thePlayer != null) {
         mc.thePlayer.addChatComponentMessage(new ChatComponentText(var0));
      }
   }

   public static void logMessage(String var0) {
      ChatOutput.getInstance().print(var0);
      if ((Boolean)ClickGuiSettings.debug.getValue()) {
         if (var0 != null && !var0.equalsIgnoreCase("") && mc.thePlayer != null) {
            mc.thePlayer.addChatComponentMessage(new ChatComponentText(var0));
         }
      }
   }

   public static void sendChatPacket(String var0) {
      if (var0 != null && !var0.equalsIgnoreCase("") && mc.thePlayer != null) {
         PacketUtil.processPacket(new C01PacketChatMessage(var0));
      }
   }

   public static void sendChatMessage(String var0) {
      if (var0 != null && !var0.equalsIgnoreCase("") && mc.thePlayer != null) {
         mc.thePlayer.sendChatMessage(var0);
      }
   }
}
