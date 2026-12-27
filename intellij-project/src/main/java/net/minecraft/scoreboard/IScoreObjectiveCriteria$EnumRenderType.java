package net.minecraft.scoreboard;

import com.google.common.collect.Maps;
import java.util.Map;

public enum IScoreObjectiveCriteria$EnumRenderType {
   INTEGER("integer"),
   HEARTS("hearts");

   public static final Map w = Maps.newHashMap();
   public final String T;
   public static final IScoreObjectiveCriteria$EnumRenderType[] $VALUES = P();

   IScoreObjectiveCriteria$EnumRenderType(String arg2) {
      this.T = arg2;
   }

   public String R() {
      return this.T;
   }

   public static IScoreObjectiveCriteria$EnumRenderType f(String var0) {
      IScoreObjectiveCriteria$EnumRenderType var1 = (IScoreObjectiveCriteria$EnumRenderType)w.get(var0);
      return var1 == null ? INTEGER : var1;
   }

   public static IScoreObjectiveCriteria$EnumRenderType[] P() {
      return new IScoreObjectiveCriteria$EnumRenderType[]{INTEGER, HEARTS};
   }

   static {
      for (IScoreObjectiveCriteria$EnumRenderType var9 : values()) {
         w.put(var9.R(), var9);
      }
   }
}
