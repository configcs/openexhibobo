package net.minecraft.scoreboard;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.minecraft.util.EnumChatFormatting;

public class ScorePlayerTeam extends Team {
   public final Scoreboard theScoreboard;
   public final String registeredName;
   public final Set membershipSet = Sets.newHashSet();
   public String teamNameSPT;
   public String namePrefixSPT = "";
   public String colorSuffix = "";
   public boolean U = true;
   public boolean L = true;
   public Team$EnumVisible c;
   public Team$EnumVisible a;
   public EnumChatFormatting chatFormat;

   public ScorePlayerTeam(Scoreboard var1, String var2) {
      this.c = Team$EnumVisible.ALWAYS;
      this.a = Team$EnumVisible.ALWAYS;
      this.chatFormat = EnumChatFormatting.RESET;
      this.theScoreboard = var1;
      this.registeredName = var2;
      this.teamNameSPT = var2;
   }

   public String getRegisteredName() {
      return this.registeredName;
   }

   public String getTeamName() {
      return this.teamNameSPT;
   }

   public void setTeamName(String var1) {
      if (var1 == null) {
         throw new IllegalArgumentException("Name cannot be null");
      } else {
         this.teamNameSPT = var1;
         this.theScoreboard.S(this);
      }
   }

   public Collection getMembershipCollection() {
      return this.membershipSet;
   }

   public String getColorPrefix() {
      return this.namePrefixSPT;
   }

   public void setNamePrefix(String var1) {
      if (var1 == null) {
         throw new IllegalArgumentException("Prefix cannot be null");
      } else {
         this.namePrefixSPT = var1;
         this.theScoreboard.S(this);
      }
   }

   public String getColorSuffix() {
      return this.colorSuffix;
   }

   public void setNameSuffix(String var1) {
      this.colorSuffix = var1;
      this.theScoreboard.S(this);
   }

   public String formatString(String var1) {
      return this.getColorPrefix() + var1 + this.getColorSuffix();
   }

   public static String formatPlayerName(Team var0, String var1) {
      return var0 == null ? var1 : var0.formatString(var1);
   }

   public boolean q() {
      return this.U;
   }

   public void C(boolean var1) {
      this.U = var1;
      this.theScoreboard.S(this);
   }

   public boolean N() {
      return this.L;
   }

   public void J(boolean var1) {
      this.L = var1;
      this.theScoreboard.S(this);
   }

   public Team$EnumVisible L() {
      return this.c;
   }

   public Team$EnumVisible r() {
      return this.a;
   }

   public void k(Team$EnumVisible var1) {
      this.c = var1;
      this.theScoreboard.S(this);
   }

   public void I(Team$EnumVisible var1) {
      this.a = var1;
      this.theScoreboard.S(this);
   }

   public int r2() {
      int var1 = 0;
      if (this.q()) {
         var1 |= 1;
      }

      if (this.N()) {
         var1 |= 2;
      }

      return var1;
   }

   public void T(int var1) {
      this.C((var1 & 1) > 0);
      this.J((var1 & 2) > 0);
   }

   public void setChatFormat(EnumChatFormatting var1) {
      this.chatFormat = var1;
   }

   public EnumChatFormatting getChatFormat() {
      return this.chatFormat;
   }
}
