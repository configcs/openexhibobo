package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandTrigger extends CommandBase {
   public String getCommandName() {
      return "trigger";
   }

   public int getRequiredPermissionLevel() {
      return 0;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.trigger.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 3) {
         throw new WrongUsageException("commands.trigger.usage", new Object[0]);
      } else {
         if (var1 instanceof EntityPlayerMP) {
            EntityPlayerMP var4 = (EntityPlayerMP)var1;
         }

         Entity var5 = var1.getCommandSenderEntity();
         if (!(var5 instanceof EntityPlayerMP)) {
            throw new CommandException("commands.trigger.invalidPlayer", new Object[0]);
         } else {
            EntityPlayerMP var9 = (EntityPlayerMP)var5;
            Scoreboard var10 = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
            ScoreObjective var6 = var10.getObjective(var2[0]);
            if (var6 != null && var6.getCriteria() == IScoreObjectiveCriteria.TRIGGER) {
               int var7 = parseInt(var2[2]);
               if (!var10.entityHasObjective(var9.getName(), var6)) {
                  throw new CommandException("commands.trigger.invalidObjective", new Object[]{var2[0]});
               }

               Score var8 = var10.getValueFromObjective(var9.getName(), var6);
               if (var8.isLocked()) {
                  throw new CommandException("commands.trigger.disabled", new Object[]{var2[0]});
               }

               if ("set".equals(var2[1])) {
                  var8.setScorePoints(var7);
               }

               if (!"add".equals(var2[1])) {
                  throw new CommandException("commands.trigger.invalidMode", new Object[]{var2[1]});
               }

               var8.Z(var7);
               var8.setLocked(true);
               if (var9.theItemInWorldManager.isCreative()) {
                  notifyOperators(var1, this, "commands.trigger.success", new Object[]{var2[0], var2[1], var2[2]});
               }
            }

            throw new CommandException("commands.trigger.invalidObjective", new Object[]{var2[0]});
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      if (var2.length == 1) {
         Scoreboard var5 = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
         ArrayList var6 = Lists.newArrayList();
         Iterator var7 = var5.getScoreObjectives().iterator();
         if (var7.hasNext()) {
            ScoreObjective var8 = (ScoreObjective)var7.next();
            if (var8.getCriteria() == IScoreObjectiveCriteria.TRIGGER) {
               var6.add(var8.B());
            }
         }

         return getListOfStringsMatchingLastWord(var2, (String[])var6.toArray(new String[var6.size()]));
      } else {
         return var2.length == 2 ? getListOfStringsMatchingLastWord(var2, new String[]{"add", "set"}) : null;
      }
   }
}
