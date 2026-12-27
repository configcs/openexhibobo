package net.minecraft.scoreboard;

import java.util.Collection;

public abstract class Team {
   public boolean isSameTeam(Team var1) {
      return var1 == null ? false : this == var1;
   }

   public abstract String getRegisteredName();

   public abstract String formatString(String var1);

   public abstract boolean N();

   public abstract boolean q();

   public abstract Team$EnumVisible L();

   public abstract Collection getMembershipCollection();

   public abstract Team$EnumVisible r();
}
