package net.minecraft.command.server;

import com.mojang.authlib.GameProfile;
import java.util.Date;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.UserListBansEntry;
import net.minecraft.util.BlockPos;

public class CommandBanPlayer extends CommandBase {
   public String getCommandName() {
      return "ban";
   }

   public int getRequiredPermissionLevel() {
      return 3;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.ban.usage";
   }

   public boolean canCommandSenderUseCommand(ICommandSender var1) {
      return MinecraftServer.getServer().getConfigurationManager().getBannedPlayers().isLanServer() && super.canCommandSenderUseCommand(var1);
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length >= 1 && var2[0].length() > 0) {
         MinecraftServer var4 = MinecraftServer.getServer();
         GameProfile var5 = var4.getPlayerProfileCache().getGameProfileForUsername(var2[0]);
         if (var5 == null) {
            throw new CommandException("commands.ban.failed", new Object[]{var2[0]});
         } else {
            String var6 = null;
            if (var2.length >= 2) {
               var6 = getChatComponentFromNthArg(var1, var2, 1).getUnformattedText();
            }

            UserListBansEntry var7 = new UserListBansEntry(var5, (Date)null, var1.getName(), (Date)null, var6);
            var4.getConfigurationManager().getBannedPlayers().addEntry(var7);
            EntityPlayerMP var8 = var4.getConfigurationManager().getPlayerByUsername(var2[0]);
            if (var8 != null) {
               var8.playerNetServerHandler.kickPlayerFromServer("You are banned from this server.");
            }

            notifyOperators(var1, this, "commands.ban.success", new Object[]{var2[0]});
         }
      } else {
         throw new WrongUsageException("commands.ban.usage", new Object[0]);
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length >= 1 ? getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames()) : null;
   }
}
