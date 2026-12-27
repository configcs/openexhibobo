package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;

public class Scoreboard {
   public final Map scoreObjectives = Maps.newHashMap();
   public final Map scoreObjectiveCriterias = Maps.newHashMap();
   public final Map entitiesScoreObjectives = Maps.newHashMap();
   public final ScoreObjective[] objectiveDisplaySlots = new ScoreObjective[19];
   public final Map teams = Maps.newHashMap();
   public final Map teamMemberships = Maps.newHashMap();
   public static String[] a = null;

   public ScoreObjective getObjective(String var1) {
      return (ScoreObjective)this.scoreObjectives.get(var1);
   }

   public ScoreObjective addScoreObjective(String var1, IScoreObjectiveCriteria var2) {
      if (var1.length() > 16) {
         throw new IllegalArgumentException("The objective name '" + var1 + "' is too long!");
      } else {
         ScoreObjective var4 = this.getObjective(var1);
         if (var4 != null) {
            throw new IllegalArgumentException("An objective with the name '" + var1 + "' already exists!");
         } else {
            var4 = new ScoreObjective(this, var1, var2);
            Object var5 = (List)this.scoreObjectiveCriterias.get(var2);
            if (var5 == null) {
               var5 = Lists.newArrayList();
               this.scoreObjectiveCriterias.put(var2, var5);
            }

            ((List)var5).add(var4);
            this.scoreObjectives.put(var1, var4);
            this.onScoreObjectiveAdded(var4);
            return var4;
         }
      }
   }

   public Collection getObjectivesFromCriteria(IScoreObjectiveCriteria var1) {
      Collection var2 = (Collection)this.scoreObjectiveCriterias.get(var1);
      return var2 == null ? Lists.newArrayList() : Lists.newArrayList(var2);
   }

   public boolean entityHasObjective(String var1, ScoreObjective var2) {
      Map var3 = (Map)this.entitiesScoreObjectives.get(var1);
      if (var3 == null) {
         return false;
      } else {
         Score var4 = (Score)var3.get(var2);
         return var4 != null;
      }
   }

   public Score getValueFromObjective(String var1, ScoreObjective var2) {
      if (var1.length() > 40) {
         throw new IllegalArgumentException("The player name '" + var1 + "' is too long!");
      } else {
         Object var3 = (Map)this.entitiesScoreObjectives.get(var1);
         if (var3 == null) {
            var3 = Maps.newHashMap();
            this.entitiesScoreObjectives.put(var1, var3);
         }

         Score var4 = (Score)((Map)var3).get(var2);
         if (var4 == null) {
            var4 = new Score(this, var2, var1);
            ((Map)var3).put(var2, var4);
         }

         return var4;
      }
   }

   public Collection getSortedScores(ScoreObjective var1) {
      ArrayList var3 = Lists.newArrayList();
      Iterator var4 = this.entitiesScoreObjectives.values().iterator();
      if (var4.hasNext()) {
         Map var5 = (Map)var4.next();
         Score var6 = (Score)var5.get(var1);
         if (var6 != null) {
            var3.add(var6);
         }
      }

      Collections.sort(var3, Score.scoreComparator);
      return var3;
   }

   public Collection getScoreObjectives() {
      return this.scoreObjectives.values();
   }

   public Collection getObjectiveNames() {
      return this.entitiesScoreObjectives.keySet();
   }

   public void removeObjectiveFromEntity(String var1, ScoreObjective var2) {
      if (var2 == null) {
         Map var4 = (Map)this.entitiesScoreObjectives.remove(var1);
         if (var4 != null) {
            this.c(var1);
         }
      }

      Map var7 = (Map)this.entitiesScoreObjectives.get(var1);
      if (var7 != null) {
         Score var5 = (Score)var7.remove(var2);
         if (var7.size() < 1) {
            Map var6 = (Map)this.entitiesScoreObjectives.remove(var1);
            if (var6 != null) {
               this.c(var1);
            }
         }

         if (var5 != null) {
            this.j(var1, var2);
         }
      }

   }

   public Collection getScores() {
      Collection var2 = this.entitiesScoreObjectives.values();
      ArrayList var3 = Lists.newArrayList();
      Iterator var4 = var2.iterator();
      if (var4.hasNext()) {
         Map var5 = (Map)var4.next();
         var3.addAll(var5.values());
      }

      return var3;
   }

   public Map getObjectivesForEntity(String var1) {
      Object var2 = (Map)this.entitiesScoreObjectives.get(var1);
      if (var2 == null) {
         var2 = Maps.newHashMap();
      }

      return (Map)var2;
   }

   public void removeObjective(ScoreObjective var1) {
      this.scoreObjectives.remove(var1.B());
      int var3 = 0;
      if (var3 < 19) {
         if (this.getObjectiveInDisplaySlot(var3) == var1) {
            this.setObjectiveInDisplaySlot(var3, (ScoreObjective)null);
         }

         ++var3;
      }

      List var7 = (List)this.scoreObjectiveCriterias.get(var1.getCriteria());
      if (var7 != null) {
         var7.remove(var1);
      }

      Iterator var4 = this.entitiesScoreObjectives.values().iterator();
      if (var4.hasNext()) {
         Map var5 = (Map)var4.next();
         var5.remove(var1);
      }

      this.onScoreObjectiveRemoved(var1);
   }

