package net.minecraft.entity.passive;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.ai.EntityAISit;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public abstract class EntityTameable extends EntityAnimal implements IEntityOwnable {
   public EntityAISit aiSit = new EntityAISit(this);

   public EntityTameable(World var1) {
      super(var1);
      this.setupTamedAI();
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(17, "");
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      if (this.getOwnerId() == null) {
         var1.setString("OwnerUUID", "");
      } else {
         var1.setString("OwnerUUID", this.getOwnerId());
      }

      var1.setBoolean("Sitting", this._w());
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      String var3 = "";
      if (var1.hasKey("OwnerUUID", 8)) {
         var3 = var1.getString("OwnerUUID");
      } else {
         String var4 = var1.getString("Owner");
         var3 = PreYggdrasilConverter.getStringUUIDFromName(var4);
      }

      if (var3.length() > 0) {
         this.setOwnerId(var3);
         this.setTamed(true);
      }

      this.aiSit.setSitting(var1.getBoolean("Sitting"));
      this.setSitting(var1.getBoolean("Sitting"));
   }

   public void playTameEffect(boolean var1) {
      EnumParticleTypes var3 = EnumParticleTypes.HEART;
      if (!var1) {
         var3 = EnumParticleTypes.SMOKE_NORMAL;
      }

      for(int var4 = 0; var4 < 7; ++var4) {
         double var5 = this.rand.nextGaussian() * 0.02;
         double var7 = this.rand.nextGaussian() * 0.02;
         double var9 = this.rand.nextGaussian() * 0.02;
         this.worldObj.spawnParticle(var3, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, this.posY + (double)0.5F + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, var5, var7, var9, new int[0]);
      }

   }

   public void handleStatusUpdate(byte var1) {
      if (var1 == 7) {
         this.playTameEffect(true);
      } else if (var1 == 6) {
         this.playTameEffect(false);
      } else {
         super.handleStatusUpdate(var1);
      }

   }

   public boolean WAlt() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 4) != 0;
   }

   public void setTamed(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(16);
      if (var1) {
         this.dataWatcher.updateObject(16, (byte)(var3 | 4));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var3 & -5));
      }

      this.setupTamedAI();
   }

   public void setupTamedAI() {
   }

   public boolean _w() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setSitting(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(16);
      if (var1) {
         this.dataWatcher.updateObject(16, (byte)(var3 | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var3 & -2));
      }

   }

   public String getOwnerId() {
      return this.dataWatcher.getWatchableObjectString(17);
   }

   public void setOwnerId(String var1) {
      this.dataWatcher.updateObject(17, var1);
   }

   public EntityLivingBase getOwner() {
      try {
         UUID var1 = UUID.fromString(this.getOwnerId());
         return var1 == null ? null : this.worldObj.getPlayerEntityByUUID(var1);
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }

   public boolean isOwner(EntityLivingBase var1) {
      return var1 == this.getOwner();
   }

   public EntityAISit getAISit() {
      return this.aiSit;
   }

   public boolean shouldAttackEntity(EntityLivingBase var1, EntityLivingBase var2) {
      return true;
   }

   public Team getTeam() {
      if (this.WAlt()) {
         EntityLivingBase var1 = this.getOwner();
         if (var1 != null) {
            return var1.getTeam();
         }
      }

      return super.getTeam();
   }

   public boolean isOnSameTeam(EntityLivingBase var1) {
      if (this.WAlt()) {
         EntityLivingBase var2 = this.getOwner();
         if (var1 == var2) {
            return true;
         }

         if (var2 != null) {
            return var2.isOnSameTeam(var1);
         }
      }

      return super.isOnSameTeam(var1);
   }

   public void onDeath(DamageSource var1) {
      if (!this.worldObj.isRemote && this.worldObj.getGameRules().getBoolean("showDeathMessages") && this.hasCustomName() && this.getOwner() instanceof EntityPlayerMP) {
         ((EntityPlayerMP)this.getOwner()).addChatMessage(this.getCombatTracker().getDeathMessage());
      }

      super.onDeath(var1);
   }

   public Entity getOwner2() {
      return this.getOwner();
   }
}
