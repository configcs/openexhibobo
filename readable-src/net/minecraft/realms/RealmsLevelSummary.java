package net.minecraft.realms;

import net.minecraft.world.storage.SaveFormatComparator;

public class RealmsLevelSummary implements Comparable {
   public SaveFormatComparator levelSummary;

   public RealmsLevelSummary(SaveFormatComparator var1) {
      this.levelSummary = var1;
   }

   public int getGameMode() {
      return this.levelSummary.getEnumGameType().getID();
   }

   public String getLevelId() {
      return this.levelSummary.getFileName();
   }

   public boolean v() {
      return this.levelSummary.M();
   }

   public boolean n() {
      return this.levelSummary.E();
   }

   public boolean R() {
      return this.levelSummary.w();
   }

   public String K() {
      return this.levelSummary.z();
   }

   public long getLastPlayed() {
      return this.levelSummary.getLastTimePlayed();
   }

   public int compareTo(SaveFormatComparator var1) {
      return this.levelSummary.compareTo(var1);
   }

   public long C() {
      return this.levelSummary.Y();
   }

   public int compareTo(RealmsLevelSummary var1) {
      return this.levelSummary.getLastTimePlayed() < var1.getLastPlayed() ? 1 : (this.levelSummary.getLastTimePlayed() > var1.getLastPlayed() ? -1 : this.levelSummary.getFileName().compareTo(var1.getLevelId()));
   }

   public int compareTo(Object var1) {
      return this.compareTo((RealmsLevelSummary)var1);
   }
}
