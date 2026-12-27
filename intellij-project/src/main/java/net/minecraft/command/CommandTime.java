package net.minecraft.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldServer;

public class CommandTime extends CommandBase {
   public String getCommandName() {
      return "time";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.time.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length > 1) {
         if (var2[0].equals("set")) {
            if (var2[1].equals("day")) {
               boolean var7 = true;
            }

            if (var2[1].equals("night")) {
               boolean var8 = true;
            }

            int var9 = parseInt(var2[1], 0);
            this.setTime(var1, var9);
            notifyOperators(var1, this, "commands.time.set", new Object[]{var9});
            return;
         }

         if (var2[0].equals("add")) {
            int var6 = parseInt(var2[1], 0);
            this.C(var1, var6);
            notifyOperators(var1, this, "commands.time.added", new Object[]{var6});
            return;
         }

         if (var2[0].equals("query")) {
            if (var2[1].equals("daytime")) {
               int var5 = (int)(var1.getEntityWorld().z() % 2147483647L);
               var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var5);
               notifyOperators(var1, this, "commands.time.query", new Object[]{var5});
               return;
            }

            if (var2[1].equals("gametime")) {
               int var4 = (int)(var1.getEntityWorld().j() % 2147483647L);
               var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var4);
               notifyOperators(var1, this, "commands.time.query", new Object[]{var4});
               return;
            }
         }
      }

      throw new WrongUsageException("commands.time.usage", new Object[0]);
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, new String[]{"set", "add", "query"}) : (var2.length == 2 && var2[0].equals("set") ? getListOfStringsMatchingLastWord(var2, new String[]{"day", "night"}) : (var2.length == 2 && var2[0].equals("query") ? getListOfStringsMatchingLastWord(var2, new String[]{"daytime", "gametime"}) : null));
   }

   public void setTime(ICommandSender var1, int var2) {
      int var4 = 0;
      if (var4 < MinecraftServer.getServer().worldServers.length) {
         MinecraftServer.getServer().worldServers[var4].setWorldTime((long)var2);
         ++var4;
      }

   }

   public void C(ICommandSender var1, int var2) {
      int var4 = 0;
      if (var4 < MinecraftServer.getServer().worldServers.length) {
         WorldServer var5 = MinecraftServer.getServer().worldServers[var4];
         var5.setWorldTime(var5.z() + (long)var2);
         ++var4;
      }

   }
}
