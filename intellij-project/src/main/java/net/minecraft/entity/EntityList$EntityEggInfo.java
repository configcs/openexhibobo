package net.minecraft.entity;

import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;

public class EntityList$EntityEggInfo {
   public final int spawnedID;
   public final int primaryColor;
   public final int secondaryColor;
   public final StatBase h;
   public final StatBase H;

   public EntityList$EntityEggInfo(int var1, int var2, int var3) {
      this.spawnedID = var1;
      this.primaryColor = var2;
      this.secondaryColor = var3;
      this.h = StatList.getStatKillEntity(this);
      this.H = StatList.getStatEntityKilledBy(this);
   }
}
