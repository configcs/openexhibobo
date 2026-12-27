package net.minecraft.command;

import java.util.Iterator;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldSettings$GameType;

public class CommandDefaultGameMode extends CommandGameMode {
   public String getCommandName() {
      return "defaultgamemode";
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.defaultgamemode.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length <= 0) {
         throw new WrongUsageException("commands.defaultgamemode.usage", new Object[0]);
      } else {
         WorldSettings$GameType var3 = this.getGameModeFromCommand(var1, var2[0]);
         this.setGameType(var3);
         notifyOperators(var1, this, "commands.defaultgamemode.success", new Object[]{new ChatComponentTranslation("gameMode." + var3.getName(), new Object[0])});
      }
   }

   public void setGameType(WorldSettings$GameType var1) {
      MinecraftServer var3 = MinecraftServer.getServer();
      var3.setGameType(var1);
      if (var3.getForceGamemode()) {
         Iterator var4 = MinecraftServer.getServer().getConfigurationManager().getPlayerList().iterator();
         if (var4.hasNext()) {
            EntityPlayerMP var5 = (EntityPlayerMP)var4.next();
            var5.setGameType(var1);
            var5.fallDistance = 0.0F;
         }
      }

   }
}
