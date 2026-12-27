package net.minecraft.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWaterMob;

public enum EnumCreatureType {
   MONSTER(IMob.class, 70, Material.air, false, false),
   CREATURE(EntityAnimal.class, 10, Material.air, true, true),
   AMBIENT(EntityAmbientCreature.class, 15, Material.air, true, false),
   WATER_CREATURE(EntityWaterMob.class, 5, Material.water, true, false);

   public final Class creatureClass;
   public final int maxNumberOfCreature;
   public final Material creatureMaterial;
   public final boolean k;
   public final boolean l;

   EnumCreatureType(Class arg2, int arg3, Material arg4, boolean arg5, boolean arg6) {
      this.creatureClass = arg2;
      this.maxNumberOfCreature = arg3;
      this.creatureMaterial = arg4;
      this.k = arg5;
      this.l = arg6;
   }

   public Class getCreatureClass() {
      return this.creatureClass;
   }

   public int getMaxNumberOfCreature() {
      return this.maxNumberOfCreature;
   }

   public boolean o() {
      return this.k;
   }

   public boolean c() {
      return this.l;
   }
}
