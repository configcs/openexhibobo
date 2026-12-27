package net.minecraft.command;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

public class CommandResultStats {
   public static final int NUM_RESULT_TYPES = CommandResultStats$Type.values().length;
   public static final String[] STRING_RESULT_TYPES;
   public String[] entitiesID;
   public String[] objectives;

   public CommandResultStats() {
      this.entitiesID = STRING_RESULT_TYPES;
      this.objectives = STRING_RESULT_TYPES;
   }

   public void setCommandStatScore(ICommandSender var1, CommandResultStats$Type var2, int var3) {
      String var4 = this.entitiesID[var2.getTypeID()];
      if (var4 != null) {
         CommandResultStats$1 var5 = new CommandResultStats$1(this, var1);

         String var6;
         try {
            var6 = CommandBase.getEntityName(var5, var4);
         } catch (EntityNotFoundException var11) {
            return;
         }

         String var7 = this.objectives[var2.getTypeID()];
         if (var7 != null) {
            Scoreboard var8 = var1.getEntityWorld().getScoreboard();
            ScoreObjective var9 = var8.getObjective(var7);
            if (var9 != null && var8.entityHasObjective(var6, var9)) {
               Score var10 = var8.getValueFromObjective(var6, var9);
               var10.setScorePoints(var3);
            }
         }
      }

   }

   public void readStatsFromNBT(NBTTagCompound var1) {
      if (var1.hasKey("CommandStats", 10)) {
         NBTTagCompound var3 = var1.getCompoundTag("CommandStats");
         CommandResultStats$Type[] var4 = CommandResultStats$Type.values();
         int var5 = var4.length;
         int var6 = 0;
         if (var6 < var5) {
            CommandResultStats$Type var7 = var4[var6];
            String var10000 = var7.getTypeName();
            String var8 = var10000 + "Name";
            var10000 = var7.getTypeName();
            String var9 = var10000 + "Objective";
            if (var3.hasKey(var8, 8) && var3.hasKey(var9, 8)) {
               String var10 = var3.getString(var8);
               String var11 = var3.getString(var9);
               setScoreBoardStat(this, var7, var10, var11);
            }

            ++var6;
         }
      }

   }

   public void writeStatsToNBT(NBTTagCompound var1) {
      NBTTagCompound var3 = new NBTTagCompound();
      CommandResultStats$Type[] var4 = CommandResultStats$Type.values();
      int var5 = var4.length;
      int var6 = 0;
      if (var6 < var5) {
         CommandResultStats$Type var7 = var4[var6];
         String var8 = this.entitiesID[var7.getTypeID()];
         String var9 = this.objectives[var7.getTypeID()];
         if (var8 != null && var9 != null) {
            var3.setString(var7.getTypeName() + "Name", var8);
            var3.setString(var7.getTypeName() + "Objective", var9);
         }

         ++var6;
      }

      if (!var3.hasNoTags()) {
         var1.setTag("CommandStats", var3);
      }

   }

   public static void setScoreBoardStat(CommandResultStats var0, CommandResultStats$Type var1, String var2, String var3) {
      if (var2 != null && var2.length() != 0 && var3 != null && var3.length() != 0) {
         if (var0.entitiesID == STRING_RESULT_TYPES || var0.objectives == STRING_RESULT_TYPES) {
            var0.entitiesID = new String[NUM_RESULT_TYPES];
            var0.objectives = new String[NUM_RESULT_TYPES];
         }

         var0.entitiesID[var1.getTypeID()] = var2;
         var0.objectives[var1.getTypeID()] = var3;
      }

      removeScoreBoardStat(var0, var1);
   }

   public static void removeScoreBoardStat(CommandResultStats var0, CommandResultStats$Type var1) {
      if (var0.entitiesID != STRING_RESULT_TYPES && var0.objectives != STRING_RESULT_TYPES) {
         var0.entitiesID[var1.getTypeID()] = null;
         var0.objectives[var1.getTypeID()] = null;
         boolean var3 = true;
         CommandResultStats$Type[] var4 = CommandResultStats$Type.values();
         int var5 = var4.length;
         int var6 = 0;
         if (var6 < var5) {
            CommandResultStats$Type var7 = var4[var6];
            if (var0.entitiesID[var7.getTypeID()] != null && var0.objectives[var7.getTypeID()] != null) {
               var3 = false;
            }

            ++var6;
         }

         if (var3) {
            var0.entitiesID = STRING_RESULT_TYPES;
            var0.objectives = STRING_RESULT_TYPES;
         }
      }

   }

   public void addAllStats(CommandResultStats var1) {
      CommandResultStats$Type[] var3 = CommandResultStats$Type.values();
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         CommandResultStats$Type var6 = var3[var5];
         setScoreBoardStat(this, var6, var1.entitiesID[var6.getTypeID()], var1.objectives[var6.getTypeID()]);
         ++var5;
      }

   }

   static {
      STRING_RESULT_TYPES = new String[NUM_RESULT_TYPES];
   }
}
