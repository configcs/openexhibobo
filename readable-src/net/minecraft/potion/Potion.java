package net.minecraft.potion;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;

public class Potion {
   public static final Potion[] potionTypes = new Potion[32];
   public static final Map V = Maps.newHashMap();
   public static final Potion B = null;
   public static final Potion moveSpeed;
   public static final Potion moveSlowdown;
   public static final Potion digSpeed;
   public static final Potion digSlowdown;
   public static final Potion damageBoost;
   public static final Potion heal;
   public static final Potion harm;
   public static final Potion jump;
   public static final Potion confusion;
   public static final Potion regeneration;
   public static final Potion resistance;
   public static final Potion fireResistance;
   public static final Potion waterBreathing;
   public static final Potion invisibility;
   public static final Potion blindness;
   public static final Potion nightVision;
   public static final Potion hunger;
   public static final Potion weakness;
   public static final Potion poison;
   public static final Potion wither;
   public static final Potion Q;
   public static final Potion d;
   public static final Potion w;
   public static final Potion D;
   public static final Potion H;
   public static final Potion L;
   public static final Potion a;
   public static final Potion t;
   public static final Potion K;
   public static final Potion G;
   public static final Potion W;
   public final int id;
   public final Map attributeModifierMap = Maps.newHashMap();
   public final boolean isBadEffect;
   public final int I;
   public String name = "";
   public int statusIconIndex = -1;
   public double effectiveness;
   public boolean b;

   public Potion(int var1, ResourceLocation var2, boolean var3, int var4) {
      this.id = var1;
      potionTypes[var1] = this;
      V.put(var2, this);
      this.isBadEffect = var3;
      if (var3) {
         this.effectiveness = (double)0.5F;
      } else {
         this.effectiveness = (double)1.0F;
      }

      this.I = var4;
   }

   public static Potion getPotionFromResourceLocation(String var0) {
      return (Potion)V.get(new ResourceLocation(var0));
   }

   public static Set getPotionLocations() {
      return V.keySet();
   }

   public Potion setIconIndex(int var1, int var2) {
      this.statusIconIndex = var1 + var2 * 8;
      return this;
   }

   public int getId() {
      return this.id;
   }

   public void performEffect(EntityLivingBase var1, int var2) {
      if (this.id == regeneration.id) {
         if (var1.getHealth() < var1.getMaxHealth()) {
            var1.heal(1.0F);
         }
      } else if (this.id == poison.id) {
         if (var1.getHealth() > 1.0F) {
            var1.attackEntityFrom(DamageSource.magic, 1.0F);
         }
      } else if (this.id == wither.id) {
         var1.attackEntityFrom(DamageSource.Q, 1.0F);
      } else if (this.id == hunger.id && var1 instanceof EntityPlayer) {
         ((EntityPlayer)var1).addExhaustion(0.025F * (float)(var2 + 1));
      } else if (this.id == w.id && var1 instanceof EntityPlayer) {
         if (!var1.worldObj.isRemote) {
            ((EntityPlayer)var1).getFoodStats().addStats(var2 + 1, 1.0F);
         }
      } else if ((this.id != heal.id || var1.isEntityUndead()) && (this.id != harm.id || !var1.isEntityUndead())) {
         if (this.id == harm.id && !var1.isEntityUndead() || this.id == heal.id && var1.isEntityUndead()) {
            var1.attackEntityFrom(DamageSource.magic, (float)(6 << var2));
         }
      } else {
         var1.heal((float)Math.max(4 << var2, 0));
      }

   }

   public void affectEntity(Entity var1, Entity var2, EntityLivingBase var3, int var4, double var5) {
      if ((this.id != heal.id || var3.isEntityUndead()) && (this.id != harm.id || !var3.isEntityUndead())) {
         if (this.id == harm.id && !var3.isEntityUndead() || this.id == heal.id && var3.isEntityUndead()) {
            int var9 = (int)(var5 * (double)(6 << var4) + (double)0.5F);
            if (var1 == null) {
               var3.attackEntityFrom(DamageSource.magic, (float)var9);
            } else {
               var3.attackEntityFrom(DamageSource.causeIndirectMagicDamage(var1, var2), (float)var9);
            }
         }
      } else {
         int var8 = (int)(var5 * (double)(4 << var4) + (double)0.5F);
         var3.heal((float)var8);
      }

   }

