package net.minecraft.command.server;

import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.IPBanEntry;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;

public class CommandBanIp extends CommandBase {
   public static final Pattern A = Pattern.compile("^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$");

   public String getCommandName() {
      return "ban-ip";
   }

   public int getRequiredPermissionLevel() {
      return 3;
   }

   public boolean canCommandSenderUseCommand(ICommandSender var1) {
      return MinecraftServer.getServer().getConfigurationManager().getBannedIPs().isLanServer() && super.canCommandSenderUseCommand(var1);
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.banip.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length >= 1 && var2[0].length() > 1) {
         IChatComponent var4 = var2.length >= 2 ? getChatComponentFromNthArg(var1, var2, 1) : null;
         Matcher var5 = A.matcher(var2[0]);
         if (var5.matches()) {
            this.D(var1, var2[0], var4 == null ? null : var4.getUnformattedText());
         } else {
            EntityPlayerMP var6 = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(var2[0]);
            if (var6 == null) {
               throw new PlayerNotFoundException("commands.banip.invalid", new Object[0]);
            }

            this.D(var1, var6.getPlayerIP(), var4 == null ? null : var4.getUnformattedText());
         }

      } else {
         throw new WrongUsageException("commands.banip.usage", new Object[0]);
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames()) : null;
   }

   public void D(ICommandSender var1, String var2, String var3) {
      IPBanEntry var5 = new IPBanEntry(var2, (Date)null, var1.getName(), (Date)null, var3);
      MinecraftServer.getServer().getConfigurationManager().getBannedIPs().addEntry(var5);
      List var6 = MinecraftServer.getServer().getConfigurationManager().getPlayersMatchingAddress(var2);
      String[] var7 = new String[var6.size()];
      int var8 = 0;

      for(EntityPlayerMP var10 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(var6)) {
         var10.playerNetServerHandler.kickPlayerFromServer("You have been IP banned.");
         var7[var8++] = var10.getName();
      }

      if (var6.isEmpty()) {
         notifyOperators(var1, this, "commands.banip.success", new Object[]{var2});
      } else {
         notifyOperators(var1, this, "commands.banip.success.players", new Object[]{var2, joinNiceString(var7)});
      }

   }
}
