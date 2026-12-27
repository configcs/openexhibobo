package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

public class CommandSaveOff extends CommandBase {
   public String getCommandName() {
      return "save-off";
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.save-off.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      MinecraftServer var4 = MinecraftServer.getServer();
      boolean var5 = false;

      for(int var6 = 0; var6 < var4.worldServers.length; ++var6) {
         if (var4.worldServers[var6] != null) {
            WorldServer var7 = var4.worldServers[var6];
            if (!var7.disableLevelSaving) {
               var7.disableLevelSaving = true;
               var5 = true;
            }
         }
      }

      if (var5) {
         notifyOperators(var1, this, "commands.save.disabled", new Object[0]);
      } else {
         throw new CommandException("commands.save-off.alreadyOff", new Object[0]);
      }
   }
}
