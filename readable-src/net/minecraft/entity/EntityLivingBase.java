package net.minecraft.entity;

import client.event.AimEvent;
import client.event.EventBus;
import client.event.RotationEvent;
import client.minecraft.MinecraftHolder;
import client.minecraft.PlayerEyeHeightHelper;
import client.minecraft.ViaLoadingBase;
import client.module.player.ViaVersionFix;
import client.util.ProtocolVersionUtil;
import client.util.Vec2f;
import com.google.common.base.Predicates;
import com.google.common.collect.Maps;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import exhibition.Client;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.other.Animations;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.Block$SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.ServersideAttributeMap;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.CombatTracker;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityLivingBase extends Entity {
   public static final UUID sprintingSpeedBoostModifierUUID = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
   public static final AttributeModifier sprintingSpeedBoostModifier;
   public int q6;
   public BaseAttributeMap attributeMap;
   public final CombatTracker _combatTracker = new CombatTracker(this);
   public final Map activePotionsMap = Maps.newHashMap();
   public final ItemStack[] previousEquipment = new ItemStack[5];
   public boolean isSwingInProgress;
   public int swingProgressInt;
   public int arrowHitTimer;
   public int hurtTime;
   public int maxHurtTime;
   public float attackedAtYaw;
   public int deathTime;
   public float prevSwingProgress;
   public float swingProgress;
   public float q9;
   public float limbSwingAmount;
   public float limbSwing;
   public int maxHurtResistantTime = 20;
   public float qz;
   public float qk;
   public float qj;
   public float qv;
   public float renderYawOffset;
   public float prevRenderYawOffset;
   public float rotationYawHead;
   public float prevRotationYawHead;
   public float jumpMovementFactor = 0.02F;
   public EntityPlayer attackingPlayer;
   public int recentlyHit;
   public boolean qi;
   public int qX;
   public float qI;
   public float onGroundSpeedFactor;
   public float qw;
   public float qM;
   public float qd;
   public int q1;
   public float lastDamage;
   public boolean isJumping;
   public float moveStrafing;
   public float moveForward;
   public float qy;
   public int newPosRotationIncrements;
   public double qt;
   public double qD;
   public double q8;
   public double q4;
   public double qG;
   public boolean potionsNeedUpdate = true;
   public EntityLivingBase entityLivingToAttack;
   public int revengeTimer;
   public EntityLivingBase lastAttacker;
   public int lastAttackerTime;
   public float landMovementFactor;
   public int q5;
   public float absorptionAmount;

   public void onKillCommand() {
      this.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
   }

   public EntityLivingBase(World var1) {
      super(var1);
      this.applyEntityAttributes();
      this.setHealth(this.getMaxHealth());
      this.preventEntitySpawning = true;
      this.qv = (float)((Math.random() + (double)1.0F) * (double)0.01F);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.qj = (float)Math.random() * 12398.0F;
      this.rotationYaw = (float)(Math.random() * Math.PI * (double)2.0F);
      this.rotationYawHead = this.rotationYaw;
      this.stepHeight = 0.6F;
   }

   public void entityInit() {
      this.dataWatcher.addObject(7, 0);
      this.dataWatcher.addObject(8, (byte)0);
      this.dataWatcher.addObject(9, (byte)0);
      this.dataWatcher.addObject(6, 1.0F);
   }

   public void applyEntityAttributes() {
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.maxHealth);
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.knockbackResistance);
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.movementSpeed);
   }

   public void updateFallState(double var1, boolean var3, Block var4, BlockPos var5) {
      if (!this.isInWater()) {
         this.handleWaterMovement();
      }

      if (!this.worldObj.isRemote && this.fallDistance > 3.0F && var3) {
         IBlockState var6 = this.worldObj.getBlockState(var5);
         Block var7 = var6.getBlock();
         float var8 = (float)MathHelper.ceilFloat(this.fallDistance - 3.0F);
         if (var7.getMaterial() != Material.air) {
            double var9 = (double)Math.min(0.2F + var8 / 15.0F, 10.0F);
            if (var9 > (double)2.5F) {
               var9 = (double)2.5F;
            }

            int var11 = (int)((double)150.0F * var9);
            ((WorldServer)this.worldObj).spawnParticle(EnumParticleTypes.BLOCK_DUST, this.posX, this.posY, this.posZ, var11, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.15F, new int[]{Block.getStateId(var6)});
         }
      }

      super.updateFallState(var1, var3, var4, var5);
   }

   public boolean c() {
      return false;
   }

   public void onEntityUpdate() {
      this.prevSwingProgress = this.swingProgress;
      super.onEntityUpdate();
      this.worldObj.theProfiler.startSection("livingEntityBaseTick");
      boolean var2 = this instanceof EntityPlayer;
      if (this.isEntityAlive()) {
         if (this.isEntityInsideOpaqueBlock()) {
            this.attackEntityFrom(DamageSource.inWall, 1.0F);
         } else if (var2 && !this.worldObj.getWorldBorder().contains(this.getEntityBoundingBox())) {
            double var3 = this.worldObj.getWorldBorder().getClosestDistance(this) + this.worldObj.getWorldBorder().O();
            if (var3 < (double)0.0F) {
               this.attackEntityFrom(DamageSource.inWall, (float)Math.max(1, MathHelper.floorDouble(-var3 * this.worldObj.getWorldBorder().z())));
            }
         }
      }

      if (this.isImmuneToFire() || this.worldObj.isRemote) {
         this.extinguish();
      }

      boolean var8 = var2 && ((EntityPlayer)this).capabilities.disableDamage;
      if (this.isEntityAlive()) {
         if (this.isInsideOfMaterial(Material.water)) {
            if (!this.c() && !this.isPotionActive(Potion.waterBreathing.id) && !var8) {
               this.setAir(this.decreaseAirSupply(this.getAir()));
               if (this.getAir() == -20) {
                  this.setAir(0);

                  for(int var4 = 0; var4 < 8; ++var4) {
                     float var5 = this.rand.nextFloat() - this.rand.nextFloat();
                     float var6 = this.rand.nextFloat() - this.rand.nextFloat();
                     float var7 = this.rand.nextFloat() - this.rand.nextFloat();
                     this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + (double)var5, this.posY + (double)var6, this.posZ + (double)var7, this.motionX, this.motionY, this.motionZ, new int[0]);
                  }

                  this.attackEntityFrom(DamageSource.drown, 2.0F);
               }
            }

            if (!this.worldObj.isRemote && this.isRiding() && this.ridingEntity instanceof EntityLivingBase) {
               this.mountEntity((Entity)null);
            }
         } else {
            this.setAir(300);
         }
      }

      if (this.isEntityAlive() && this.isWet()) {
         this.extinguish();
      }

      this.qz = this.qk;
      if (this.hurtTime > 0) {
         --this.hurtTime;
      }

      if (this.hurtResistantTime > 0 && !(this instanceof EntityPlayerMP)) {
         --this.hurtResistantTime;
      }

      if (this.getHealth() <= 0.0F) {
         this.onDeathUpdate();
      }

      if (this.recentlyHit > 0) {
         --this.recentlyHit;
      } else {
         this.attackingPlayer = null;
      }

      if (this.lastAttacker != null && !this.lastAttacker.isEntityAlive()) {
         this.lastAttacker = null;
      }

      if (this.entityLivingToAttack != null) {
         if (!this.entityLivingToAttack.isEntityAlive()) {
            this.setRevengeTarget((EntityLivingBase)null);
         } else if (this.ticksExisted - this.revengeTimer > 100) {
            this.setRevengeTarget((EntityLivingBase)null);
         }
      }

      this.updatePotionEffects();
      this.qM = this.qw;
      this.prevRenderYawOffset = this.renderYawOffset;
      this.prevRotationYawHead = this.rotationYawHead;
      this.prevRotationYaw = this.rotationYaw;
      this.prevRotationPitch = this.rotationPitch;
      this.worldObj.theProfiler.endSection();
   }

   public boolean isChild() {
      return false;
   }

   public void onDeathUpdate() {
      ++this.deathTime;
      if (this.deathTime == 20) {
         if (!this.worldObj.isRemote && (this.recentlyHit > 0 || this.isPlayer()) && this.canDropLoot() && this.worldObj.getGameRules().getBoolean("doMobLoot")) {
            int var2 = this.getExperiencePoints(this.attackingPlayer);

            while(var2 > 0) {
               int var3 = EntityXPOrb.getXPSplit(var2);
               var2 -= var3;
               this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var3));
            }
         }

         this.setDead();

         for(int var9 = 0; var9 < 20; ++var9) {
            double var10 = this.rand.nextGaussian() * 0.02;
            double var5 = this.rand.nextGaussian() * 0.02;
            double var7 = this.rand.nextGaussian() * 0.02;
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, this.posY + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, var10, var5, var7, new int[0]);
         }
      }

   }

   public boolean canDropLoot() {
      return !this.isChild();
   }

   public int decreaseAirSupply(int var1) {
      int var2 = EnchantmentHelper.e(this);
      return var2 > 0 && this.rand.nextInt(var2 + 1) > 0 ? var1 : var1 - 1;
   }

   public int getExperiencePoints(EntityPlayer var1) {
      return 0;
   }

   public boolean isPlayer() {
      return false;
   }

   public Random getRNG() {
      return this.rand;
   }

   public EntityLivingBase getAITarget() {
      return this.entityLivingToAttack;
   }

   public int getRevengeTimer() {
      return this.revengeTimer;
   }

   public void setRevengeTarget(EntityLivingBase var1) {
      this.entityLivingToAttack = var1;
      this.revengeTimer = this.ticksExisted;
   }

   public EntityLivingBase getLastAttacker() {
      return this.lastAttacker;
   }

   public int getLastAttackerTime() {
      return this.lastAttackerTime;
   }

   public void setLastAttacker(Entity var1) {
      if (var1 instanceof EntityLivingBase) {
         this.lastAttacker = (EntityLivingBase)var1;
      } else {
         this.lastAttacker = null;
      }

      this.lastAttackerTime = this.ticksExisted;
   }

   public int W() {
      return this.qX;
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      var1.setFloat("HealF", this.getHealth());
      var1.setShort("Health", (short)((int)Math.ceil((double)this.getHealth())));
      var1.setShort("HurtTime", (short)this.hurtTime);
      var1.setInteger("HurtByTimestamp", this.revengeTimer);
      var1.setShort("DeathTime", (short)this.deathTime);
      var1.setFloat("AbsorptionAmount", this.getAbsorptionAmount());

      for(ItemStack var6 : this.getInventory()) {
         if (var6 != null) {
            this.attributeMap.h(var6.getAttributeModifiers());
         }
      }

      var1.setTag("Attributes", SharedMonsterAttributes.writeBaseAttributeMapToNBT(this.getAttributeMap()));

      for(ItemStack var13 : this.getInventory()) {
         if (var13 != null) {
            this.attributeMap.applyAttributeModifiers(var13.getAttributeModifiers());
         }
      }

      if (!this.activePotionsMap.isEmpty()) {
         NBTTagList var8 = new NBTTagList();

         for(PotionEffect var12 : client.util.DecompilerRuntime.<PotionEffect>asIterable(this.activePotionsMap.values())) {
            var8.appendTag(var12.writeCustomPotionEffectToNBT(new NBTTagCompound()));
         }

         var1.setTag("ActiveEffects", var8);
      }

   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      this.setAbsorptionAmount(var1.getFloat("AbsorptionAmount"));
      if (var1.hasKey("Attributes", 9) && this.worldObj != null && !this.worldObj.isRemote) {
         SharedMonsterAttributes.setAttributeModifiers(this.getAttributeMap(), var1.getTagList("Attributes", 10));
      }

      if (var1.hasKey("ActiveEffects", 9)) {
         NBTTagList var3 = var1.getTagList("ActiveEffects", 10);

         for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
            NBTTagCompound var5 = var3.getCompoundTagAt(var4);
            PotionEffect var6 = PotionEffect.readCustomPotionEffectFromNBT(var5);
            if (var6 != null) {
               this.activePotionsMap.put(var6.getPotionID(), var6);
            }
         }
      }

      if (var1.hasKey("HealF", 99)) {
         this.setHealth(var1.getFloat("HealF"));
      } else {
         NBTBase var7 = var1.getTag("Health");
         if (var7 == null) {
            this.setHealth(this.getMaxHealth());
         } else if (var7.getId() == 5) {
            this.setHealth(((NBTTagFloat)var7).getFloat());
         } else if (var7.getId() == 2) {
            this.setHealth((float)((NBTTagShort)var7).getShort());
         }
      }

      this.hurtTime = var1.getShort("HurtTime");
      this.deathTime = var1.getShort("DeathTime");
      this.revengeTimer = var1.getInteger("HurtByTimestamp");
   }

   public void updatePotionEffects() {
      Iterator var2 = this.activePotionsMap.keySet().iterator();

      while(var2.hasNext()) {
         Integer var3 = (Integer)var2.next();
         PotionEffect var4 = (PotionEffect)this.activePotionsMap.get(var3);
         if (!var4.onUpdate(this)) {
            if (!this.worldObj.isRemote) {
               var2.remove();
               this.onFinishedPotionEffect(var4);
            }
         } else if (var4.getDuration() % 600 == 0) {
            this.onChangedPotionEffect(var4, false);
         }
      }

      if (this.potionsNeedUpdate) {
         if (!this.worldObj.isRemote) {
            this.updatePotionMetadata();
         }

         this.potionsNeedUpdate = false;
      }

      int var12 = this.dataWatcher.getWatchableObjectInt(7);
      boolean var13 = this.dataWatcher.getWatchableObjectByte(8) > 0;
      if (var12 > 0) {
         boolean var5 = false;
         if (!this.isInvisible()) {
            var5 = this.rand.nextBoolean();
         } else {
            var5 = this.rand.nextInt(15) == 0;
         }

         if (var13) {
            var5 &= this.rand.nextInt(5) == 0;
         }

         if (var5 && var12 > 0) {
            double var6 = (double)(var12 >> 16 & 255) / (double)255.0F;
            double var8 = (double)(var12 >> 8 & 255) / (double)255.0F;
            double var10 = (double)(var12 >> 0 & 255) / (double)255.0F;
            this.worldObj.spawnParticle(var13 ? EnumParticleTypes.SPELL_MOB_AMBIENT : EnumParticleTypes.SPELL_MOB, this.posX + (this.rand.nextDouble() - (double)0.5F) * (double)this.width, this.posY + this.rand.nextDouble() * (double)this.height, this.posZ + (this.rand.nextDouble() - (double)0.5F) * (double)this.width, var6, var8, var10, new int[0]);
         }
      }

   }

   public void updatePotionMetadata() {
      if (this.activePotionsMap.isEmpty()) {
         this.resetPotionEffectMetadata();
         this.setInvisible(false);
      } else {
         int var2 = PotionHelper.calcPotionLiquidColor(this.activePotionsMap.values());
         this.dataWatcher.updateObject(8, (byte)(PotionHelper.getAreAmbient(this.activePotionsMap.values()) ? 1 : 0));
         this.dataWatcher.updateObject(7, var2);
         this.setInvisible(this.isPotionActive(Potion.invisibility.id));
      }

   }

   public void resetPotionEffectMetadata() {
      this.dataWatcher.updateObject(8, (byte)0);
      this.dataWatcher.updateObject(7, 0);
   }

   public void clearActivePotions() {
      Iterator var2 = this.activePotionsMap.keySet().iterator();

      while(var2.hasNext()) {
         Integer var3 = (Integer)var2.next();
         PotionEffect var4 = (PotionEffect)this.activePotionsMap.get(var3);
         if (!this.worldObj.isRemote) {
            var2.remove();
            this.onFinishedPotionEffect(var4);
         }
      }

   }

   public Collection getActivePotionEffects() {
      return this.activePotionsMap.values();
   }

   public boolean isPotionActive(int var1) {
      return this.activePotionsMap.containsKey(var1);
   }

   public boolean isPotionActive(Potion var1) {
      return this.activePotionsMap.containsKey(var1.id);
   }

   public PotionEffect getActivePotionEffect(Potion var1) {
      return (PotionEffect)this.activePotionsMap.get(var1.id);
   }

   public void addPotionEffect(PotionEffect var1) {
      if (this.isPotionApplicable(var1)) {
         if (this.activePotionsMap.containsKey(var1.getPotionID())) {
            ((PotionEffect)this.activePotionsMap.get(var1.getPotionID())).combine(var1);
            this.onChangedPotionEffect((PotionEffect)this.activePotionsMap.get(var1.getPotionID()), true);
         } else {
            this.activePotionsMap.put(var1.getPotionID(), var1);
            this.onNewPotionEffect(var1);
         }
      }

   }

   public boolean isPotionApplicable(PotionEffect var1) {
      if (this.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD) {
         int var2 = var1.getPotionID();
         if (var2 == Potion.regeneration.id || var2 == Potion.poison.id) {
            return false;
         }
      }

      return true;
   }

   public boolean isEntityUndead() {
      return this.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD;
   }

   public void removePotionEffectClient(int var1) {
      this.activePotionsMap.remove(var1);
   }

   public void removePotionEffect(int var1) {
      PotionEffect var2 = (PotionEffect)this.activePotionsMap.remove(var1);
      if (var2 != null) {
         this.onFinishedPotionEffect(var2);
      }

   }

   public void onNewPotionEffect(PotionEffect var1) {
      this.potionsNeedUpdate = true;
      if (!this.worldObj.isRemote) {
         Potion.potionTypes[var1.getPotionID()].applyAttributesModifiersToEntity(this, this.getAttributeMap(), var1.getAmplifier());
      }

   }

   public void onChangedPotionEffect(PotionEffect var1, boolean var2) {
      this.potionsNeedUpdate = true;
      if (var2 && !this.worldObj.isRemote) {
         Potion.potionTypes[var1.getPotionID()].removeAttributesModifiersFromEntity(this, this.getAttributeMap(), var1.getAmplifier());
         Potion.potionTypes[var1.getPotionID()].applyAttributesModifiersToEntity(this, this.getAttributeMap(), var1.getAmplifier());
      }

   }

   public void onFinishedPotionEffect(PotionEffect var1) {
      this.potionsNeedUpdate = true;
      if (!this.worldObj.isRemote) {
         Potion.potionTypes[var1.getPotionID()].removeAttributesModifiersFromEntity(this, this.getAttributeMap(), var1.getAmplifier());
      }

   }

   public void heal(float var1) {
      float var2 = this.getHealth();
      if (var2 > 0.0F) {
         this.setHealth(var2 + var1);
      }

   }

   public final float getHealth() {
      return this.dataWatcher.getWatchableObjectFloat(6);
   }

   public void setHealth(float var1) {
      this.dataWatcher.updateObject(6, MathHelper.clamp_float(var1, 0.0F, this.getMaxHealth()));
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else if (this.worldObj.isRemote) {
         return false;
      } else {
         this.qX = 0;
         if (this.getHealth() <= 0.0F) {
            return false;
         } else if (var1.b() && this.isPotionActive(Potion.fireResistance)) {
            return false;
         } else {
            if ((var1 == DamageSource.anvil || var1 == DamageSource.fallingBlock) && this.getEquipmentInSlot(4) != null) {
               this.getEquipmentInSlot(4).damageItem((int)(var2 * 4.0F + this.rand.nextFloat() * var2 * 2.0F), this);
               var2 *= 0.75F;
            }

            this.limbSwingAmount = 1.5F;
            boolean var4 = true;
            if ((float)this.hurtResistantTime > (float)this.maxHurtResistantTime / 2.0F) {
               if (var2 <= this.lastDamage) {
                  return false;
               }

               this.damageEntity(var1, var2 - this.lastDamage);
               this.lastDamage = var2;
               var4 = false;
            } else {
               this.lastDamage = var2;
               this.hurtResistantTime = this.maxHurtResistantTime;
               this.damageEntity(var1, var2);
               this.hurtTime = this.maxHurtTime = 10;
            }

            this.attackedAtYaw = 0.0F;
            Entity var5 = var1.getEntity();
            if (var5 != null) {
               if (var5 instanceof EntityLivingBase) {
                  this.setRevengeTarget((EntityLivingBase)var5);
               }

               if (var5 instanceof EntityPlayer) {
                  this.recentlyHit = 100;
                  this.attackingPlayer = (EntityPlayer)var5;
               } else if (var5 instanceof EntityWolf) {
                  EntityWolf var6 = (EntityWolf)var5;
                  if (var6.WAlt()) {
                     this.recentlyHit = 100;
                     this.attackingPlayer = null;
                  }
               }
            }

            if (var4) {
               this.worldObj.setEntityState(this, (byte)2);
               if (var1 != DamageSource.drown) {
                  this.setBeenAttacked();
               }

               if (var5 != null) {
                  double var10 = var5.posX - this.posX;

                  double var8;
                  for(var8 = var5.posZ - this.posZ; var10 * var10 + var8 * var8 < 1.0E-4; var8 = (Math.random() - Math.random()) * 0.01) {
                     var10 = (Math.random() - Math.random()) * 0.01;
                  }

                  this.attackedAtYaw = (float)(MathHelper.atan2(var8, var10) * (double)180.0F / Math.PI - (double)this.rotationYaw);
                  this.knockBack(var5, var2, var10, var8);
               } else {
                  this.attackedAtYaw = (float)((int)(Math.random() * (double)2.0F) * 180);
               }
            }

            if (this.getHealth() <= 0.0F) {
               String var11 = this.getDeathSound();
               if (var4 && var11 != null) {
                  this.playSound(var11, this.getSoundVolume(), this.getSoundPitch());
               }

               this.onDeath(var1);
            } else {
               String var12 = this.getHurtSound();
               if (var4 && var12 != null) {
                  this.playSound(var12, this.getSoundVolume(), this.getSoundPitch());
               }
            }

            return true;
         }
      }
   }

   public void renderBrokenItemStack(ItemStack var1) {
      this.playSound("random.break", 0.8F, 0.8F + this.worldObj.rand.nextFloat() * 0.4F);

      for(int var3 = 0; var3 < 5; ++var3) {
         Vec3 var4 = new Vec3(((double)this.rand.nextFloat() - (double)0.5F) * 0.1, Math.random() * 0.1 + 0.1, (double)0.0F);
         var4 = var4.d(-this.rotationPitch * (float)Math.PI / 180.0F);
         var4 = var4.W(-this.rotationYaw * (float)Math.PI / 180.0F);
         double var5 = (double)(-this.rand.nextFloat()) * 0.6 - 0.3;
         Vec3 var7 = new Vec3(((double)this.rand.nextFloat() - (double)0.5F) * 0.3, var5, 0.6);
         var7 = var7.d(-this.rotationPitch * (float)Math.PI / 180.0F);
         var7 = var7.W(-this.rotationYaw * (float)Math.PI / 180.0F);
         var7 = var7.addVector(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
         this.worldObj.spawnParticle(EnumParticleTypes.ITEM_CRACK, var7.xCoord, var7.yCoord, var7.zCoord, var4.xCoord, var4.yCoord + 0.05, var4.zCoord, new int[]{Item.getIdFromItem(var1.getItem())});
      }

   }

   public void onDeath(DamageSource var1) {
      Entity var2 = var1.getEntity();
      EntityLivingBase var3 = this.getAttackingEntity();
      if (this.q1 >= 0 && var3 != null) {
         var3.addToPlayerScore(this, this.q1);
      }

      if (var2 != null) {
         var2.onKillEntity(this);
      }

      this.qi = true;
      this.getCombatTracker().reset();
      if (!this.worldObj.isRemote) {
         int var4 = 0;
         if (var2 instanceof EntityPlayer) {
            var4 = EnchantmentHelper.c((EntityLivingBase)var2);
         }

         if (this.canDropLoot() && this.worldObj.getGameRules().getBoolean("doMobLoot")) {
            this.dropFewItems(this.recentlyHit > 0, var4);
            this.dropEquipment(this.recentlyHit > 0, var4);
            if (this.recentlyHit > 0 && this.rand.nextFloat() < 0.025F + (float)var4 * 0.01F) {
               this.addRandomDrop();
            }
         }
      }

      this.worldObj.setEntityState(this, (byte)3);
   }

   public void dropEquipment(boolean var1, int var2) {
   }

   public void knockBack(Entity var1, float var2, double var3, double var5) {
      if (this.rand.nextDouble() >= this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue()) {
         this.isAirBorne = true;
         float var7 = MathHelper.sqrt_double(var3 * var3 + var5 * var5);
         float var8 = 0.4F;
         this.motionX /= (double)2.0F;
         this.motionY /= (double)2.0F;
         this.motionZ /= (double)2.0F;
         this.motionX -= var3 / (double)var7 * (double)var8;
         this.motionY += (double)var8;
         this.motionZ -= var5 / (double)var7 * (double)var8;
         if (this.motionY > (double)0.4F) {
            this.motionY = (double)0.4F;
         }
      }

   }

   public String getHurtSound() {
      return "game.neutral.hurt";
   }

   public String getDeathSound() {
      return "game.neutral.die";
   }

   public void addRandomDrop() {
   }

   public void dropFewItems(boolean var1, int var2) {
   }

   public boolean isOnLadder() {
      int var1 = MathHelper.floorDouble(this.posX);
      int var2 = MathHelper.floorDouble(this.getEntityBoundingBox().minY);
      int var3 = MathHelper.floorDouble(this.posZ);
      Block var4 = this.worldObj.getBlockState(new BlockPos(var1, var2, var3)).getBlock();
      return (var4 == Blocks.ladder || var4 == Blocks.vine) && (!(this instanceof EntityPlayer) || !((EntityPlayer)this).isSpectator());
   }

   public boolean isEntityAlive() {
      return !this.isDead && this.getHealth() > 0.0F;
   }

   public void fall(float var1, float var2) {
      super.fall(var1, var2);
      PotionEffect var3 = this.getActivePotionEffect(Potion.jump);
      float var4 = var3 != null ? (float)(var3.getAmplifier() + 1) : 0.0F;
      int var5 = MathHelper.ceilFloat((var1 - 3.0F - var4) * var2);
      if (var5 > 0) {
         this.playSound(this.getFallSoundString(var5), 1.0F, 1.0F);
         this.attackEntityFrom(DamageSource.fall, (float)var5);
         int var6 = MathHelper.floorDouble(this.posX);
         int var7 = MathHelper.floorDouble(this.posY - (double)0.2F);
         int var8 = MathHelper.floorDouble(this.posZ);
         Block var9 = this.worldObj.getBlockState(new BlockPos(var6, var7, var8)).getBlock();
         if (var9.getMaterial() != Material.air) {
            Block$SoundType var10 = var9.stepSound;
            this.playSound(var10.getStepSound(), var10.v() * 0.5F, var10.M() * 0.75F);
         }
      }

   }

   public String getFallSoundString(int var1) {
      return var1 > 4 ? "game.neutral.hurt.fall.big" : "game.neutral.hurt.fall.small";
   }

   public void performHurtAnimation() {
      this.hurtTime = this.maxHurtTime = 10;
      this.attackedAtYaw = 0.0F;
   }

   public int getTotalArmorValue() {
      int var2 = 0;

      for(ItemStack var6 : this.getInventory()) {
         if (var6 != null && var6.getItem() instanceof ItemArmor) {
            int var7 = ((ItemArmor)var6.getItem()).damageReduceAmount;
            var2 += var7;
         }
      }

      return var2;
   }

   public void damageArmor(float var1) {
   }

   public float applyArmorCalculations(DamageSource var1, float var2) {
      if (!var1.T()) {
         int var3 = 25 - this.getTotalArmorValue();
         float var4 = var2 * (float)var3;
         this.damageArmor(var2);
         var2 = var4 / 25.0F;
      }

      return var2;
   }

   public float applyPotionDamageCalculations(DamageSource var1, float var2) {
      if (var1.t()) {
         return var2;
      } else {
         if (this.isPotionActive(Potion.resistance) && var1 != DamageSource.outOfWorld) {
            int var3 = (this.getActivePotionEffect(Potion.resistance).getAmplifier() + 1) * 5;
            int var4 = 25 - var3;
            float var5 = var2 * (float)var4;
            var2 = var5 / 25.0F;
         }

         if (var2 <= 0.0F) {
            return 0.0F;
         } else {
            int var6 = EnchantmentHelper.getEnchantmentModifierDamage(this.getInventory(), var1);
            if (var6 > 20) {
               var6 = 20;
            }

            if (var6 > 0 && var6 <= 20) {
               int var7 = 25 - var6;
               float var8 = var2 * (float)var7;
               var2 = var8 / 25.0F;
            }

            return var2;
         }
      }
   }

   public void damageEntity(DamageSource var1, float var2) {
      if (!this.isEntityInvulnerable(var1)) {
         var2 = this.applyArmorCalculations(var1, var2);
         var2 = this.applyPotionDamageCalculations(var1, var2);
         float var3 = var2;
         var2 = Math.max(var2 - this.getAbsorptionAmount(), 0.0F);
         this.setAbsorptionAmount(this.getAbsorptionAmount() - (var3 - var2));
         if (var2 != 0.0F) {
            float var4 = this.getHealth();
            this.setHealth(var4 - var2);
            this.getCombatTracker().trackDamage(var1, var4, var2);
            this.setAbsorptionAmount(this.getAbsorptionAmount() - var2);
         }
      }

   }

   public CombatTracker getCombatTracker() {
      return this._combatTracker;
   }

   public EntityLivingBase getAttackingEntity() {
      return (EntityLivingBase)(this._combatTracker.k() != null ? this._combatTracker.k() : (this.attackingPlayer != null ? this.attackingPlayer : (this.entityLivingToAttack != null ? this.entityLivingToAttack : null)));
   }

   public final float getMaxHealth() {
      return (float)this.getEntityAttribute(SharedMonsterAttributes.maxHealth).getAttributeValue();
   }

   public final int getArrowCountInEntity() {
      return this.dataWatcher.getWatchableObjectByte(9);
   }

   public final void setArrowCountInEntity(int var1) {
      this.dataWatcher.updateObject(9, (byte)var1);
   }

   public int getArmSwingAnimationEnd() {
      float var1 = ((Number)Animations.swingspeed.getValue()).floatValue();
      return this.isPotionActive(Potion.digSpeed) ? 6 - (1 + this.getActivePotionEffect(Potion.digSpeed).getAmplifier()) * 1 : (int)((float)(this.isPotionActive(Potion.digSlowdown) ? 6 + (1 + this.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) * 2 : 6) * var1);
   }

   public void swingItem() {
      if (!this.isSwingInProgress || this.swingProgressInt >= this.getArmSwingAnimationEnd() / 2 || this.swingProgressInt < 0) {
         this.swingProgressInt = -1;
         this.isSwingInProgress = true;
         if (this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S0BPacketAnimation(this, 0));
         }
      }

   }

   public void handleStatusUpdate(byte var1) {
      if (!(this instanceof EntityPlayerSP) || !((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isActive()) {
         if (var1 == 2) {
            this.limbSwingAmount = 1.5F;
            this.hurtResistantTime = this.maxHurtResistantTime;
            this.hurtTime = this.maxHurtTime = 10;
            this.attackedAtYaw = 0.0F;
            String var3 = this.getHurtSound();
            if (var3 != null) {
               this.playSound(this.getHurtSound(), this.getSoundVolume(), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
            }

            this.attackEntityFrom(DamageSource.generic, 0.0F);
         } else if (var1 == 3) {
            String var4 = this.getDeathSound();
            if (var4 != null) {
               this.playSound(this.getDeathSound(), this.getSoundVolume(), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
            }

            this.setHealth(0.0F);
            this.onDeath(DamageSource.generic);
         } else {
            super.handleStatusUpdate(var1);
         }

      }
   }

   public void kill() {
      this.attackEntityFrom(DamageSource.outOfWorld, 4.0F);
   }

   public void updateArmSwingProgress() {
      int var2 = this.getArmSwingAnimationEnd();
      if (this.isSwingInProgress) {
         ++this.swingProgressInt;
         if (this.swingProgressInt >= var2) {
            this.swingProgressInt = 0;
            this.isSwingInProgress = false;
         }
      } else {
         this.swingProgressInt = 0;
      }

      this.swingProgress = (float)this.swingProgressInt / (float)var2;
   }

   public IAttributeInstance getEntityAttribute(IAttribute var1) {
      return this.getAttributeMap().getAttributeInstance(var1);
   }

   public BaseAttributeMap getAttributeMap() {
      if (this.attributeMap == null) {
         this.attributeMap = new ServersideAttributeMap();
      }

      return this.attributeMap;
   }

   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEFINED;
   }

   public abstract ItemStack getHeldItem();

   public abstract ItemStack getEquipmentInSlot(int var1);

   public abstract ItemStack getCurrentArmor(int var1);

   public abstract void setCurrentItemOrArmor(int var1, ItemStack var2);

   public void setSprinting(boolean var1) {
      super.setSprinting(var1);
      IAttributeInstance var2 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      if (var2.getModifier(sprintingSpeedBoostModifierUUID) != null) {
         var2.removeModifier(sprintingSpeedBoostModifier);
      }

      if (var1) {
         var2.applyModifier(sprintingSpeedBoostModifier);
      }

   }

   public abstract ItemStack[] getInventory();

   public float getSoundVolume() {
      return 1.0F;
   }

   public float getSoundPitch() {
      return this.isChild() ? (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.5F : (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F;
   }

   public boolean isMovementBlocked() {
      return this.getHealth() <= 0.0F;
   }

   public void dismountEntity(Entity var1) {
      double var3 = var1.posX;
      double var5 = var1.getEntityBoundingBox().minY + (double)var1.height;
      double var7 = var1.posZ;
      byte var9 = 1;

      for(int var10 = -var9; var10 <= var9; ++var10) {
         for(int var11 = -var9; var11 < var9; ++var11) {
            if (var10 != 0 || var11 != 0) {
               int var12 = (int)(this.posX + (double)var10);
               int var13 = (int)(this.posZ + (double)var11);
               AxisAlignedBB var14 = this.getEntityBoundingBox().offset((double)var10, (double)1.0F, (double)var11);
               if (this.worldObj.getCollisionBoxes(var14).isEmpty()) {
                  if (World.P(this.worldObj, new BlockPos(var12, (int)this.posY, var13))) {
                     this.setPositionAndUpdate(this.posX + (double)var10, this.posY + (double)1.0F, this.posZ + (double)var11);
                     return;
                  }

                  if (World.P(this.worldObj, new BlockPos(var12, (int)this.posY - 1, var13)) || this.worldObj.getBlockState(new BlockPos(var12, (int)this.posY - 1, var13)).getBlock().getMaterial() == Material.water) {
                     var3 = this.posX + (double)var10;
                     var5 = this.posY + (double)1.0F;
                     var7 = this.posZ + (double)var11;
                  }
               }
            }
         }
      }

      this.setPositionAndUpdate(var3, var5, var7);
   }

   public boolean getAlwaysRenderNameTagForRender() {
      return false;
   }

   public float getJumpUpwardsMotion() {
      return 0.42F;
   }

   public void jump() {
      RotationEvent var1 = (RotationEvent)EventBus.getEventForClass(RotationEvent.class);
      var1.dispatch(this.getJumpUpwardsMotion(), this.rotationYaw);
      if (!var1.isCancelled()) {
         this.motionY = (double)var1.getAmount();
         if (this.isPotionActive(Potion.jump)) {
            this.motionY += (double)((float)(this.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
         }

         if (this.isSprinting()) {
            float var2 = var1.getAmount_2() * ((float)Math.PI / 180F);
            this.motionX -= (double)(MathHelper.sin(var2) * 0.2F);
            this.motionZ += (double)(MathHelper.cos(var2) * 0.2F);
         }

         this.isAirBorne = true;
      }
   }

   public void Y() {
      this.motionY += (double)0.04F;
   }

   public void handleJumpLava() {
      if (ProtocolVersionUtil.isAtLeast1_13()) {
         this.motionY += 0.04;
      } else {
         this.motionY += (double)0.04F;
      }

   }

   public void moveEntityWithHeading(float var1, float var2) {
      if (this.isServerWorld()) {
         double var4 = 0.08;
         if (Minecraft.getMinecraft().thePlayer != null && this.motionY <= (double)0.0F && Minecraft.getMinecraft().thePlayer.mw() && this == Minecraft.getMinecraft().thePlayer) {
            var4 = 0.01;
         }

         boolean var6 = ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_14);
         if (!this.isInWater() || this instanceof EntityPlayer && ((EntityPlayer)this).capabilities.isFlying) {
            if (!this.isInLava() || this instanceof EntityPlayer && ((EntityPlayer)this).capabilities.isFlying) {
               boolean var20 = ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_14);
               BlockPos var8 = new BlockPos(MathHelper.floorDouble(this.posX), MathHelper.floorDouble(this.getEntityBoundingBox().minY) - 1, MathHelper.floorDouble(this.posZ));
               float var24 = this.worldObj.getBlockState(var8).getBlock().slipperiness;
               float var25 = 0.91F;
               if (this.onGround) {
                  var25 = var24 * 0.91F;
               }

               float var27 = var20 ? var24 : var25;
               float var29 = (var20 ? 0.21600002F : 0.16277136F) / (var27 * var27 * var27);
               float var30;
               if (this.onGround) {
                  var30 = this.getAIMoveSpeed() * var29;
               } else {
                  var30 = this.jumpMovementFactor;
               }

               this.moveFlying(var1, var2, var30);
               float var14 = 0.91F;
               if (this.onGround) {
                  BlockPos var15 = new BlockPos(MathHelper.floorDouble(this.posX), MathHelper.floorDouble(this.getEntityBoundingBox().minY) - 1, MathHelper.floorDouble(this.posZ));
                  var14 = this.worldObj.getBlockState(var15).getBlock().slipperiness * 0.91F;
               }

               if (this.isOnLadder()) {
                  this.motionX = MathHelper.clampDouble(this.motionX, (double)-0.15F, (double)0.15F);
                  this.motionZ = MathHelper.clampDouble(this.motionZ, (double)-0.15F, (double)0.15F);
                  this.fallDistance = 0.0F;
                  if (this.motionY < -0.15) {
                     this.motionY = -0.15;
                  }

                  boolean var31 = this.isSneaking() && this instanceof EntityPlayer;
                  if (var31 && this.motionY < (double)0.0F) {
                     this.motionY = (double)0.0F;
                  }
               }

               this.moveEntity(this.motionX, this.motionY, this.motionZ);
               if ((this.isCollidedHorizontally || ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_14) && this.isJumping) && this.isOnLadder()) {
                  this.motionY = 0.2;
               }

               if (this.worldObj.isRemote && (!this.worldObj.isBlockLoaded(new BlockPos((int)this.posX, 0, (int)this.posZ)) || !this.worldObj.getChunkFromBlockCoords(new BlockPos((int)this.posX, 0, (int)this.posZ)).isLoaded())) {
                  if (this.posY > (double)0.0F) {
                     this.motionY = -0.1;
                  } else {
                     this.motionY = (double)0.0F;
                  }
               } else {
                  this.motionY -= var4;
               }

               this.motionY *= (double)0.98F;
               this.motionX *= (double)var14;
               this.motionZ *= (double)var14;
            } else {
               double var19 = this.posY;
               this.moveFlying(var1, var2, 0.02F);
               this.moveEntity(this.motionX, this.motionY, this.motionZ);
               double var23 = (double)this.getEyeHeight() < 0.4 ? (double)0.0F : 0.4;
               this.motionX *= (double)0.5F;
               if (var6 && !(ViaVersionFix.getVal() > var23)) {
                  this.motionY *= (double)0.8F;
                  this.motionY = this.U(var4, this.motionY < (double)0.0F, this.motionY);
               } else {
                  this.motionY *= (double)0.5F;
               }

               this.motionZ *= (double)0.5F;
               if (var6) {
                  this.motionY -= 0.02;
               } else {
                  this.motionY -= var4 / (double)4.0F;
               }

               if (this.isCollidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + (double)0.6F - this.posY + var19, this.motionZ)) {
                  this.motionY = (double)0.3F;
               }
            }
         } else if (ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_13)) {
            double var7 = 0.08;
            double var9 = this.posY;
            float var11 = this.isSprinting() ? 0.9F : 0.8F;
            float var12 = 0.02F;
            float var13 = (float)EnchantmentHelper.C(this);
            if (var13 > 3.0F) {
               var13 = 3.0F;
            }

            if (!this.onGround) {
               var13 *= 0.5F;
            }

            if (var13 > 0.0F) {
               var11 += (0.54600006F - var11) * var13 / 3.0F;
               var12 += (this.getAIMoveSpeed() - var12) * var13 / 3.0F;
            }

            this.moveFlying(var1, var2, var12);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= (double)var11;
            this.motionY *= 0.8;
            this.motionZ *= (double)var11;
            if (!this.isSprinting()) {
               if (this.motionY <= (double)0.0F && Math.abs(this.motionY - 0.005) >= 0.003 && Math.abs(this.motionY - var7 / (double)16.0F) < 0.003) {
                  this.motionY = -0.003;
               } else {
                  this.motionY -= var7 / (double)16.0F;
               }
            }

            if (this.isCollidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + 0.6 - this.posY + var9, this.motionZ)) {
               this.motionY = 0.3;
            }
         } else {
            double var18 = this.posY;
            float var22 = 0.8F;
            float var10 = var22;
            float var26 = 0.02F;
            float var28 = (float)EnchantmentHelper.C(this);
            if (var28 > 3.0F) {
               var28 = 3.0F;
            }

            if (!this.onGround) {
               var28 *= 0.5F;
            }

            if (var28 > 0.0F) {
               var10 = var22 + (0.54600006F - var22) * var28 / 3.0F;
               var26 += (this.getAIMoveSpeed() - var26) * var28 / 3.0F;
            }

            this.moveFlying(var1, var2, var26);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= (double)var10;
            this.motionY *= (double)0.8F;
            this.motionZ *= (double)var10;
            this.motionY -= 0.02;
            if (this.isCollidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + (double)0.6F - this.posY + var18, this.motionZ)) {
               this.motionY = (double)0.3F;
            }
         }
      }

      this.q9 = this.limbSwingAmount;
      double var16 = this.posX - this.prevPosX;
      double var17 = this.posZ - this.prevPosZ;
      float var21 = MathHelper.sqrt_double(var16 * var16 + var17 * var17) * 4.0F;
      if (var21 > 1.0F) {
         var21 = 1.0F;
      }

      this.limbSwingAmount += (var21 - this.limbSwingAmount) * 0.4F;
      this.limbSwing += this.limbSwingAmount;
   }

   public double U(double var1, boolean var3, double var4) {
      if (this.isSprinting()) {
         return var4;
      } else {
         double var7;
         if (var3 && Math.abs(var4 - 0.005) >= 0.003 && Math.abs(var4 - var1 / (double)16.0F) < 0.003) {
            var7 = -0.003;
         } else {
            var7 = var4 - var1 / (double)16.0F;
         }

         return var7;
      }
   }

   public float getAIMoveSpeed() {
      return this.landMovementFactor;
   }

   public void setAIMoveSpeed(float var1) {
      this.landMovementFactor = var1;
   }

   public boolean attackEntityAsMob(Entity var1) {
      this.setLastAttacker(var1);
      return false;
   }

   public boolean isPlayerSleeping() {
      return false;
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote) {
         int var2 = this.getArrowCountInEntity();
         if (var2 > 0) {
            if (this.arrowHitTimer <= 0) {
               this.arrowHitTimer = 20 * (30 - var2);
            }

            --this.arrowHitTimer;
            if (this.arrowHitTimer <= 0) {
               this.setArrowCountInEntity(var2 - 1);
            }
         }

         for(int var3 = 0; var3 < 5; ++var3) {
            ItemStack var4 = this.previousEquipment[var3];
            ItemStack var5 = this.getEquipmentInSlot(var3);
            if (!ItemStack.areItemStacksEqual(var5, var4)) {
               ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S04PacketEntityEquipment(this.getEntityId(), var3, var5));
               if (var4 != null) {
                  this.attributeMap.h(var4.getAttributeModifiers());
               }

               if (var5 != null) {
                  this.attributeMap.applyAttributeModifiers(var5.getAttributeModifiers());
               }

               this.previousEquipment[var3] = var5 == null ? null : var5.copy();
            }
         }

         if (this.ticksExisted % 20 == 0) {
            this.getCombatTracker().reset();
         }
      }

      this.onLivingUpdate();
      double var10 = this.posX - this.prevPosX;
      double var11 = this.posZ - this.prevPosZ;
      float var6 = (float)(var10 * var10 + var11 * var11);
      float var7 = this.renderYawOffset;
      float var8 = 0.0F;
      this.qI = this.onGroundSpeedFactor;
      float var9 = 0.0F;
      if (var6 > 0.0025000002F) {
         var9 = 1.0F;
         var8 = (float)Math.sqrt((double)var6) * 3.0F;
         var7 = (float)MathHelper.atan2(var11, var10) * 180.0F / (float)Math.PI - 90.0F;
      }

      if (this.swingProgress > 0.0F) {
         var7 = this.rotationYaw;
      }

      if (!this.onGround) {
         var9 = 0.0F;
      }

      this.onGroundSpeedFactor += (var9 - this.onGroundSpeedFactor) * 0.3F;
      this.worldObj.theProfiler.startSection("headTurn");
      var8 = this.updateDistance(var7, var8);
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("rangeChecks");

      while(this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while(this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      while(this.renderYawOffset - this.prevRenderYawOffset < -180.0F) {
         this.prevRenderYawOffset -= 360.0F;
      }

      while(this.renderYawOffset - this.prevRenderYawOffset >= 180.0F) {
         this.prevRenderYawOffset += 360.0F;
      }

      while(this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      while(this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while(this.rotationYawHead - this.prevRotationYawHead < -180.0F) {
         this.prevRotationYawHead -= 360.0F;
      }

      while(this.rotationYawHead - this.prevRotationYawHead >= 180.0F) {
         this.prevRotationYawHead += 360.0F;
      }

      this.worldObj.theProfiler.endSection();
      this.qw += var8;
   }

   public float updateDistance(float var1, float var2) {
      float var3 = MathHelper.wrapAngleTo180_float(var1 - this.renderYawOffset);
      this.renderYawOffset += var3 * 0.3F;
      float var4 = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.renderYawOffset);
      boolean var5 = var4 < -90.0F || var4 >= 90.0F;
      if (var4 < -75.0F) {
         var4 = -75.0F;
      }

      if (var4 >= 75.0F) {
         var4 = 75.0F;
      }

      this.renderYawOffset = this.rotationYaw - var4;
      if (var4 * var4 > 2500.0F) {
         this.renderYawOffset += var4 * 0.2F;
      }

      if (var5) {
         var2 *= -1.0F;
      }

      return var2;
   }

   public void onLivingUpdate() {
      if (this.q5 > 0) {
         --this.q5;
      }

      if (this.newPosRotationIncrements > 0) {
         double var6 = this.posX + (this.qt - this.posX) / (double)this.newPosRotationIncrements;
         double var8 = this.posY + (this.qD - this.posY) / (double)this.newPosRotationIncrements;
         double var10 = this.posZ + (this.q8 - this.posZ) / (double)this.newPosRotationIncrements;
         double var12 = MathHelper.wrapAngleTo180_double(this.q4 - (double)this.rotationYaw);
         this.rotationYaw = (float)((double)this.rotationYaw + var12 / (double)this.newPosRotationIncrements);
         this.rotationPitch = (float)((double)this.rotationPitch + (this.qG - (double)this.rotationPitch) / (double)this.newPosRotationIncrements);
         --this.newPosRotationIncrements;
         this.setPosition(var6, var8, var10);
         this.setRotation(this.rotationYaw, this.rotationPitch);
      } else if (!this.isServerWorld()) {
         this.motionX *= 0.98;
         this.motionY *= 0.98;
         this.motionZ *= 0.98;
      }

      Vec3 var14 = new Vec3(this.motionX, this.motionY, this.motionZ);
      if (ProtocolVersionUtil.isAtLeast1_21_5()) {
         if (var14.t() < 9.0E-6) {
            this.motionX = (double)0.0F;
            this.motionZ = (double)0.0F;
         }
      } else {
         int var7 = ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion();
         if (Math.abs(this.motionX) < (var7 <= 47 ? 0.005 : 0.003)) {
            this.motionX = (double)0.0F;
         }

         if (Math.abs(this.motionY) < (var7 <= 47 ? 0.005 : 0.003)) {
            this.motionY = (double)0.0F;
         }

         if (Math.abs(this.motionZ) < (var7 <= 47 ? 0.005 : 0.003)) {
            this.motionZ = (double)0.0F;
         }
      }

      this.worldObj.theProfiler.startSection("ai");
      if (this.isMovementBlocked()) {
         this.isJumping = false;
         this.moveStrafing = 0.0F;
         this.moveForward = 0.0F;
         this.qy = 0.0F;
      } else if (this.isServerWorld()) {
         this.worldObj.theProfiler.startSection("newAi");
         this.updateEntityActionState();
         this.worldObj.theProfiler.endSection();
      }

      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("jump");
      if (this.isJumping) {
         if (this.isInWater()) {
            this.Y();
         } else if (this.isInLava()) {
            this.handleJumpLava();
         } else if (this.onGround && this.q5 == 0) {
            this.jump();
            this.q5 = 10;
         }
      } else {
         this.q5 = 0;
      }

      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("jump");
      boolean var15 = Minecraft.getMinecraft().thePlayer != null && this.getEntityId() == Minecraft.getMinecraft().thePlayer.getEntityId();
      boolean var16 = !ProtocolVersionUtil.isAtLeast1_13() || !PlayerEyeHeightHelper.isFlying();
      if (var15) {
         if (this.isJumping && var16) {
            double var4;
            if (this.isInLava()) {
               var4 = ViaVersionFix.getVal();
            } else {
               var4 = ViaVersionFix.getVal_2();
            }

            boolean var9 = this.isInWater() && var4 > (double)0.0F;
            double var19 = (double)this.getEyeHeight() < 0.4 ? (double)0.0F : 0.4;
            boolean var21 = var9 && (!this.onGround || var4 > var19);
            boolean var13 = ProtocolVersionUtil.isAtLeast1_13() ? var21 : this.isInWater();
            if (var13) {
               this.Y();
            } else if (this.isInLava()) {
               this.handleJumpLava();
            } else if (this.onGround && this.q5 == 0) {
               this.jump();
               this.q5 = 10;
            }
         } else {
            this.q5 = 0;
         }
      } else if (this.isJumping) {
         double var2;
         if (this.isInLava()) {
            var2 = ViaVersionFix.getVal();
         } else {
            var2 = ViaVersionFix.getVal_2();
         }

         boolean var17 = this.isInWater() && var2 > (double)0.0F;
         double var20 = (double)this.getEyeHeight() < 0.4 ? (double)0.0F : 0.4;
         boolean var22 = var17 && (!this.onGround || var2 > var20);
         boolean var23 = ProtocolVersionUtil.isAtLeast1_13() ? var22 : this.isInWater();
         if (var23) {
            this.Y();
         } else if (this.isInLava()) {
            this.handleJumpLava();
         } else if (this.onGround && this.q5 == 0) {
            this.jump();
            this.q5 = 10;
         }
      } else {
         this.q5 = 0;
      }

      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("travel");
      if (ProtocolVersionUtil.isAtLeast1_21_5()) {
         Vec2f var18 = this.i(Minecraft.getMinecraft().thePlayer, Minecraft.getMinecraft().thePlayer.movementInput.Y());
         this.moveStrafing = var18.x;
         this.moveForward = var18.y;
      } else {
         this.moveStrafing *= 0.98F;
         this.moveForward *= 0.98F;
      }

      this.qy *= 0.9F;
      this.moveEntityWithHeading(this.moveStrafing, this.moveForward);
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("push");
      if (!this.worldObj.isRemote) {
         this.collideWithNearbyEntities();
      }

      this.worldObj.theProfiler.endSection();
   }

   public Vec2f i(EntityPlayerSP var1, Vec2f var2) {
      if (var2.lengthSquared() == 0.0F) {
         return var2;
      } else {
         Vec2f var3 = var2.computeVec2f(0.98F);
         if (var1.isUsingItem() && !this.isRiding()) {
            var3 = var3.computeVec2f((float)var1.Tw);
         }

         if (var1.movementInput.k) {
            float var4 = (float)var1.movementInput.B;
            var3 = var3.computeVec2f(var4);
         }

         return s(var3);
      }
   }

   public static Vec2f s(Vec2f var0) {
      float var1 = var0.length();
      if (var1 <= 0.0F) {
         return var0;
      } else {
         Vec2f var2 = var0.computeVec2f(1.0F / var1);
         float var3 = g(var2);
         float var4 = Math.min(var1 * var3, 1.0F);
         return var2.computeVec2f(var4);
      }
   }

   public static float g(Vec2f var0) {
      float var1 = Math.abs(var0.x);
      float var2 = Math.abs(var0.y);
      float var3 = var2 > var1 ? var1 / var2 : var2 / var1;
      return u(1.0F + h(var3));
   }

   public static float h(float var0) {
      return var0 * var0;
   }

   public static float u(float var0) {
      return (float)Math.sqrt((double)var0);
   }

   public void updateEntityActionState() {
   }

   public void collideWithNearbyEntities() {
      List var2 = this.worldObj.getEntitiesInAABBexcluding(this, this.getEntityBoundingBox().p((double)0.2F, (double)0.0F, (double)0.2F), Predicates.and(EntitySelectors.NOT_SPECTATING, new EntityLivingBase$1(this)));
      if (!var2.isEmpty()) {
         for(int var3 = 0; var3 < var2.size(); ++var3) {
            Entity var4 = (Entity)var2.get(var3);
            this.collideWithEntity(var4);
         }
      }

   }

   public void collideWithEntity(Entity var1) {
      var1.applyEntityCollision(this);
   }

   public void mountEntity(Entity var1) {
      if (this.ridingEntity != null && var1 == null) {
         if (!this.worldObj.isRemote) {
            this.dismountEntity(this.ridingEntity);
         }

         if (this.ridingEntity != null) {
            this.ridingEntity.riddenByEntity = null;
         }

         this.ridingEntity = null;
      } else {
         super.mountEntity(var1);
      }

   }

   public void updateRidden() {
      super.updateRidden();
      this.qI = this.onGroundSpeedFactor;
      this.onGroundSpeedFactor = 0.0F;
      this.fallDistance = 0.0F;
   }

   public void setPositionAndRotation2(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
      this.qt = var1;
      this.qD = var3;
      this.q8 = var5;
      this.q4 = (double)var7;
      this.qG = (double)var8;
      this.newPosRotationIncrements = var9;
   }

   public void setJumping(boolean var1) {
      this.isJumping = var1;
   }

   public void onItemPickup(Entity var1, int var2) {
      if (!var1.isDead && !this.worldObj.isRemote) {
         EntityTracker var3 = ((WorldServer)this.worldObj).getEntityTracker();
         if (var1 instanceof EntityItem) {
            var3.sendToAllTrackingEntity(var1, new S0DPacketCollectItem(var1.getEntityId(), this.getEntityId()));
         }

         if (var1 instanceof EntityArrow) {
            var3.sendToAllTrackingEntity(var1, new S0DPacketCollectItem(var1.getEntityId(), this.getEntityId()));
         }

         if (var1 instanceof EntityXPOrb) {
            var3.sendToAllTrackingEntity(var1, new S0DPacketCollectItem(var1.getEntityId(), this.getEntityId()));
         }
      }

   }

   public boolean canEntityBeSeen(Entity var1) {
      return this.worldObj.rayTraceBlocks(new Vec3(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ), new Vec3(var1.posX, var1.posY + (double)var1.getEyeHeight(), var1.posZ)) == null;
   }

   public Vec3 getLookVec() {
      return this.getLook(1.0F);
   }

   public Vec3 getLook(float var1) {
      if (this == MinecraftHolder.mc.thePlayer) {
         AimEvent var5 = new AimEvent();
         var5.fire(this.rotationYaw, this.rotationPitch, this.prevRotationYaw, this.prevRotationPitch);
         if (var1 == 1.0F) {
            return this.getVectorForRotation(var5.getAmount_2(), var5.getAmount());
         } else {
            float var6 = this.prevRotationPitch + (var5.getAmount_2() - var5.getAmount_4()) * var1;
            float var4 = this.prevRotationYaw + (var5.getAmount() - var5.getAmount_3()) * var1;
            return this.getVectorForRotation(var6, var4);
         }
      } else if (var1 == 1.0F) {
         return this.getVectorForRotation(this.rotationPitch, this.rotationYaw);
      } else {
         float var2 = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * var1;
         float var3 = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * var1;
         return this.getVectorForRotation(var2, var3);
      }
   }

   public Vec3 o(float var1) {
      if (var1 == 1.0F) {
         return new Vec3(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
      } else {
         double var2 = this.prevPosX + (this.posX - this.prevPosX) * (double)var1;
         double var4 = this.prevPosY + (this.posY - this.prevPosY) * (double)var1 + (double)this.getEyeHeight();
         double var6 = this.prevPosZ + (this.posZ - this.prevPosZ) * (double)var1;
         return new Vec3(var2, var4, var6);
      }
   }

   public float getSwingProgress(float var1) {
      float var2 = this.swingProgress - this.prevSwingProgress;
      if (var2 < 0.0F) {
         ++var2;
      }

      return this.prevSwingProgress + var2 * var1;
   }

   public boolean isServerWorld() {
      return !this.worldObj.isRemote;
   }

   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   public boolean canBePushed() {
      return !this.isDead;
   }

   public void setBeenAttacked() {
      this.velocityChanged = this.rand.nextDouble() >= this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue();
   }

   public float getRotationYawHead() {
      return this.rotationYawHead;
   }

   public void setRotationYawHead(float var1) {
      this.rotationYawHead = var1;
   }

   public void setRenderYawOffset(float var1) {
      this.renderYawOffset = var1;
   }

   public float getAbsorptionAmount() {
      return this.absorptionAmount;
   }

   public void setAbsorptionAmount(float var1) {
      if (var1 < 0.0F) {
         var1 = 0.0F;
      }

      this.absorptionAmount = var1;
   }

   public Team getTeam() {
      return this.worldObj.getScoreboard().getPlayersTeam(this.getUniqueID().toString());
   }

   public boolean isOnSameTeam(EntityLivingBase var1) {
      return this.isOnTeam(var1.getTeam());
   }

   public boolean isOnTeam(Team var1) {
      return this.getTeam() != null ? this.getTeam().isSameTeam(var1) : false;
   }

   public void X() {
   }

   public void x() {
   }

   public void markPotionsDirty() {
      this.potionsNeedUpdate = true;
   }

   public int z() {
      return this.hurtTime;
   }

   static {
      sprintingSpeedBoostModifier = (new AttributeModifier(sprintingSpeedBoostModifierUUID, "Sprinting speed boost", (double)0.3F, 2)).setSaved(false);
   }
}
