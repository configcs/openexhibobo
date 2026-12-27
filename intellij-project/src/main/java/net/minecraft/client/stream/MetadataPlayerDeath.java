package net.minecraft.client.stream;

import net.minecraft.entity.EntityLivingBase;

public class MetadataPlayerDeath extends Metadata {
   public MetadataPlayerDeath(EntityLivingBase var1, EntityLivingBase var2) {
      super("player_death");
      if (var1 != null) {
         this.S("player", var1.getName());
      }

      if (var2 != null) {
         this.S("killer", var2.getName());
      }

   }
}