   public boolean isInstant() {
      return false;
   }

   public boolean isReady(int var1, int var2) {
      if (this.id == regeneration.id) {
         int var5 = 50 >> var2;
         return var5 > 0 ? var1 % var5 == 0 : true;
      } else if (this.id == poison.id) {
         int var4 = 25 >> var2;
         return var4 > 0 ? var1 % var4 == 0 : true;
      } else if (this.id == wither.id) {
         int var3 = 40 >> var2;
         return var3 > 0 ? var1 % var3 == 0 : true;
      } else {
         return this.id == hunger.id;
      }
   }

   public Potion setPotionName(String var1) {
      this.name = var1;
      return this;
   }

   public String getName() {
      return this.name;
   }

   public boolean hasStatusIcon() {
      return this.statusIconIndex >= 0;
   }

   public int getStatusIconIndex() {
      return this.statusIconIndex;
   }

   public boolean isBadEffect() {
      return this.isBadEffect;
   }

   public static String getDurationString(PotionEffect var0) {
      if (var0.getIsPotionDurationMax()) {
         return "**:**";
      } else {
         int var1 = var0.getDuration();
         return StringUtils.ticksToElapsedTime(var1);
      }
   }

   public Potion setEffectiveness(double var1) {
      this.effectiveness = var1;
      return this;
   }

   public double getEffectiveness() {
      return this.effectiveness;
   }

   public boolean E() {
      return this.b;
   }

   public int R() {
      return this.I;
   }

   public Potion registerPotionAttributeModifier(IAttribute var1, String var2, double var3, int var5) {
      AttributeModifier var6 = new AttributeModifier(UUID.fromString(var2), this.getName(), var3, var5);
      this.attributeModifierMap.put(var1, var6);
      return this;
   }

   public Map getAttributeModifierMap() {
      return this.attributeModifierMap;
   }

