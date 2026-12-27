package net.minecraft.command;

import java.util.List;
import java.util.Random;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;

public class CommandWeather extends CommandBase {
   public static final long d = -639216396364987840L;

   public String getCommandName() {
      return "weather";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.weather.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length >= 1 && var2.length <= 2) {
         int var4 = (300 + (new Random()).nextInt(600)) * 20;
         if (var2.length >= 2) {
            var4 = parseInt(var2[1], 1, (int)d) * 20;
         }

         WorldServer var5 = MinecraftServer.getServer().worldServers[0];
         WorldInfo var6 = ((World)var5).getWorldInfo();
         if ("clear".equalsIgnoreCase(var2[0])) {
            var6.T(var4);
            var6.o(0);
            var6.a(0);
            var6.setRaining(false);
            var6.setThundering(false);
            notifyOperators(var1, this, "commands.weather.clear", new Object[0]);
         }

         if ("rain".equalsIgnoreCase(var2[0])) {
            var6.T(0);
            var6.o(var4);
            var6.a(var4);
            var6.setRaining(true);
            var6.setThundering(false);
            notifyOperators(var1, this, "commands.weather.rain", new Object[0]);
         }

         if (!"thunder".equalsIgnoreCase(var2[0])) {
            throw new WrongUsageException("commands.weather.usage", new Object[0]);
         }

         var6.T(0);
         var6.o(var4);
         var6.a(var4);
         var6.setRaining(true);
         var6.setThundering(true);
         notifyOperators(var1, this, "commands.weather.thunder", new Object[0]);
      }

      throw new WrongUsageException("commands.weather.usage", new Object[0]);
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, new String[]{"clear", "rain", "thunder"}) : null;
   }
}
