package net.minecraft.client.stream;

import net.minecraft.entity.EntityLivingBase;

public class MetadataCombat extends Metadata {
   public MetadataCombat(EntityLivingBase var1, EntityLivingBase var2) {
      super("player_combat");
      this.S("player", var1.getName());
      if (var2 != null) {
         this.S("primary_opponent", var2.getName());
      }

      if (var2 != null) {
         this.H("Combat between " + var1.getName() + " and " + var2.getName());
      } else {
         this.H("Combat between " + var1.getName() + " and others");
      }

   }
}
