package net.minecraft.world.storage;

import net.minecraft.world.WorldSettings$GameType;

public class SaveFormatComparator implements Comparable {
   public final String fileName;
   public final String N;
   public final long lastTimePlayed;
   public final long G;
   public final boolean Z;
   public final WorldSettings$GameType theEnumGameType;
   public final boolean x;
   public final boolean f;

   public SaveFormatComparator(String var1, String var2, long var3, long var5, WorldSettings$GameType var7, boolean var8, boolean var9, boolean var10) {
      this.fileName = var1;
      this.N = var2;
      this.lastTimePlayed = var3;
      this.G = var5;
      this.theEnumGameType = var7;
      this.Z = var8;
      this.x = var9;
      this.f = var10;
   }

   public String getFileName() {
      return this.fileName;
   }

   public String z() {
      return this.N;
   }

   public long Y() {
      return this.G;
   }

   public boolean w() {
      return this.Z;
   }

   public long getLastTimePlayed() {
      return this.lastTimePlayed;
   }

   public int compareTo(SaveFormatComparator var1) {
      return this.lastTimePlayed < var1.lastTimePlayed ? 1 : (this.lastTimePlayed > var1.lastTimePlayed ? -1 : this.fileName.compareTo(var1.fileName));
   }

   public WorldSettings$GameType getEnumGameType() {
      return this.theEnumGameType;
   }

   public boolean E() {
      return this.x;
   }

   public boolean M() {
      return this.f;
   }

   public int compareTo(Object var1) {
      return this.compareTo((SaveFormatComparator)var1);
   }
}
