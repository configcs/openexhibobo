package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandXP extends CommandBase {
   public String getCommandName() {
      return "xp";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.xp.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length <= 0) {
         throw new WrongUsageException("commands.xp.usage", new Object[0]);
      } else {
         String var4 = var2[0];
         boolean var5 = var4.endsWith("l") || var4.endsWith("L");
         if (var5 && var4.length() > 1) {
            var4 = var4.substring(0, var4.length() - 1);
         }

         int var6 = parseInt(var4);
         boolean var7 = var6 < 0;
         if (var7) {
            var6 *= -1;
         }

         EntityPlayerMP var8 = var2.length > 1 ? getPlayer(var1, var2[1]) : getCommandSenderAsPlayer(var1);
         if (var5) {
            var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var8.experienceLevel);
            if (var7) {
               ((EntityPlayer)var8).addExperienceLevel(-var6);
               notifyOperators(var1, this, "commands.xp.success.negative.levels", new Object[]{var6, ((EntityPlayer)var8).getName()});
            }

            ((EntityPlayer)var8).addExperienceLevel(var6);
            notifyOperators(var1, this, "commands.xp.success.levels", new Object[]{var6, ((EntityPlayer)var8).getName()});
         }

         var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var8.experienceTotal);
         if (var7) {
            throw new CommandException("commands.xp.failure.widthdrawXp", new Object[0]);
         } else {
            ((EntityPlayer)var8).addExperience(var6);
            notifyOperators(var1, this, "commands.xp.success", new Object[]{var6, ((EntityPlayer)var8).getName()});
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 2 ? getListOfStringsMatchingLastWord(var2, this.getAllUsernames()) : null;
   }

   public String[] getAllUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var2 == 1;
   }
}
