package net.minecraft.stats;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent$Action;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class StatBase {
   public final String statId;
   public final IChatComponent statName;
   public boolean isIndependent;
   public final IStatType type;
   public final IScoreObjectiveCriteria objectiveCriteria;
   public Class y;
   public static NumberFormat numberFormat;
   public static IStatType simpleStatType;
   public static DecimalFormat decimalFormat;
   public static IStatType t;
   public static IStatType u;
   public static IStatType n;

   public StatBase(String var1, IChatComponent var2, IStatType var3) {
      this.statId = var1;
      this.statName = var2;
      this.type = var3;
      this.objectiveCriteria = new ObjectiveStat(this);
      IScoreObjectiveCriteria.INSTANCES.put(this.objectiveCriteria.getName(), this.objectiveCriteria);
   }

   public StatBase(String var1, IChatComponent var2) {
      this(var1, var2, simpleStatType);
   }

   public StatBase initIndependentStat() {
      this.isIndependent = true;
      return this;
   }

   public StatBase registerStat() {
      if (StatList.oneShotStats.containsKey(this.statId)) {
         String var10002 = String.valueOf(((StatBase)StatList.oneShotStats.get(this.statId)).statName);
         String var10003 = String.valueOf(this.statName);
         String var1 = this.statId;
         String var2 = var10003;
         String var3 = var10002;
         throw new RuntimeException("Duplicate stat id: \"" + var3 + "\" and \"" + var2 + "\" at id " + var1);
      } else {
         StatList.allStats.add(this);
         StatList.oneShotStats.put(this.statId, this);
         return this;
      }
   }

   public boolean isAchievement() {
      return false;
   }

   public String format(int var1) {
      return this.type.format(var1);
   }

   public IChatComponent getStatName() {
      IChatComponent var1 = this.statName.createCopy();
      var1.getChatStyle().setColor(EnumChatFormatting.GRAY);
      var1.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent$Action.SHOW_ACHIEVEMENT, new ChatComponentText(this.statId)));
      return var1;
   }

   public IChatComponent createChatComponent() {
      IChatComponent var1 = this.getStatName();
      IChatComponent var2 = (new ChatComponentText("[")).appendSibling(var1).appendText("]");
      var2.setChatStyle(var1.getChatStyle());
      return var2;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         StatBase var2 = (StatBase)var1;
         return this.statId.equals(var2.statId);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.statId.hashCode();
   }

   public String toString() {
      String var10000 = this.statId;
      String var10001 = String.valueOf(this.statName);
      boolean var10002 = this.isIndependent;
      String var10003 = String.valueOf(this.type);
      String var1 = String.valueOf(this.objectiveCriteria);
      String var2 = var10003;
      boolean var3 = var10002;
      String var4 = var10001;
      String var5 = var10000;
      return "Stat{id=" + var5 + ", nameId=" + var4 + ", awardLocallyOnly=" + var3 + ", formatter=" + var2 + ", objectiveCriteria=" + var1 + "}";
   }

   public IScoreObjectiveCriteria getCriteria() {
      return this.objectiveCriteria;
   }

   public Class x() {
      return this.y;
   }

   public StatBase C(Class var1) {
      this.y = var1;
      return this;
   }

   static {
      numberFormat = NumberFormat.getIntegerInstance(Locale.US);
      simpleStatType = new StatBase$1();
      decimalFormat = new DecimalFormat("########0.00");
      t = new StatBase$2();
      u = new StatBase$3();
      n = new StatBase$4();
   }
}
