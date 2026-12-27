package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings$GameType;

public class CommandGameMode extends CommandBase {
   public String getCommandName() {
      return "gamemode";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.gamemode.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length <= 0) {
         throw new WrongUsageException("commands.gamemode.usage", new Object[0]);
      } else {
         WorldSettings$GameType var4 = this.getGameModeFromCommand(var1, var2[0]);
         EntityPlayerMP var5 = var2.length >= 2 ? getPlayer(var1, var2[1]) : getCommandSenderAsPlayer(var1);
         ((EntityPlayer)var5).setGameType(var4);
         var5.fallDistance = 0.0F;
         if (var1.getEntityWorld().getGameRules().getBoolean("sendCommandFeedback")) {
            ((EntityPlayer)var5).addChatMessage(new ChatComponentTranslation("gameMode.changed", new Object[0]));
         }

         ChatComponentTranslation var6 = new ChatComponentTranslation("gameMode." + var4.getName(), new Object[0]);
         if (var5 != var1) {
            notifyOperators(var1, this, 1, "commands.gamemode.success.other", new Object[]{((EntityPlayer)var5).getName(), var6});
         }

         notifyOperators(var1, this, 1, "commands.gamemode.success.self", new Object[]{var6});
      }
   }

   public WorldSettings$GameType getGameModeFromCommand(ICommandSender var1, String var2) throws CommandException, NumberInvalidException {
      return !var2.equalsIgnoreCase(WorldSettings$GameType.SURVIVAL.getName()) && !var2.equalsIgnoreCase("s") ? (!var2.equalsIgnoreCase(WorldSettings$GameType.CREATIVE.getName()) && !var2.equalsIgnoreCase("c") ? (!var2.equalsIgnoreCase(WorldSettings$GameType.ADVENTURE.getName()) && !var2.equalsIgnoreCase("a") ? (!var2.equalsIgnoreCase(WorldSettings$GameType.SPECTATOR.getName()) && !var2.equalsIgnoreCase("sp") ? WorldSettings.getGameTypeById(parseInt(var2, 0, WorldSettings$GameType.values().length - 2)) : WorldSettings$GameType.SPECTATOR) : WorldSettings$GameType.ADVENTURE) : WorldSettings$GameType.CREATIVE) : WorldSettings$GameType.SURVIVAL;
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, new String[]{"survival", "creative", "adventure", "spectator"}) : (var2.length == 2 ? getListOfStringsMatchingLastWord(var2, this.getListOfPlayerUsernames()) : null);
   }

   public String[] getListOfPlayerUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var2 == 1;
   }
}