   public void setObjectiveInDisplaySlot(int var1, ScoreObjective var2) {
      this.objectiveDisplaySlots[var1] = var2;
   }

   public ScoreObjective getObjectiveInDisplaySlot(int var1) {
      return this.objectiveDisplaySlots[var1];
   }

   public ScorePlayerTeam getTeam(String var1) {
      return (ScorePlayerTeam)this.teams.get(var1);
   }

   public ScorePlayerTeam createTeam(String var1) {
      if (var1.length() > 16) {
         throw new IllegalArgumentException("The team name '" + var1 + "' is too long!");
      } else {
         ScorePlayerTeam var2 = this.getTeam(var1);
         if (var2 != null) {
            throw new IllegalArgumentException("A team with the name '" + var1 + "' already exists!");
         } else {
            var2 = new ScorePlayerTeam(this, var1);
            this.teams.put(var1, var2);
            this.M(var2);
            return var2;
         }
      }
   }

   public void removeTeam(ScorePlayerTeam var1) {
      if (var1 != null) {
         this.teams.remove(var1.getRegisteredName());
         Iterator var3 = var1.getMembershipCollection().iterator();
         if (var3.hasNext()) {
            String var4 = (String)var3.next();
            this.teamMemberships.remove(var4);
         }

         this.D(var1);
      }
   }

   public boolean addPlayerToTeam(String var1, String var2) {
      if (var1.length() > 40) {
         throw new IllegalArgumentException("The player name '" + var1 + "' is too long!");
      } else if (!this.teams.containsKey(var2)) {
         return false;
      } else {
         ScorePlayerTeam var3 = this.getTeam(var2);
         if (this.getPlayersTeam(var1) != null) {
            this.removePlayerFromTeams(var1);
         }

         this.teamMemberships.put(var1, var3);
         var3.getMembershipCollection().add(var1);
         return true;
      }
   }

   public boolean removePlayerFromTeams(String var1) {
      ScorePlayerTeam var2 = this.getPlayersTeam(var1);
      if (var2 != null) {
         this.removePlayerFromTeam(var1, var2);
         return true;
      } else {
         return false;
      }
   }

   public void removePlayerFromTeam(String var1, ScorePlayerTeam var2) {
      if (this.getPlayersTeam(var1) != var2) {
         throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + var2.getRegisteredName() + "'.");
      } else {
         this.teamMemberships.remove(var1);
         var2.getMembershipCollection().remove(var1);
      }
   }

   public Collection getTeamNames() {
      return this.teams.keySet();
   }

   public Collection getTeams() {
      return this.teams.values();
   }

   public ScorePlayerTeam getPlayersTeam(String var1) {
      return (ScorePlayerTeam)this.teamMemberships.get(var1);
   }

   public void onScoreObjectiveAdded(ScoreObjective var1) {
   }

   public void onObjectiveDisplayNameChanged(ScoreObjective var1) {
   }

   public void onScoreObjectiveRemoved(ScoreObjective var1) {
   }

   public void p(Score var1) {
   }

   public void c(String var1) {
   }

   public void j(String var1, ScoreObjective var2) {
   }

   public void M(ScorePlayerTeam var1) {
   }

   public void S(ScorePlayerTeam var1) {
   }

   public void D(ScorePlayerTeam var1) {
   }

   public static String getObjectiveDisplaySlot(int var0) {
      switch (var0) {
         case 0:
            return "list";
         case 1:
            return "sidebar";
         case 2:
            return "belowName";
         default:
            if (var0 >= 3 && var0 <= 18) {
               EnumChatFormatting var1 = EnumChatFormatting.r(var0 - 3);
               if (var1 != null && var1 != EnumChatFormatting.RESET) {
                  return "sidebar.team." + var1.getFriendlyName();
               }
            }

            return null;
      }
   }

   public static int getObjectiveDisplaySlotNumber(String var0) {
      if (var0.equalsIgnoreCase("list")) {
         return 0;
      } else if (var0.equalsIgnoreCase("sidebar")) {
         return 1;
      } else if (var0.equalsIgnoreCase("belowName")) {
         return 2;
      } else {
         if (var0.startsWith("sidebar.team.")) {
            String var1 = var0.substring("sidebar.team.".length());
            EnumChatFormatting var2 = EnumChatFormatting.getValueByName(var1);
            if (var2 != null && var2.getColorIndex() >= 0) {
               return var2.getColorIndex() + 3;
            }
         }

         return -1;
      }
   }

   public static String[] getDisplaySlotStrings() {
      if (a == null) {
         a = new String[19];
         int var1 = 0;
         if (var1 < 19) {
            a[var1] = getObjectiveDisplaySlot(var1);
            ++var1;
         }
      }

      return a;
   }

   public void g(Entity var1) {
      if (var1 != null && !(var1 instanceof EntityPlayer) && !var1.isEntityAlive()) {
         String var2 = var1.getUniqueID().toString();
         this.removeObjectiveFromEntity(var2, (ScoreObjective)null);
         this.removePlayerFromTeams(var2);
      }

   }
}
