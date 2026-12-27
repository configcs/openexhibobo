package net.minecraft.command.server;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;

public class CommandAchievement extends CommandBase {
   public String getCommandName() {
      return "achievement";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.achievement.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 2) {
         throw new WrongUsageException("commands.achievement.usage", new Object[0]);
      } else {
         StatBase var4 = StatList.getOneShotStat(var2[1]);
         if (var4 == null && !var2[1].equals("*")) {
            throw new CommandException("commands.achievement.unknownAchievement", new Object[]{var2[1]});
         } else {
            EntityPlayerMP var5 = var2.length >= 3 ? getPlayer(var1, var2[2]) : getCommandSenderAsPlayer(var1);
            boolean var6 = var2[0].equalsIgnoreCase("give");
            boolean var7 = var2[0].equalsIgnoreCase("take");
            if (var6 || var7) {
               if (var4 == null) {
                  if (var6) {
                     for(Achievement var9 : client.util.DecompilerRuntime.<Achievement>asIterable(AchievementList.achievementList)) {
                        var5.triggerAchievement(var9);
                     }

                     notifyOperators(var1, this, "commands.achievement.give.success.all", new Object[]{var5.getName()});
                  } else if (var7) {
                     for(Achievement var17 : client.util.DecompilerRuntime.<Achievement>asIterable(Lists.reverse(AchievementList.achievementList))) {
                        var5.resetStat(var17);
                     }

                     notifyOperators(var1, this, "commands.achievement.take.success.all", new Object[]{var5.getName()});
                  }
               } else {
                  if (var4 instanceof Achievement) {
                     Achievement var16 = (Achievement)var4;
                     if (var6) {
                        if (var5.getStatFile().hasAchievementUnlocked(var16)) {
                           throw new CommandException("commands.achievement.alreadyHave", new Object[]{var5.getName(), var4.createChatComponent()});
                        }

                        ArrayList var19;
                        for(var19 = Lists.newArrayList(); var16.parentAchievement != null && !var5.getStatFile().hasAchievementUnlocked(var16.parentAchievement); var16 = var16.parentAchievement) {
                           var19.add(var16.parentAchievement);
                        }

                        for(Achievement var22 : client.util.DecompilerRuntime.<Achievement>asIterable(Lists.reverse(var19))) {
                           var5.triggerAchievement(var22);
                        }
                     } else if (var7) {
                        if (!var5.getStatFile().hasAchievementUnlocked(var16)) {
                           throw new CommandException("commands.achievement.dontHave", new Object[]{var5.getName(), var4.createChatComponent()});
                        }

                        ArrayList var18 = Lists.newArrayList(Iterators.filter(AchievementList.achievementList.iterator(), new CommandAchievement$1(this, var5, var4)));
                        ArrayList var10 = Lists.newArrayList(var18);

                        for(Achievement var12 : client.util.DecompilerRuntime.<Achievement>asIterable(var18)) {
                           Achievement var13 = var12;

                           boolean var14;
                           for(var14 = false; var13 != null; var13 = var13.parentAchievement) {
                              if (var13 == var4) {
                                 var14 = true;
                              }
                           }

                           if (!var14) {
                              for(Achievement var24 = var12; var24 != null; var24 = var24.parentAchievement) {
                                 var10.remove(var12);
                              }
                           }
                        }

                        for(Achievement var23 : client.util.DecompilerRuntime.<Achievement>asIterable(var10)) {
                           var5.resetStat(var23);
                        }
                     }
                  }

                  if (var6) {
                     var5.triggerAchievement(var4);
                     notifyOperators(var1, this, "commands.achievement.give.success.one", new Object[]{var5.getName(), var4.createChatComponent()});
                  } else if (var7) {
                     var5.resetStat(var4);
                     notifyOperators(var1, this, "commands.achievement.take.success.one", new Object[]{var4.createChatComponent(), var5.getName()});
                  }
               }
            }

         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      if (var2.length == 1) {
         return getListOfStringsMatchingLastWord(var2, new String[]{"give", "take"});
      } else if (var2.length != 2) {
         return var2.length == 3 ? getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames()) : null;
      } else {
         ArrayList var5 = Lists.newArrayList();

         for(StatBase var7 : client.util.DecompilerRuntime.<StatBase>asIterable(StatList.allStats)) {
            var5.add(var7.statId);
         }

         return getListOfStringsMatchingLastWord(var2, var5);
      }
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var2 == 2;
   }
}
