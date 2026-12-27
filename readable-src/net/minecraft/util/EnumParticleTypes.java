package net.minecraft.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Map;

public enum EnumParticleTypes {
   EXPLOSION_NORMAL("explode", 0, true),
   EXPLOSION_LARGE("largeexplode", 1, true),
   EXPLOSION_HUGE("hugeexplosion", 2, true),
   FIREWORKS_SPARK("fireworksSpark", 3, false),
   WATER_BUBBLE("bubble", 4, false),
   WATER_SPLASH("splash", 5, false),
   WATER_WAKE("wake", 6, false),
   SUSPENDED("suspended", 7, false),
   SUSPENDED_DEPTH("depthsuspend", 8, false),
   CRIT("crit", 9, false),
   CRIT_MAGIC("magicCrit", 10, false),
   SMOKE_NORMAL("smoke", 11, false),
   SMOKE_LARGE("largesmoke", 12, false),
   SPELL("spell", 13, false),
   SPELL_INSTANT("instantSpell", 14, false),
   SPELL_MOB("mobSpell", 15, false),
   SPELL_MOB_AMBIENT("mobSpellAmbient", 16, false),
   SPELL_WITCH("witchMagic", 17, false),
   DRIP_WATER("dripWater", 18, false),
   DRIP_LAVA("dripLava", 19, false),
   VILLAGER_ANGRY("angryVillager", 20, false),
   VILLAGER_HAPPY("happyVillager", 21, false),
   TOWN_AURA("townaura", 22, false),
   NOTE("note", 23, false),
   PORTAL("portal", 24, false),
   ENCHANTMENT_TABLE("enchantmenttable", 25, false),
   FLAME("flame", 26, false),
   LAVA("lava", 27, false),
   FOOTSTEP("footstep", 28, false),
   CLOUD("cloud", 29, false),
   REDSTONE("reddust", 30, false),
   SNOWBALL("snowballpoof", 31, false),
   SNOW_SHOVEL("snowshovel", 32, false),
   SLIME("slime", 33, false),
   HEART("heart", 34, false),
   BARRIER("barrier", 35, false),
   ITEM_CRACK("iconcrack_", 36, false, 2),
   BLOCK_CRACK("blockcrack_", 37, false, 1),
   BLOCK_DUST("blockdust_", 38, false, 1),
   WATER_DROP("droplet", 39, false),
   ITEM_TAKE("take", 40, false),
   MOB_APPEARANCE("mobappearance", 41, true);

   public final String particleName;
   public final int Z;
   public final boolean shouldIgnoreRange;
   public final int argumentCount;
   public static final Map PARTICLES = Maps.newHashMap();
   public static final String[] PARTICLE_NAMES;

   EnumParticleTypes(String arg2, int arg3, boolean arg4, int arg5) {
      this.particleName = arg2;
      this.Z = arg3;
      this.shouldIgnoreRange = arg4;
      this.argumentCount = arg5;
   }

   EnumParticleTypes(String arg2, int arg3, boolean arg4) {
      this(arg2, arg3, arg4, 0);
   }

   public static String[] getParticleNames() {
      return PARTICLE_NAMES;
   }

   public String getParticleName() {
      return this.particleName;
   }

   public int U() {
      return this.Z;
   }

   public int getArgumentCount() {
      return this.argumentCount;
   }

   public boolean getShouldIgnoreRange() {
      return this.shouldIgnoreRange;
   }

   public boolean hasArguments() {
      return this.argumentCount > 0;
   }

   public static EnumParticleTypes getParticleFromId(int var0) {
      return (EnumParticleTypes)PARTICLES.get(var0);
   }

   static {
      ArrayList var6 = Lists.newArrayList();

      for (EnumParticleTypes var10 : values()) {
         PARTICLES.put(var10.U(), var10);
         if (!var10.getParticleName().endsWith("_")) {
            var6.add(var10.getParticleName());
         }
      }

      PARTICLE_NAMES = (String[]) var6.toArray(new String[var6.size()]);
   }
}