   public void removeAttributesModifiersFromEntity(EntityLivingBase var1, BaseAttributeMap var2, int var3) {
      for(Map.Entry var6 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.attributeModifierMap.entrySet())) {
         IAttributeInstance var7 = var2.getAttributeInstance((IAttribute)var6.getKey());
         if (var7 != null) {
            var7.removeModifier((AttributeModifier)var6.getValue());
         }
      }

   }

   public void applyAttributesModifiersToEntity(EntityLivingBase var1, BaseAttributeMap var2, int var3) {
      for(Map.Entry var6 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.attributeModifierMap.entrySet())) {
         IAttributeInstance var7 = var2.getAttributeInstance((IAttribute)var6.getKey());
         if (var7 != null) {
            AttributeModifier var8 = (AttributeModifier)var6.getValue();
            var7.removeModifier(var8);
            var7.applyModifier(new AttributeModifier(var8.getID(), this.getName() + " " + var3, this.getAttributeModifierAmount(var3, var8), var8.getOperation()));
         }
      }

   }

   public double getAttributeModifierAmount(int var1, AttributeModifier var2) {
      return var2.getAmount() * (double)(var1 + 1);
   }

   static {
      moveSpeed = (new Potion(1, new ResourceLocation("speed"), false, (int)-5635381547751395386L)).setPotionName("potion.moveSpeed").setIconIndex(0, 0).registerPotionAttributeModifier(SharedMonsterAttributes.movementSpeed, "91AEAA56-376B-4498-935B-2F7F68070635", (double)0.2F, 2);
      moveSlowdown = (new Potion(2, new ResourceLocation("slowness"), true, (int)-5436528569153327999L)).setPotionName("potion.moveSlowdown").setIconIndex(1, 0).registerPotionAttributeModifier(SharedMonsterAttributes.movementSpeed, "7107DE5E-7CE8-4030-940E-514C1F160890", (double)-0.15F, 2);
      digSpeed = (new Potion(3, new ResourceLocation("haste"), false, (int)-9012465533171679165L)).setPotionName("potion.digSpeed").setIconIndex(2, 0).setEffectiveness((double)1.5F);
      digSlowdown = (new Potion(4, new ResourceLocation("mining_fatigue"), true, (int)-4261363038079532521L)).setPotionName("potion.digSlowDown").setIconIndex(3, 0);
      damageBoost = (new PotionAttackDamage(5, new ResourceLocation("strength"), false, (int)-3738405208773680093L)).setPotionName("potion.damageBoost").setIconIndex(4, 0).registerPotionAttributeModifier(SharedMonsterAttributes.attackDamage, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", (double)2.5F, 2);
      heal = (new PotionHealth(6, new ResourceLocation("instant_health"), false, (int)-8300998849058036701L)).setPotionName("potion.heal");
      harm = (new PotionHealth(7, new ResourceLocation("instant_damage"), true, (int)2293832463887305225L)).setPotionName("potion.harm");
      jump = (new Potion(8, new ResourceLocation("jump_boost"), false, (int)4635279961708756812L)).setPotionName("potion.jump").setIconIndex(2, 1);
      confusion = (new Potion(9, new ResourceLocation("nausea"), true, (int)-6700260663789019830L)).setPotionName("potion.confusion").setIconIndex(3, 1).setEffectiveness((double)0.25F);
      regeneration = (new Potion(10, new ResourceLocation("regeneration"), false, (int)5216376723197484203L)).setPotionName("potion.regeneration").setIconIndex(7, 0).setEffectiveness((double)0.25F);
      resistance = (new Potion(11, new ResourceLocation("resistance"), false, (int)232832955970045242L)).setPotionName("potion.resistance").setIconIndex(6, 1);
      fireResistance = (new Potion(12, new ResourceLocation("fire_resistance"), false, (int)-1191840350744569286L)).setPotionName("potion.fireResistance").setIconIndex(7, 1);
      waterBreathing = (new Potion(13, new ResourceLocation("water_breathing"), false, (int)-3234791053186936167L)).setPotionName("potion.waterBreathing").setIconIndex(0, 2);
      invisibility = (new Potion(14, new ResourceLocation("invisibility"), false, (int)-2978163454415764590L)).setPotionName("potion.invisibility").setIconIndex(0, 1);
      blindness = (new Potion(15, new ResourceLocation("blindness"), true, (int)7659033974288621347L)).setPotionName("potion.blindness").setIconIndex(5, 1).setEffectiveness((double)0.25F);
      nightVision = (new Potion(16, new ResourceLocation("night_vision"), false, (int)7357856608201678753L)).setPotionName("potion.nightVision").setIconIndex(4, 1);
      hunger = (new Potion(17, new ResourceLocation("hunger"), true, (int)4297548618595333715L)).setPotionName("potion.hunger").setIconIndex(1, 1);
      weakness = (new PotionAttackDamage(18, new ResourceLocation("weakness"), true, (int)2038523205333306696L)).setPotionName("potion.weakness").setIconIndex(5, 0).registerPotionAttributeModifier(SharedMonsterAttributes.attackDamage, "22653B89-116E-49DC-9B6B-9971489B5BE5", (double)2.0F, 0);
      poison = (new Potion(19, new ResourceLocation("poison"), true, (int)-1674225389241724111L)).setPotionName("potion.poison").setIconIndex(6, 0).setEffectiveness((double)0.25F);
      wither = (new Potion(20, new ResourceLocation("wither"), true, (int)-604586796609361369L)).setPotionName("potion.wither").setIconIndex(1, 2).setEffectiveness((double)0.25F);
      Q = (new PotionHealthBoost(21, new ResourceLocation("health_boost"), false, (int)-7810447892330021597L)).setPotionName("potion.healthBoost").setIconIndex(2, 2).registerPotionAttributeModifier(SharedMonsterAttributes.maxHealth, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", (double)4.0F, 0);
      d = (new PotionAbsorption(22, new ResourceLocation("absorption"), false, (int)4844445234096329381L)).setPotionName("potion.absorption").setIconIndex(2, 2);
      w = (new PotionHealth(23, new ResourceLocation("saturation"), false, (int)3964948129320018979L)).setPotionName("potion.saturation");
      D = null;
      H = null;
      L = null;
      a = null;
      t = null;
      K = null;
      G = null;
      W = null;
   }
}
