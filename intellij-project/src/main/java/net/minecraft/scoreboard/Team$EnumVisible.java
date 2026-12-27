package net.minecraft.scoreboard;

import com.google.common.collect.Maps;
import java.util.Map;

public enum Team$EnumVisible {
   ALWAYS("always", 0),
   NEVER("never", 1),
   HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
   HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

   public static Map R = Maps.newHashMap();
   public final String internalName;
   public final int id;
   public static final Team$EnumVisible[] $VALUES = y();

   public static String[] m() {
      return (String[]) R.keySet().toArray(new String[R.size()]);
   }

   public static Team$EnumVisible t(String var0) {
      return (Team$EnumVisible)R.get(var0);
   }

   Team$EnumVisible(String arg2, int arg3) {
      this.internalName = arg2;
      this.id = arg3;
   }

   public static Team$EnumVisible[] y() {
      return new Team$EnumVisible[]{ALWAYS, NEVER, HIDE_FOR_OTHER_TEAMS, HIDE_FOR_OWN_TEAM};
   }

   static {
      for (Team$EnumVisible var9 : values()) {
         R.put(var9.internalName, var9);
      }
   }
}
