package client.command;

import client.minecraft.MinecraftHolder;
import client.util.ChatUtil;
import exhibition.management.command.CommandManager;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;

public abstract class Command implements ICommand, MinecraftHolder {
   public final String[] textArray;
   public final String description;
   public static final String PREFIX = "§4[§cE§4]§7 ";
   public Minecraft mc = Minecraft.getMinecraft();

   public Command(String[] var1, String var2) {
      this.textArray = var1;
      this.description = var2;
   }

   public void showDescription() {
      String var10000 = this.getMain();
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      String var2 = this.description;
      String var3 = var10001;
      String var4 = var10000;
      String var1 = "§4[§cE§4]§7 " + var4 + var3 + ": " + var2;
      ChatUtil.sendClientMessage(var1);
   }

   public void showUsage() {
      String var10000 = this.getMain();
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      String var2 = this.getHow();
      String var3 = var10001;
      String var4 = var10000;
      String var1 = "§4[§cE§4]§7 " + var4 + var3 + ": " + var2;
      ChatUtil.sendClientMessage(var1);
   }

   public void processCommandManager(CommandManager var1) {
      String[] var3 = this.textArray;
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         String var6 = var3[var5];
         var1.registerCommand(var6.toLowerCase(), this);
         ++var5;
      }

   }

   public abstract String getHow();

   public String getMain() {
      return this.textArray[0];
   }

   public boolean matchesAlias(String var1) {
      return Arrays.asList(this.textArray).contains(var1.toLowerCase());
   }

   public String getText() {
      return this.description;
   }

   public void sendMessage(String var1) {
      ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var1);
   }
}
