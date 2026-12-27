package net.minecraft.scoreboard;

import java.util.Iterator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.WorldSavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScoreboardSaveData extends WorldSavedData {
   public static final Logger logger = LogManager.getLogger();
   public Scoreboard theScoreboard;
   public NBTTagCompound delayedInitNbt;

   public ScoreboardSaveData() {
      this("scoreboard");
   }

   public ScoreboardSaveData(String var1) {
      super(var1);
   }

   public void setScoreboard(Scoreboard var1) {
      this.theScoreboard = var1;
      if (this.delayedInitNbt != null) {
         this.readFromNBT(this.delayedInitNbt);
      }

   }

   public void readFromNBT(NBTTagCompound var1) {
      if (this.theScoreboard == null) {
         this.delayedInitNbt = var1;
      }

      this.readObjectives(var1.getTagList("Objectives", 10));
      this.readScores(var1.getTagList("PlayerScores", 10));
      if (var1.hasKey("DisplaySlots", 10)) {
         this.readDisplayConfig(var1.getCompoundTag("DisplaySlots"));
      }

      if (var1.hasKey("Teams", 9)) {
         this.readTeams(var1.getTagList("Teams", 10));
      }

   }

   public void readTeams(NBTTagList var1) {
      int var3 = 0;
      if (var3 < var1.tagCount()) {
         NBTTagCompound var4 = var1.getCompoundTagAt(var3);
         String var5 = var4.getString("Name");
         if (var5.length() > 16) {
            var5 = var5.substring(0, 16);
         }

         ScorePlayerTeam var6 = this.theScoreboard.createTeam(var5);
         String var7 = var4.getString("DisplayName");
         if (var7.length() > 32) {
            var7 = var7.substring(0, 32);
         }

         var6.setTeamName(var7);
         if (var4.hasKey("TeamColor", 8)) {
            var6.setChatFormat(EnumChatFormatting.getValueByName(var4.getString("TeamColor")));
         }

         var6.setNamePrefix(var4.getString("Prefix"));
         var6.setNameSuffix(var4.getString("Suffix"));
         if (var4.hasKey("AllowFriendlyFire", 99)) {
            var6.C(var4.getBoolean("AllowFriendlyFire"));
         }

         if (var4.hasKey("SeeFriendlyInvisibles", 99)) {
            var6.J(var4.getBoolean("SeeFriendlyInvisibles"));
         }

         if (var4.hasKey("NameTagVisibility", 8)) {
            Team$EnumVisible var8 = Team$EnumVisible.t(var4.getString("NameTagVisibility"));
            if (var8 != null) {
               var6.k(var8);
            }
         }

         if (var4.hasKey("DeathMessageVisibility", 8)) {
            Team$EnumVisible var10 = Team$EnumVisible.t(var4.getString("DeathMessageVisibility"));
            if (var10 != null) {
               var6.I(var10);
            }
         }

         this.G(var6, var4.getTagList("Players", 8));
         ++var3;
      }

   }

   public void G(ScorePlayerTeam var1, NBTTagList var2) {
      int var4 = 0;
      if (var4 < var2.tagCount()) {
         this.theScoreboard.addPlayerToTeam(var2.getStringTagAt(var4), var1.getRegisteredName());
         ++var4;
      }

   }

   public void readDisplayConfig(NBTTagCompound var1) {
      int var3 = 0;
      if (var3 < 19) {
         if (var1.hasKey("slot_" + var3, 8)) {
            String var4 = var1.getString("slot_" + var3);
            ScoreObjective var5 = this.theScoreboard.getObjective(var4);
            this.theScoreboard.setObjectiveInDisplaySlot(var3, var5);
         }

         ++var3;
      }

   }

   public void readObjectives(NBTTagList var1) {
      int var3 = 0;
      if (var3 < var1.tagCount()) {
         NBTTagCompound var4 = var1.getCompoundTagAt(var3);
         IScoreObjectiveCriteria var5 = (IScoreObjectiveCriteria)IScoreObjectiveCriteria.INSTANCES.get(var4.getString("CriteriaName"));
         if (var5 != null) {
            String var6 = var4.getString("Name");
            if (var6.length() > 16) {
               var6 = var6.substring(0, 16);
            }

            ScoreObjective var7 = this.theScoreboard.addScoreObjective(var6, var5);
            var7.setDisplayName(var4.getString("DisplayName"));
            var7.setRenderType(IScoreObjectiveCriteria$EnumRenderType.f(var4.getString("RenderType")));
         }

         ++var3;
      }

   }

   public void readScores(NBTTagList var1) {
      int var3 = 0;
      if (var3 < var1.tagCount()) {
         NBTTagCompound var4 = var1.getCompoundTagAt(var3);
         ScoreObjective var5 = this.theScoreboard.getObjective(var4.getString("Objective"));
         String var6 = var4.getString("Name");
         if (var6.length() > 40) {
            var6 = var6.substring(0, 40);
         }

         Score var7 = this.theScoreboard.getValueFromObjective(var6, var5);
         var7.setScorePoints(var4.getInteger("Score"));
         if (var4.hasKey("Locked")) {
            var7.setLocked(var4.getBoolean("Locked"));
         }

         ++var3;
      }

   }

   public void writeToNBT(NBTTagCompound var1) {
      if (this.theScoreboard == null) {
         logger.warn("Tried to save scoreboard without having a scoreboard...");
      }

      var1.setTag("Objectives", this.objectivesToNbt());
      var1.setTag("PlayerScores", this.scoresToNbt());
      var1.setTag("Teams", this.O());
      this.G(var1);
   }

   public NBTTagList O() {
      NBTTagList var2 = new NBTTagList();
      Iterator var3 = this.theScoreboard.getTeams().iterator();
      if (var3.hasNext()) {
         ScorePlayerTeam var4 = (ScorePlayerTeam)var3.next();
         NBTTagCompound var5 = new NBTTagCompound();
         var5.setString("Name", var4.getRegisteredName());
         var5.setString("DisplayName", var4.getTeamName());
         if (var4.getChatFormat().getColorIndex() >= 0) {
            var5.setString("TeamColor", var4.getChatFormat().getFriendlyName());
         }

         var5.setString("Prefix", var4.getColorPrefix());
         var5.setString("Suffix", var4.getColorSuffix());
         var5.setBoolean("AllowFriendlyFire", var4.q());
         var5.setBoolean("SeeFriendlyInvisibles", var4.N());
         var5.setString("NameTagVisibility", var4.L().internalName);
         var5.setString("DeathMessageVisibility", var4.r().internalName);
         NBTTagList var6 = new NBTTagList();
         Iterator var7 = var4.getMembershipCollection().iterator();
         if (var7.hasNext()) {
            String var8 = (String)var7.next();
            var6.appendTag(new NBTTagString(var8));
         }

         var5.setTag("Players", var6);
         var2.appendTag(var5);
      }

      return var2;
   }

   public void G(NBTTagCompound var1) {
      NBTTagCompound var3 = new NBTTagCompound();
      boolean var4 = false;
      int var5 = 0;
      if (var5 < 19) {
         ScoreObjective var6 = this.theScoreboard.getObjectiveInDisplaySlot(var5);
         if (var6 != null) {
            var3.setString("slot_" + var5, var6.B());
            var4 = true;
         }

         ++var5;
      }

      if (var4) {
         var1.setTag("DisplaySlots", var3);
      }

   }

   public NBTTagList objectivesToNbt() {
      NBTTagList var2 = new NBTTagList();
      Iterator var3 = this.theScoreboard.getScoreObjectives().iterator();
      if (var3.hasNext()) {
         ScoreObjective var4 = (ScoreObjective)var3.next();
         if (var4.getCriteria() != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setString("Name", var4.B());
            var5.setString("CriteriaName", var4.getCriteria().getName());
            var5.setString("DisplayName", var4.getDisplayName());
            var5.setString("RenderType", var4.getRenderType().R());
            var2.appendTag(var5);
         }
      }

      return var2;
   }

   public NBTTagList scoresToNbt() {
      NBTTagList var2 = new NBTTagList();
      Iterator var3 = this.theScoreboard.getScores().iterator();
      if (var3.hasNext()) {
         Score var4 = (Score)var3.next();
         if (var4.getObjective() != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setString("Name", var4.getPlayerName());
            var5.setString("Objective", var4.getObjective().B());
            var5.setInteger("Score", var4.getScorePoints());
            var5.setBoolean("Locked", var4.isLocked());
            var2.appendTag(var5);
         }
      }

      return var2;
   }
}
