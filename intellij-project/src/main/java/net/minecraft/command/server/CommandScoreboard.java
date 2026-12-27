package net.minecraft.command.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats$Type;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.SyntaxErrorException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team$EnumVisible;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

public class CommandScoreboard extends CommandBase {
   public String getCommandName() {
      return "scoreboard";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.scoreboard.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (!this.E(var1, var2)) {
         if (var2.length < 1) {
            throw new WrongUsageException("commands.scoreboard.usage", new Object[0]);
         }

         if (var2[0].equalsIgnoreCase("objectives")) {
            if (var2.length == 1) {
               throw new WrongUsageException("commands.scoreboard.objectives.usage", new Object[0]);
            }

            if (var2[1].equalsIgnoreCase("list")) {
               this.listObjectives(var1);
            } else if (var2[1].equalsIgnoreCase("add")) {
               if (var2.length < 4) {
                  throw new WrongUsageException("commands.scoreboard.objectives.add.usage", new Object[0]);
               }

               this.addObjective(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("remove")) {
               if (var2.length != 3) {
                  throw new WrongUsageException("commands.scoreboard.objectives.remove.usage", new Object[0]);
               }

               this.removeObjective(var1, var2[2]);
            } else {
               if (!var2[1].equalsIgnoreCase("setdisplay")) {
                  throw new WrongUsageException("commands.scoreboard.objectives.usage", new Object[0]);
               }

               if (var2.length != 3 && var2.length != 4) {
                  throw new WrongUsageException("commands.scoreboard.objectives.setdisplay.usage", new Object[0]);
               }

               this.setObjectiveDisplay(var1, var2, 2);
            }
         } else if (var2[0].equalsIgnoreCase("players")) {
            if (var2.length == 1) {
               throw new WrongUsageException("commands.scoreboard.players.usage", new Object[0]);
            }

            if (var2[1].equalsIgnoreCase("list")) {
               if (var2.length > 3) {
                  throw new WrongUsageException("commands.scoreboard.players.list.usage", new Object[0]);
               }

               this.listPlayers(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("add")) {
               if (var2.length < 5) {
                  throw new WrongUsageException("commands.scoreboard.players.add.usage", new Object[0]);
               }

               this.setPlayer(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("remove")) {
               if (var2.length < 5) {
                  throw new WrongUsageException("commands.scoreboard.players.remove.usage", new Object[0]);
               }

               this.setPlayer(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("set")) {
               if (var2.length < 5) {
                  throw new WrongUsageException("commands.scoreboard.players.set.usage", new Object[0]);
               }

               this.setPlayer(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("reset")) {
               if (var2.length != 3 && var2.length != 4) {
                  throw new WrongUsageException("commands.scoreboard.players.reset.usage", new Object[0]);
               }

               this.resetPlayers(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("enable")) {
               if (var2.length != 4) {
                  throw new WrongUsageException("commands.scoreboard.players.enable.usage", new Object[0]);
               }

               this.z(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("test")) {
               if (var2.length != 5 && var2.length != 6) {
                  throw new WrongUsageException("commands.scoreboard.players.test.usage", new Object[0]);
               }

               this.A(var1, var2, 2);
            } else {
               if (!var2[1].equalsIgnoreCase("operation")) {
                  throw new WrongUsageException("commands.scoreboard.players.usage", new Object[0]);
               }

               if (var2.length != 7) {
                  throw new WrongUsageException("commands.scoreboard.players.operation.usage", new Object[0]);
               }

               this.v(var1, var2, 2);
            }
         } else {
            if (!var2[0].equalsIgnoreCase("teams")) {
               throw new WrongUsageException("commands.scoreboard.usage", new Object[0]);
            }

            if (var2.length == 1) {
               throw new WrongUsageException("commands.scoreboard.teams.usage", new Object[0]);
            }

            if (var2[1].equalsIgnoreCase("list")) {
               if (var2.length > 3) {
                  throw new WrongUsageException("commands.scoreboard.teams.list.usage", new Object[0]);
               }

               this.listTeams(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("add")) {
               if (var2.length < 3) {
                  throw new WrongUsageException("commands.scoreboard.teams.add.usage", new Object[0]);
               }

               this.addTeam(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("remove")) {
               if (var2.length != 3) {
                  throw new WrongUsageException("commands.scoreboard.teams.remove.usage", new Object[0]);
               }

               this.removeTeam(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("empty")) {
               if (var2.length != 3) {
                  throw new WrongUsageException("commands.scoreboard.teams.empty.usage", new Object[0]);
               }

               this.emptyTeam(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("join")) {
               if (var2.length < 4 && (var2.length != 3 || !(var1 instanceof EntityPlayer))) {
                  throw new WrongUsageException("commands.scoreboard.teams.join.usage", new Object[0]);
               }

               this.joinTeam(var1, var2, 2);
            } else if (var2[1].equalsIgnoreCase("leave")) {
               if (var2.length < 3 && !(var1 instanceof EntityPlayer)) {
                  throw new WrongUsageException("commands.scoreboard.teams.leave.usage", new Object[0]);
               }

               this.leaveTeam(var1, var2, 2);
            } else {
               if (!var2[1].equalsIgnoreCase("option")) {
                  throw new WrongUsageException("commands.scoreboard.teams.usage", new Object[0]);
               }

               if (var2.length != 4 && var2.length != 5) {
                  throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
               }

               this.setTeamOption(var1, var2, 2);
            }
         }
      }

   }

   public boolean E(ICommandSender var1, String[] var2) throws CommandException {
      int var4 = -1;

      for(int var5 = 0; var5 < var2.length; ++var5) {
         if (this.isUsernameIndex(var2, var5) && "*".equals(var2[var5])) {
            if (var4 >= 0) {
               throw new CommandException("commands.scoreboard.noMultiWildcard", new Object[0]);
            }

            var4 = var5;
         }
      }

      if (var4 < 0) {
         return false;
      } else {
         ArrayList var13 = Lists.newArrayList(this.getScoreboard().getObjectiveNames());
         String var6 = var2[var4];
         ArrayList var7 = Lists.newArrayList();

         for(String var9 : client.util.DecompilerRuntime.<String>asIterable(var13)) {
            var2[var4] = var9;

            try {
               this.processCommand(var1, var2);
               var7.add(var9);
            } catch (CommandException var12) {
               ChatComponentTranslation var11 = new ChatComponentTranslation(var12.getMessage(), var12.getErrorObjects());
               var11.getChatStyle().setColor(EnumChatFormatting.RED);
               var1.addChatMessage(var11);
            }
         }

         var2[var4] = var6;
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_ENTITIES, var7.size());
         if (var7.size() == 0) {
            throw new WrongUsageException("commands.scoreboard.allMatchesFailed", new Object[0]);
         } else {
            return true;
         }
      }
   }

   public Scoreboard getScoreboard() {
      return MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
   }

   public ScoreObjective getObjective(String var1, boolean var2) throws CommandException {
      Scoreboard var3 = this.getScoreboard();
      ScoreObjective var4 = var3.getObjective(var1);
      if (var4 == null) {
         throw new CommandException("commands.scoreboard.objectiveNotFound", new Object[]{var1});
      } else if (var2 && var4.getCriteria().isReadOnly()) {
         throw new CommandException("commands.scoreboard.objectiveReadOnly", new Object[]{var1});
      } else {
         return var4;
      }
   }

   public ScorePlayerTeam getTeam(String var1) throws CommandException {
      Scoreboard var2 = this.getScoreboard();
      ScorePlayerTeam var3 = var2.getTeam(var1);
      if (var3 == null) {
         throw new CommandException("commands.scoreboard.teamNotFound", new Object[]{var1});
      } else {
         return var3;
      }
   }

   public void addObjective(ICommandSender var1, String[] var2, int var3) throws CommandException {
      String var5 = var2[var3++];
      String var6 = var2[var3++];
      Scoreboard var7 = this.getScoreboard();
      IScoreObjectiveCriteria var8 = (IScoreObjectiveCriteria)IScoreObjectiveCriteria.INSTANCES.get(var6);
      if (var8 == null) {
         throw new WrongUsageException("commands.scoreboard.objectives.add.wrongType", new Object[]{var6});
      } else if (var7.getObjective(var5) != null) {
         throw new CommandException("commands.scoreboard.objectives.add.alreadyExists", new Object[]{var5});
      } else if (var5.length() > 16) {
         throw new SyntaxErrorException("commands.scoreboard.objectives.add.tooLong", new Object[]{var5, 16});
      } else if (var5.length() == 0) {
         throw new WrongUsageException("commands.scoreboard.objectives.add.usage", new Object[0]);
      } else {
         if (var2.length > var3) {
            String var9 = getChatComponentFromNthArg(var1, var2, var3).getUnformattedText();
            if (var9.length() > 32) {
               throw new SyntaxErrorException("commands.scoreboard.objectives.add.displayTooLong", new Object[]{var9, 32});
            }

            if (var9.length() > 0) {
               var7.addScoreObjective(var5, var8).setDisplayName(var9);
            } else {
               var7.addScoreObjective(var5, var8);
            }
         } else {
            var7.addScoreObjective(var5, var8);
         }

         notifyOperators(var1, this, "commands.scoreboard.objectives.add.success", new Object[]{var5});
      }
   }

   public void addTeam(ICommandSender var1, String[] var2, int var3) throws CommandException {
      String var5 = var2[var3++];
      Scoreboard var6 = this.getScoreboard();
      if (var6.getTeam(var5) != null) {
         throw new CommandException("commands.scoreboard.teams.add.alreadyExists", new Object[]{var5});
      } else if (var5.length() > 16) {
         throw new SyntaxErrorException("commands.scoreboard.teams.add.tooLong", new Object[]{var5, 16});
      } else if (var5.length() == 0) {
         throw new WrongUsageException("commands.scoreboard.teams.add.usage", new Object[0]);
      } else {
         if (var2.length > var3) {
            String var7 = getChatComponentFromNthArg(var1, var2, var3).getUnformattedText();
            if (var7.length() > 32) {
               throw new SyntaxErrorException("commands.scoreboard.teams.add.displayTooLong", new Object[]{var7, 32});
            }

            if (var7.length() > 0) {
               var6.createTeam(var5).setTeamName(var7);
            } else {
               var6.createTeam(var5);
            }
         } else {
            var6.createTeam(var5);
         }

         notifyOperators(var1, this, "commands.scoreboard.teams.add.success", new Object[]{var5});
      }
   }

   public void setTeamOption(ICommandSender var1, String[] var2, int var3) throws CommandException {
      ScorePlayerTeam var5 = this.getTeam(var2[var3++]);
      if (var5 != null) {
         String var6 = var2[var3++].toLowerCase();
         if (!var6.equalsIgnoreCase("color") && !var6.equalsIgnoreCase("friendlyfire") && !var6.equalsIgnoreCase("seeFriendlyInvisibles") && !var6.equalsIgnoreCase("nametagVisibility") && !var6.equalsIgnoreCase("deathMessageVisibility")) {
            throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
         }

         if (var2.length == 4) {
            if (var6.equalsIgnoreCase("color")) {
               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", new Object[]{var6, joinNiceStringFromCollection(EnumChatFormatting.getValidValues(true, false))});
            }

            if (!var6.equalsIgnoreCase("friendlyfire") && !var6.equalsIgnoreCase("seeFriendlyInvisibles")) {
               if (!var6.equalsIgnoreCase("nametagVisibility") && !var6.equalsIgnoreCase("deathMessageVisibility")) {
                  throw new WrongUsageException("commands.scoreboard.teams.option.usage", new Object[0]);
               }

               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", new Object[]{var6, joinNiceString(Team$EnumVisible.m())});
            }

            throw new WrongUsageException("commands.scoreboard.teams.option.noValue", new Object[]{var6, joinNiceStringFromCollection(Arrays.asList("true", "false"))});
         }

         String var7 = var2[var3];
         if (var6.equalsIgnoreCase("color")) {
            EnumChatFormatting var8 = EnumChatFormatting.getValueByName(var7);
            if (var8 == null || var8.isFancyStyling()) {
               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", new Object[]{var6, joinNiceStringFromCollection(EnumChatFormatting.getValidValues(true, false))});
            }

            var5.setChatFormat(var8);
            var5.setNamePrefix(var8.toString());
            var5.setNameSuffix(EnumChatFormatting.RESET.toString());
         } else if (var6.equalsIgnoreCase("friendlyfire")) {
            if (!var7.equalsIgnoreCase("true") && !var7.equalsIgnoreCase("false")) {
               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", new Object[]{var6, joinNiceStringFromCollection(Arrays.asList("true", "false"))});
            }

            var5.C(var7.equalsIgnoreCase("true"));
         } else if (var6.equalsIgnoreCase("seeFriendlyInvisibles")) {
            if (!var7.equalsIgnoreCase("true") && !var7.equalsIgnoreCase("false")) {
               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", new Object[]{var6, joinNiceStringFromCollection(Arrays.asList("true", "false"))});
            }

            var5.J(var7.equalsIgnoreCase("true"));
         } else if (var6.equalsIgnoreCase("nametagVisibility")) {
            Team$EnumVisible var11 = Team$EnumVisible.t(var7);
            if (var11 == null) {
               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", new Object[]{var6, joinNiceString(Team$EnumVisible.m())});
            }

            var5.k(var11);
         } else if (var6.equalsIgnoreCase("deathMessageVisibility")) {
            Team$EnumVisible var12 = Team$EnumVisible.t(var7);
            if (var12 == null) {
               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", new Object[]{var6, joinNiceString(Team$EnumVisible.m())});
            }

            var5.I(var12);
         }

         notifyOperators(var1, this, "commands.scoreboard.teams.option.success", new Object[]{var6, var5.getRegisteredName(), var7});
      }

   }

   public void removeTeam(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var4 = this.getScoreboard();
      ScorePlayerTeam var5 = this.getTeam(var2[var3]);
      if (var5 != null) {
         var4.removeTeam(var5);
         notifyOperators(var1, this, "commands.scoreboard.teams.remove.success", new Object[]{var5.getRegisteredName()});
      }

   }

   public void listTeams(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      if (var2.length > var3) {
         ScorePlayerTeam var6 = this.getTeam(var2[var3]);
         if (var6 == null) {
            return;
         }

         Collection var7 = var6.getMembershipCollection();
         var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var7.size());
         if (var7.size() <= 0) {
            throw new CommandException("commands.scoreboard.teams.list.player.empty", new Object[]{var6.getRegisteredName()});
         }

         ChatComponentTranslation var8 = new ChatComponentTranslation("commands.scoreboard.teams.list.player.count", new Object[]{var7.size(), var6.getRegisteredName()});
         var8.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var8);
         var1.addChatMessage(new ChatComponentText(joinNiceString(var7.toArray())));
      } else {
         Collection var10 = var5.getTeams();
         var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var10.size());
         if (var10.size() <= 0) {
            throw new CommandException("commands.scoreboard.teams.list.empty", new Object[0]);
         }

         ChatComponentTranslation var11 = new ChatComponentTranslation("commands.scoreboard.teams.list.count", new Object[]{var10.size()});
         var11.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var11);

         for(ScorePlayerTeam var9 : client.util.DecompilerRuntime.<ScorePlayerTeam>asIterable(var10)) {
            var1.addChatMessage(new ChatComponentTranslation("commands.scoreboard.teams.list.entry", new Object[]{var9.getRegisteredName(), var9.getTeamName(), var9.getMembershipCollection().size()}));
         }
      }

   }

   public void joinTeam(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      String var6 = var2[var3++];
      HashSet var7 = Sets.newHashSet();
      HashSet var8 = Sets.newHashSet();
      if (var1 instanceof EntityPlayer && var3 == var2.length) {
         String var14 = getCommandSenderAsPlayer(var1).getName();
         if (var5.addPlayerToTeam(var14, var6)) {
            var7.add(var14);
         } else {
            var8.add(var14);
         }
      } else {
         while(var3 < var2.length) {
            String var9 = var2[var3++];
            if (var9.startsWith("@")) {
               for(Entity var11 : client.util.DecompilerRuntime.<Entity>asIterable(Q(var1, var9))) {
                  String var12 = getEntityName(var1, var11.getUniqueID().toString());
                  if (var5.addPlayerToTeam(var12, var6)) {
                     var7.add(var12);
                  } else {
                     var8.add(var12);
                  }
               }
            } else {
               String var10 = getEntityName(var1, var9);
               if (var5.addPlayerToTeam(var10, var6)) {
                  var7.add(var10);
               } else {
                  var8.add(var10);
               }
            }
         }
      }

      if (!var7.isEmpty()) {
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_ENTITIES, var7.size());
         notifyOperators(var1, this, "commands.scoreboard.teams.join.success", new Object[]{var7.size(), var6, joinNiceString(var7.toArray(new String[var7.size()]))});
      }

      if (!var8.isEmpty()) {
         throw new CommandException("commands.scoreboard.teams.join.failure", new Object[]{var8.size(), var6, joinNiceString(var8.toArray(new String[var8.size()]))});
      }
   }

   public void leaveTeam(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      HashSet var6 = Sets.newHashSet();
      HashSet var7 = Sets.newHashSet();
      if (var1 instanceof EntityPlayer && var3 == var2.length) {
         String var12 = getCommandSenderAsPlayer(var1).getName();
         if (var5.removePlayerFromTeams(var12)) {
            var6.add(var12);
         } else {
            var7.add(var12);
         }
      } else {
         while(var3 < var2.length) {
            String var8 = var2[var3++];
            if (var8.startsWith("@")) {
               for(Entity var10 : client.util.DecompilerRuntime.<Entity>asIterable(Q(var1, var8))) {
                  String var11 = getEntityName(var1, var10.getUniqueID().toString());
                  if (var5.removePlayerFromTeams(var11)) {
                     var6.add(var11);
                  } else {
                     var7.add(var11);
                  }
               }
            } else {
               String var9 = getEntityName(var1, var8);
               if (var5.removePlayerFromTeams(var9)) {
                  var6.add(var9);
               } else {
                  var7.add(var9);
               }
            }
         }
      }

      if (!var6.isEmpty()) {
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_ENTITIES, var6.size());
         notifyOperators(var1, this, "commands.scoreboard.teams.leave.success", new Object[]{var6.size(), joinNiceString(var6.toArray(new String[var6.size()]))});
      }

      if (!var7.isEmpty()) {
         throw new CommandException("commands.scoreboard.teams.leave.failure", new Object[]{var7.size(), joinNiceString(var7.toArray(new String[var7.size()]))});
      }
   }

   public void emptyTeam(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      ScorePlayerTeam var6 = this.getTeam(var2[var3]);
      if (var6 != null) {
         ArrayList var7 = Lists.newArrayList(var6.getMembershipCollection());
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_ENTITIES, var7.size());
         if (var7.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.empty.alreadyEmpty", new Object[]{var6.getRegisteredName()});
         }

         for(String var9 : client.util.DecompilerRuntime.<String>asIterable(var7)) {
            var5.removePlayerFromTeam(var9, var6);
         }

         notifyOperators(var1, this, "commands.scoreboard.teams.empty.success", new Object[]{var7.size(), var6.getRegisteredName()});
      }

   }

   public void removeObjective(ICommandSender var1, String var2) throws CommandException {
      Scoreboard var3 = this.getScoreboard();
      ScoreObjective var4 = this.getObjective(var2, false);
      var3.removeObjective(var4);
      notifyOperators(var1, this, "commands.scoreboard.objectives.remove.success", new Object[]{var2});
   }

   public void listObjectives(ICommandSender var1) throws CommandException {
      Scoreboard var3 = this.getScoreboard();
      Collection var4 = var3.getScoreObjectives();
      if (var4.size() <= 0) {
         throw new CommandException("commands.scoreboard.objectives.list.empty", new Object[0]);
      } else {
         ChatComponentTranslation var5 = new ChatComponentTranslation("commands.scoreboard.objectives.list.count", new Object[]{var4.size()});
         var5.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var5);

         for(ScoreObjective var7 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(var4)) {
            var1.addChatMessage(new ChatComponentTranslation("commands.scoreboard.objectives.list.entry", new Object[]{var7.B(), var7.getDisplayName(), var7.getCriteria().getName()}));
         }

      }
   }

   public void setObjectiveDisplay(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      String var6 = var2[var3++];
      int var7 = Scoreboard.getObjectiveDisplaySlotNumber(var6);
      ScoreObjective var8 = null;
      if (var2.length == 4) {
         var8 = this.getObjective(var2[var3], false);
      }

      if (var7 < 0) {
         throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", new Object[]{var6});
      } else {
         var5.setObjectiveInDisplaySlot(var7, var8);
         if (var8 != null) {
            notifyOperators(var1, this, "commands.scoreboard.objectives.setdisplay.successSet", new Object[]{Scoreboard.getObjectiveDisplaySlot(var7), var8.B()});
         } else {
            notifyOperators(var1, this, "commands.scoreboard.objectives.setdisplay.successCleared", new Object[]{Scoreboard.getObjectiveDisplaySlot(var7)});
         }

      }
   }

   public void listPlayers(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      if (var2.length > var3) {
         String var6 = getEntityName(var1, var2[var3]);
         Map var7 = var5.getObjectivesForEntity(var6);
         var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var7.size());
         if (var7.size() <= 0) {
            throw new CommandException("commands.scoreboard.players.list.player.empty", new Object[]{var6});
         }

         ChatComponentTranslation var8 = new ChatComponentTranslation("commands.scoreboard.players.list.player.count", new Object[]{var7.size(), var6});
         var8.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var8);

         for(Score var10 : client.util.DecompilerRuntime.<Score>asIterable(var7.values())) {
            var1.addChatMessage(new ChatComponentTranslation("commands.scoreboard.players.list.player.entry", new Object[]{var10.getScorePoints(), var10.getObjective().getDisplayName(), var10.getObjective().B()}));
         }
      } else {
         Collection var11 = var5.getObjectiveNames();
         var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var11.size());
         if (var11.size() <= 0) {
            throw new CommandException("commands.scoreboard.players.list.empty", new Object[0]);
         }

         ChatComponentTranslation var12 = new ChatComponentTranslation("commands.scoreboard.players.list.count", new Object[]{var11.size()});
         var12.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var12);
         var1.addChatMessage(new ChatComponentText(joinNiceString(var11.toArray())));
      }

   }

   public void setPlayer(ICommandSender var1, String[] var2, int var3) throws CommandException {
      String var5 = var2[var3 - 1];
      int var6 = var3;
      String var7 = getEntityName(var1, var2[var3++]);
      if (var7.length() > 40) {
         throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", new Object[]{var7, 40});
      } else {
         ScoreObjective var8 = this.getObjective(var2[var3++], true);
         int var9 = var5.equalsIgnoreCase("set") ? parseInt(var2[var3++]) : parseInt(var2[var3++], 0);
         if (var2.length > var3) {
            Entity var10 = getEntity(var1, var2[var6]);

            try {
               NBTTagCompound var11 = JsonToNBT.getTagFromJson(buildString(var2, var3));
               NBTTagCompound var12 = new NBTTagCompound();
               var10.writeToNBT(var12);
               if (!NBTUtil.W(var11, var12, true)) {
                  throw new CommandException("commands.scoreboard.players.set.tagMismatch", new Object[]{var7});
               }
            } catch (NBTException var13) {
               throw new CommandException("commands.scoreboard.players.set.tagError", new Object[]{var13.getMessage()});
            }
         }

         Scoreboard var17 = this.getScoreboard();
         Score var18 = var17.getValueFromObjective(var7, var8);
         if (var5.equalsIgnoreCase("set")) {
            var18.setScorePoints(var9);
         } else if (var5.equalsIgnoreCase("add")) {
            var18.Z(var9);
         } else {
            var18.O(var9);
         }

         notifyOperators(var1, this, "commands.scoreboard.players.set.success", new Object[]{var8.B(), var7, var18.getScorePoints()});
      }
   }

   public void resetPlayers(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      String var6 = getEntityName(var1, var2[var3++]);
      if (var2.length > var3) {
         ScoreObjective var7 = this.getObjective(var2[var3++], false);
         var5.removeObjectiveFromEntity(var6, var7);
         notifyOperators(var1, this, "commands.scoreboard.players.resetscore.success", new Object[]{var7.B(), var6});
      } else {
         var5.removeObjectiveFromEntity(var6, (ScoreObjective)null);
         notifyOperators(var1, this, "commands.scoreboard.players.reset.success", new Object[]{var6});
      }

   }

   public void z(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var4 = this.getScoreboard();
      String var5 = getPlayerName(var1, var2[var3++]);
      if (var5.length() > 40) {
         throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", new Object[]{var5, 40});
      } else {
         ScoreObjective var6 = this.getObjective(var2[var3], false);
         if (var6.getCriteria() != IScoreObjectiveCriteria.TRIGGER) {
            throw new CommandException("commands.scoreboard.players.enable.noTrigger", new Object[]{var6.B()});
         } else {
            Score var7 = var4.getValueFromObjective(var5, var6);
            var7.setLocked(false);
            notifyOperators(var1, this, "commands.scoreboard.players.enable.success", new Object[]{var6.B(), var5});
         }
      }
   }

   public void A(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      String var6 = getEntityName(var1, var2[var3++]);
      if (var6.length() > 40) {
         throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", new Object[]{var6, 40});
      } else {
         ScoreObjective var7 = this.getObjective(var2[var3++], false);
         if (!var5.entityHasObjective(var6, var7)) {
            throw new CommandException("commands.scoreboard.players.test.notFound", new Object[]{var7.B(), var6});
         } else {
            int var8 = var2[var3].equals("*") ? Integer.MIN_VALUE : parseInt(var2[var3]);
            ++var3;
            int var9 = var3 < var2.length && !var2[var3].equals("*") ? parseInt(var2[var3], var8) : Integer.MAX_VALUE;
            Score var10 = var5.getValueFromObjective(var6, var7);
            if (var10.getScorePoints() >= var8 && var10.getScorePoints() <= var9) {
               notifyOperators(var1, this, "commands.scoreboard.players.test.success", new Object[]{var10.getScorePoints(), var8, var9});
            } else {
               throw new CommandException("commands.scoreboard.players.test.failed", new Object[]{var10.getScorePoints(), var8, var9});
            }
         }
      }
   }

   public void v(ICommandSender var1, String[] var2, int var3) throws CommandException {
      Scoreboard var5 = this.getScoreboard();
      String var6 = getEntityName(var1, var2[var3++]);
      ScoreObjective var7 = this.getObjective(var2[var3++], true);
      String var8 = var2[var3++];
      String var9 = getEntityName(var1, var2[var3++]);
      ScoreObjective var10 = this.getObjective(var2[var3], false);
      if (var6.length() > 40) {
         throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", new Object[]{var6, 40});
      } else if (var9.length() > 40) {
         throw new SyntaxErrorException("commands.scoreboard.players.name.tooLong", new Object[]{var9, 40});
      } else {
         Score var11 = var5.getValueFromObjective(var6, var7);
         if (!var5.entityHasObjective(var9, var10)) {
            throw new CommandException("commands.scoreboard.players.operation.notFound", new Object[]{var10.B(), var9});
         } else {
            Score var12 = var5.getValueFromObjective(var9, var10);
            if (var8.equals("+=")) {
               var11.setScorePoints(var11.getScorePoints() + var12.getScorePoints());
            } else if (var8.equals("-=")) {
               var11.setScorePoints(var11.getScorePoints() - var12.getScorePoints());
            } else if (var8.equals("*=")) {
               var11.setScorePoints(var11.getScorePoints() * var12.getScorePoints());
            } else if (var8.equals("/=")) {
               if (var12.getScorePoints() != 0) {
                  var11.setScorePoints(var11.getScorePoints() / var12.getScorePoints());
               }
            } else if (var8.equals("%=")) {
               if (var12.getScorePoints() != 0) {
                  var11.setScorePoints(var11.getScorePoints() % var12.getScorePoints());
               }
            } else if (var8.equals("=")) {
               var11.setScorePoints(var12.getScorePoints());
            } else if (var8.equals("<")) {
               var11.setScorePoints(Math.min(var11.getScorePoints(), var12.getScorePoints()));
            } else if (var8.equals(">")) {
               var11.setScorePoints(Math.max(var11.getScorePoints(), var12.getScorePoints()));
            } else {
               if (!var8.equals("><")) {
                  throw new CommandException("commands.scoreboard.players.operation.invalidOperation", new Object[]{var8});
               }

               int var13 = var11.getScorePoints();
               var11.setScorePoints(var12.getScorePoints());
               var12.setScorePoints(var13);
            }

            notifyOperators(var1, this, "commands.scoreboard.players.operation.success", new Object[0]);
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      if (var2.length == 1) {
         return getListOfStringsMatchingLastWord(var2, new String[]{"objectives", "players", "teams"});
      } else {
         if (var2[0].equalsIgnoreCase("objectives")) {
            if (var2.length == 2) {
               return getListOfStringsMatchingLastWord(var2, new String[]{"list", "add", "remove", "setdisplay"});
            }

            if (var2[1].equalsIgnoreCase("add")) {
               if (var2.length == 4) {
                  Set var4 = IScoreObjectiveCriteria.INSTANCES.keySet();
                  return getListOfStringsMatchingLastWord(var2, var4);
               }
            } else if (var2[1].equalsIgnoreCase("remove")) {
               if (var2.length == 3) {
                  return getListOfStringsMatchingLastWord(var2, this.l(false));
               }
            } else if (var2[1].equalsIgnoreCase("setdisplay")) {
               if (var2.length == 3) {
                  return getListOfStringsMatchingLastWord(var2, Scoreboard.getDisplaySlotStrings());
               }

               if (var2.length == 4) {
                  return getListOfStringsMatchingLastWord(var2, this.l(false));
               }
            }
         } else if (var2[0].equalsIgnoreCase("players")) {
            if (var2.length == 2) {
               return getListOfStringsMatchingLastWord(var2, new String[]{"set", "add", "remove", "reset", "list", "enable", "test", "operation"});
            }

            if (!var2[1].equalsIgnoreCase("set") && !var2[1].equalsIgnoreCase("add") && !var2[1].equalsIgnoreCase("remove") && !var2[1].equalsIgnoreCase("reset")) {
               if (var2[1].equalsIgnoreCase("enable")) {
                  if (var2.length == 3) {
                     return getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames());
                  }

                  if (var2.length == 4) {
                     return getListOfStringsMatchingLastWord(var2, this.Y());
                  }
               } else if (!var2[1].equalsIgnoreCase("list") && !var2[1].equalsIgnoreCase("test")) {
                  if (var2[1].equalsIgnoreCase("operation")) {
                     if (var2.length == 3) {
                        return getListOfStringsMatchingLastWord(var2, this.getScoreboard().getObjectiveNames());
                     }

                     if (var2.length == 4) {
                        return getListOfStringsMatchingLastWord(var2, this.l(true));
                     }

                     if (var2.length == 5) {
                        return getListOfStringsMatchingLastWord(var2, new String[]{"+=", "-=", "*=", "/=", "%=", "=", "<", ">", "><"});
                     }

                     if (var2.length == 6) {
                        return getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames());
                     }

                     if (var2.length == 7) {
                        return getListOfStringsMatchingLastWord(var2, this.l(false));
                     }
                  }
               } else {
                  if (var2.length == 3) {
                     return getListOfStringsMatchingLastWord(var2, this.getScoreboard().getObjectiveNames());
                  }

                  if (var2.length == 4 && var2[1].equalsIgnoreCase("test")) {
                     return getListOfStringsMatchingLastWord(var2, this.l(false));
                  }
               }
            } else {
               if (var2.length == 3) {
                  return getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames());
               }

               if (var2.length == 4) {
                  return getListOfStringsMatchingLastWord(var2, this.l(true));
               }
            }
         } else if (var2[0].equalsIgnoreCase("teams")) {
            if (var2.length == 2) {
               return getListOfStringsMatchingLastWord(var2, new String[]{"add", "remove", "join", "leave", "empty", "list", "option"});
            }

            if (var2[1].equalsIgnoreCase("join")) {
               if (var2.length == 3) {
                  return getListOfStringsMatchingLastWord(var2, this.getScoreboard().getTeamNames());
               }

               if (var2.length >= 4) {
                  return getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames());
               }
            } else {
               if (var2[1].equalsIgnoreCase("leave")) {
                  return getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames());
               }

               if (!var2[1].equalsIgnoreCase("empty") && !var2[1].equalsIgnoreCase("list") && !var2[1].equalsIgnoreCase("remove")) {
                  if (var2[1].equalsIgnoreCase("option")) {
                     if (var2.length == 3) {
                        return getListOfStringsMatchingLastWord(var2, this.getScoreboard().getTeamNames());
                     }

                     if (var2.length == 4) {
                        return getListOfStringsMatchingLastWord(var2, new String[]{"color", "friendlyfire", "seeFriendlyInvisibles", "nametagVisibility", "deathMessageVisibility"});
                     }

                     if (var2.length == 5) {
                        if (var2[3].equalsIgnoreCase("color")) {
                           return getListOfStringsMatchingLastWord(var2, EnumChatFormatting.getValidValues(true, false));
                        }

                        if (var2[3].equalsIgnoreCase("nametagVisibility") || var2[3].equalsIgnoreCase("deathMessageVisibility")) {
                           return getListOfStringsMatchingLastWord(var2, Team$EnumVisible.m());
                        }

                        if (var2[3].equalsIgnoreCase("friendlyfire") || var2[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                           return getListOfStringsMatchingLastWord(var2, new String[]{"true", "false"});
                        }
                     }
                  }
               } else if (var2.length == 3) {
                  return getListOfStringsMatchingLastWord(var2, this.getScoreboard().getTeamNames());
               }
            }
         }

         return null;
      }
   }

   public List l(boolean var1) {
      Collection var3 = this.getScoreboard().getScoreObjectives();
      ArrayList var4 = Lists.newArrayList();

      for(ScoreObjective var6 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(var3)) {
         if (!var1 || !var6.getCriteria().isReadOnly()) {
            var4.add(var6.B());
         }
      }

      return var4;
   }

   public List Y() {
      Collection var2 = this.getScoreboard().getScoreObjectives();
      ArrayList var3 = Lists.newArrayList();

      for(ScoreObjective var5 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(var2)) {
         if (var5.getCriteria() == IScoreObjectiveCriteria.TRIGGER) {
            var3.add(var5.B());
         }
      }

      return var3;
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return !var1[0].equalsIgnoreCase("players") ? (var1[0].equalsIgnoreCase("teams") ? var2 == 2 : false) : (var1.length > 1 && var1[1].equalsIgnoreCase("operation") ? var2 == 2 || var2 == 5 : var2 == 2);
   }
}
