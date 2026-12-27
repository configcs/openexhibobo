package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandServerKick extends CommandBase {
   public String getCommandName() {
      return "kick";
   }

   public int getRequiredPermissionLevel() {
      return 3;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.kick.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length > 0 && var2[0].length() > 1) {
         EntityPlayerMP var4 = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(var2[0]);
         String var5 = "Kicked by an operator.";
         boolean var6 = false;
         if (var4 == null) {
            throw new PlayerNotFoundException();
         }

         if (var2.length >= 2) {
            var5 = getChatComponentFromNthArg(var1, var2, 1).getUnformattedText();
            var6 = true;
         }

         var4.playerNetServerHandler.kickPlayerFromServer(var5);
         if (var6) {
            notifyOperators(var1, this, "commands.kick.success.reason", new Object[]{var4.getName(), var5});
         }

         notifyOperators(var1, this, "commands.kick.success", new Object[]{var4.getName()});
      }

      throw new WrongUsageException("commands.kick.usage", new Object[0]);
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length >= 1 ? getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames()) : null;
   }
}
