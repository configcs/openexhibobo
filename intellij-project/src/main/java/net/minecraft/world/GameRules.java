package net.minecraft.world;

import java.util.Set;
import java.util.TreeMap;
import net.minecraft.nbt.NBTTagCompound;

public class GameRules {
   public TreeMap theGameRules = new TreeMap();

   public GameRules() {
      this.addGameRule("doFireTick", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("mobGriefing", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("keepInventory", "false", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("doMobSpawning", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("doMobLoot", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("doTileDrops", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("doEntityDrops", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("commandBlockOutput", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("naturalRegeneration", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("doDaylightCycle", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("logAdminCommands", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("showDeathMessages", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("randomTickSpeed", "3", GameRules$ValueType.NUMERICAL_VALUE);
      this.addGameRule("sendCommandFeedback", "true", GameRules$ValueType.BOOLEAN_VALUE);
      this.addGameRule("reducedDebugInfo", "false", GameRules$ValueType.BOOLEAN_VALUE);
   }

   public void addGameRule(String var1, String var2, GameRules$ValueType var3) {
      this.theGameRules.put(var1, new GameRules$Value(var2, var3));
   }

   public void setOrCreateGameRule(String var1, String var2) {
      GameRules$Value var4 = (GameRules$Value)this.theGameRules.get(var1);
      if (var4 != null) {
         var4.setValue(var2);
      }

      this.addGameRule(var1, var2, GameRules$ValueType.ANY_VALUE);
   }

   public String getString(String var1) {
      GameRules$Value var2 = (GameRules$Value)this.theGameRules.get(var1);
      return var2 != null ? var2.getString() : "";
   }

   public boolean getBoolean(String var1) {
      GameRules$Value var2 = (GameRules$Value)this.theGameRules.get(var1);
      return var2 != null ? var2.getBoolean() : false;
   }

   public int getInt(String var1) {
      GameRules$Value var2 = (GameRules$Value)this.theGameRules.get(var1);
      return var2 != null ? var2.getInt() : 0;
   }

   public NBTTagCompound writeToNBT() {
      NBTTagCompound var2 = new NBTTagCompound();

      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(this.theGameRules.keySet())) {
         GameRules$Value var5 = (GameRules$Value)this.theGameRules.get(var4);
         var2.setString(var4, var5.getString());
      }

      return var2;
   }

   public void readFromNBT(NBTTagCompound var1) {
      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(var1.getKeySet())) {
         String var5 = var1.getString(var4);
         this.setOrCreateGameRule(var4, var5);
      }

   }

   public String[] getRules() {
      Set var1 = this.theGameRules.keySet();
      return (String[])var1.toArray(new String[var1.size()]);
   }

   public boolean hasRule(String var1) {
      return this.theGameRules.containsKey(var1);
   }

   public boolean areSameType(String var1, GameRules$ValueType var2) {
      GameRules$Value var3 = (GameRules$Value)this.theGameRules.get(var1);
      return var3 != null && (var3.getType() == var2 || var2 == GameRules$ValueType.ANY_VALUE);
   }
}
