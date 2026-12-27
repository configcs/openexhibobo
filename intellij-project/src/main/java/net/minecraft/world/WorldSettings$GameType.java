package net.minecraft.world;

import net.minecraft.entity.player.PlayerCapabilities;

public enum WorldSettings$GameType {
   NOT_SET(-1, ""),
   SURVIVAL(0, "survival"),
   CREATIVE(1, "creative"),
   ADVENTURE(2, "adventure"),
   SPECTATOR(3, "spectator");

   int id;
   String name;
   public static final WorldSettings$GameType[] $VALUES = k();

   WorldSettings$GameType(int arg2, String arg3) {
      this.id = arg2;
      this.name = arg3;
   }

   public int getID() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public void configurePlayerCapabilities(PlayerCapabilities var1) {
      if (this == CREATIVE) {
         var1.allowFlying = true;
         var1.isCreativeMode = true;
         var1.disableDamage = true;
      } else if (this == SPECTATOR) {
         var1.allowFlying = true;
         var1.isCreativeMode = false;
         var1.disableDamage = true;
         var1.isFlying = true;
      } else {
         var1.allowFlying = false;
         var1.isCreativeMode = false;
         var1.disableDamage = false;
         var1.isFlying = false;
      }

      var1.allowEdit = !this.q();
   }

   public boolean q() {
      return this == ADVENTURE || this == SPECTATOR;
   }

   public boolean isCreative() {
      return this == CREATIVE;
   }

   public boolean R() {
      return this == SURVIVAL || this == ADVENTURE;
   }

   public static WorldSettings$GameType getByID(int var0) {
      for (WorldSettings$GameType var5 : values()) {
         if (var5.id == var0) {
            return var5;
         }
      }

      return SURVIVAL;
   }

   public static WorldSettings$GameType getByName(String var0) {
      WorldSettings$GameType[] var2 = values();
      int var3 = var2.length;
      int var4 = 0;
      if (var4 < var3) {
         WorldSettings$GameType var5 = var2[var4];
         if (var5.name.equals(var0)) {
            return var5;
         }

         var4++;
      }

      return SURVIVAL;
   }

   public static WorldSettings$GameType[] k() {
      return new WorldSettings$GameType[]{NOT_SET, SURVIVAL, CREATIVE, ADVENTURE, SPECTATOR};
   }
}
