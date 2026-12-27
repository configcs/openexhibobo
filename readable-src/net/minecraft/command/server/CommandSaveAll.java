package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldServer;

public class CommandSaveAll extends CommandBase {
   public String getCommandName() {
      return "save-all";
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.save.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      MinecraftServer var4 = MinecraftServer.getServer();
      var1.addChatMessage(new ChatComponentTranslation("commands.save.start", new Object[0]));
      if (var4.getConfigurationManager() != null) {
         var4.getConfigurationManager().saveAllPlayerData();
      }

      try {
         for(int var5 = 0; var5 < var4.worldServers.length; ++var5) {
            if (var4.worldServers[var5] != null) {
               WorldServer var6 = var4.worldServers[var5];
               boolean var7 = var6.disableLevelSaving;
               var6.disableLevelSaving = false;
               var6.saveAllChunks(true, (IProgressUpdate)null);
               var6.disableLevelSaving = var7;
            }
         }

         if (var2.length > 0 && "flush".equals(var2[0])) {
            var1.addChatMessage(new ChatComponentTranslation("commands.save.flushStart", new Object[0]));

            for(int var9 = 0; var9 < var4.worldServers.length; ++var9) {
               if (var4.worldServers[var9] != null) {
                  WorldServer var10 = var4.worldServers[var9];
                  boolean var11 = var10.disableLevelSaving;
                  var10.disableLevelSaving = false;
                  var10.saveChunkData();
                  var10.disableLevelSaving = var11;
               }
            }

            var1.addChatMessage(new ChatComponentTranslation("commands.save.flushEnd", new Object[0]));
         }
      } catch (MinecraftException var8) {
         notifyOperators(var1, this, "commands.save.failed", new Object[]{var8.getMessage()});
         return;
      }

      notifyOperators(var1, this, "commands.save.success", new Object[0]);
   }
}
