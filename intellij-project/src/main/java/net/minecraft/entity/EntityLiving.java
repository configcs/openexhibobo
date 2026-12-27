package net.minecraft.entity;

import client.minecraft.Reflector;
import java.util.UUID;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.EntitySenses;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.scoreboard.Team;
import net.minecraft.src.Config;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityLiving extends EntityLivingBase {
   public int livingSoundTime;
   public int experienceValue;
   public EntityLookHelper lookHelper;
   public EntityMoveHelper moveHelper;
   public EntityJumpHelper jumpHelper;
   public EntityBodyHelper bodyHelper;
   public PathNavigate navigator;
   public final EntityAITasks tasks;
   public final EntityAITasks targetTasks;
   public EntityLivingBase attackTarget;
   public EntitySenses senses;
   public ItemStack[] equipment = new ItemStack[5];
   public float[] equipmentDropChances = new float[5];
   public boolean canPickUpLoot;
   public boolean persistenceRequired;
   public boolean isLeashed;
   public Entity leashedToEntity;
   public NBTTagCompound leashNBTTag;
   public UUID Kn = null;
   public String Ky = null;

   public EntityLiving(World var1) {
      super(var1);
      this.tasks = new EntityAITasks(var1 != null && var1.theProfiler != null ? var1.theProfiler : null);
      this.targetTasks = new EntityAITasks(var1 != null && var1.theProfiler != null ? var1.theProfiler : null);
      this.lookHelper = new EntityLookHelper(this);
      this.moveHelper = new EntityMoveHelper(this);
      this.jumpHelper = new EntityJumpHelper(this);
      this.bodyHelper = new EntityBodyHelper(this);
      this.navigator = this.getNewNavigator(var1);
      this.senses = new EntitySenses(this);

      for(int var3 = 0; var3 < this.equipmentDropChances.length; ++var3) {
         this.equipmentDropChances[var3] = 0.085F;
      }

   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)16.0F);
   }

   public PathNavigate getNewNavigator(World var1) {
      return new PathNavigateGround(this, var1);
   }

   public EntityLookHelper getLookHelper() {
      return this.lookHelper;
   }

   public EntityMoveHelper getMoveHelper() {
      return this.moveHelper;
   }

   public EntityJumpHelper getJumpHelper() {
      return this.jumpHelper;
   }

   public PathNavigate getNavigator() {
      return this.navigator;
   }

   public EntitySenses getEntitySenses() {
      return this.senses;
   }

   public EntityLivingBase getAttackTarget() {
      return this.attackTarget;
   }

   public void setAttackTarget(EntityLivingBase var1) {
      this.attackTarget = var1;
      Reflector.invokeStatic(Reflector.reflectorMethod_50, new Object[]{this, var1});
   }

   public boolean canAttackClass(Class var1) {
      return var1 != EntityGhast.class;
   }

   public void eatGrassBonus() {
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(15, (byte)0);
   }

   public int getTalkInterval() {
      return 80;
   }

   public void playLivingSound() {
      String var1 = this.getLivingSound();
      if (var1 != null) {
         this.playSound(var1, this.getSoundVolume(), this.getSoundPitch());
      }

   }

   public void onEntityUpdate() {
      super.onEntityUpdate();
      this.worldObj.theProfiler.startSection("mobBaseTick");
      if (this.isEntityAlive() && this.rand.nextInt(1000) < this.livingSoundTime++) {
         this.livingSoundTime = -this.getTalkInterval();
         this.playLivingSound();
      }

      this.worldObj.theProfiler.endSection();
   }

   public int getExperiencePoints(EntityPlayer var1) {
      if (this.experienceValue > 0) {
         int var3 = this.experienceValue;
         ItemStack[] var4 = this.getInventory();

         for(int var5 = 0; var5 < var4.length; ++var5) {
            if (var4[var5] != null && this.equipmentDropChances[var5] <= 1.0F) {
               var3 += 1 + this.rand.nextInt(3);
            }
         }

         return var3;
      } else {
         return this.experienceValue;
      }
   }

   public void spawnExplosionParticle() {
      if (this.worldObj.isRemote) {
         for(int var2 = 0; var2 < 20; ++var2) {
            double var3 = this.rand.nextGaussian() * 0.02;
            double var5 = this.rand.nextGaussian() * 0.02;
            double var7 = this.rand.nextGaussian() * 0.02;
            double var9 = (double)10.0F;
            this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width - var3 * var9, this.posY + (double)(this.rand.nextFloat() * this.height) - var5 * var9, this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width - var7 * var9, var3, var5, var7, new int[0]);
         }
      } else {
         this.worldObj.setEntityState(this, (byte)20);
      }

   }

   public void handleStatusUpdate(byte var1) {
      if (var1 == 20) {
         this.spawnExplosionParticle();
      } else {
         super.handleStatusUpdate(var1);
      }

   }

   public void onUpdate() {
      if (Config.S6() && this.U()) {
         this.L();
      } else {
         super.onUpdate();
         if (!this.worldObj.isRemote) {
            this.updateLeashedState();
         }
      }

   }

   public float updateDistance(float var1, float var2) {
      this.bodyHelper.updateRenderAngles();
      return var2;
   }

   public String getLivingSound() {
      return null;
   }

   public Item getDropItem() {
      return null;
   }

   public void dropFewItems(boolean var1, int var2) {
      Item var4 = this.getDropItem();
      if (var4 != null) {
         int var5 = this.rand.nextInt(3);
         if (var2 > 0) {
            var5 += this.rand.nextInt(var2 + 1);
         }

         for(int var6 = 0; var6 < var5; ++var6) {
            this.dropItem(var4, 1);
         }
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setBoolean("CanPickUpLoot", this.canPickUpLoot());
      var1.setBoolean("PersistenceRequired", this.persistenceRequired);
      NBTTagList var3 = new NBTTagList();

      for(int var4 = 0; var4 < this.equipment.length; ++var4) {
         NBTTagCompound var5 = new NBTTagCompound();
         if (this.equipment[var4] != null) {
            this.equipment[var4].writeToNBT(var5);
         }

         var3.appendTag(var5);
      }

      var1.setTag("Equipment", var3);
      NBTTagList var7 = new NBTTagList();

      for(int var8 = 0; var8 < this.equipmentDropChances.length; ++var8) {
         var7.appendTag(new NBTTagFloat(this.equipmentDropChances[var8]));
      }

      var1.setTag("DropChances", var7);
      var1.setBoolean("Leashed", this.isLeashed);
      if (this.leashedToEntity != null) {
         NBTTagCompound var9 = new NBTTagCompound();
         if (this.leashedToEntity instanceof EntityLivingBase) {
            var9.setLong("UUIDMost", this.leashedToEntity.getUniqueID().getMostSignificantBits());
            var9.setLong("UUIDLeast", this.leashedToEntity.getUniqueID().getLeastSignificantBits());
         } else if (this.leashedToEntity instanceof EntityHanging) {
            BlockPos var6 = ((EntityHanging)this.leashedToEntity).getHangingPosition();
            var9.setInteger("X", var6.getX());
            var9.setInteger("Y", var6.getY());
            var9.setInteger("Z", var6.getZ());
         }

         var1.setTag("Leash", var9);
      }

      if (this.isAIDisabled()) {
         var1.setBoolean("NoAI", this.isAIDisabled());
      }

   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      if (var1.hasKey("CanPickUpLoot", 1)) {
         this.setCanPickUpLoot(var1.getBoolean("CanPickUpLoot"));
      }

      this.persistenceRequired = var1.getBoolean("PersistenceRequired");
      if (var1.hasKey("Equipment", 9)) {
         NBTTagList var3 = var1.getTagList("Equipment", 10);

         for(int var4 = 0; var4 < this.equipment.length; ++var4) {
            this.equipment[var4] = ItemStack.loadItemStackFromNBT(var3.getCompoundTagAt(var4));
         }
      }

      if (var1.hasKey("DropChances", 9)) {
         NBTTagList var5 = var1.getTagList("DropChances", 5);

         for(int var6 = 0; var6 < var5.tagCount(); ++var6) {
            this.equipmentDropChances[var6] = var5.getFloatAt(var6);
         }
      }

      this.isLeashed = var1.getBoolean("Leashed");
      if (this.isLeashed && var1.hasKey("Leash", 10)) {
         this.leashNBTTag = var1.getCompoundTag("Leash");
      }

      this.setNoAI(var1.getBoolean("NoAI"));
   }

   public void setMoveForward(float var1) {
      this.moveForward = var1;
   }

   public void setAIMoveSpeed(float var1) {
      super.setAIMoveSpeed(var1);
      this.setMoveForward(var1);
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      this.worldObj.theProfiler.startSection("looting");
      if (!this.worldObj.isRemote && this.canPickUpLoot() && !this.qi && this.worldObj.getGameRules().getBoolean("mobGriefing")) {
         for(EntityItem var3 : client.util.DecompilerRuntime.<EntityItem>asIterable(this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.getEntityBoundingBox().p((double)1.0F, (double)0.0F, (double)1.0F)))) {
            if (!var3.isDead && var3.getEntityItem() != null && !var3.cannotPickup()) {
               this.updateEquipmentIfNeeded(var3);
            }
         }
      }

      this.worldObj.theProfiler.endSection();
   }

   public void updateEquipmentIfNeeded(EntityItem var1) {
      ItemStack var3 = var1.getEntityItem();
      int var4 = getArmorPosition(var3);
      if (var4 > -1) {
         boolean var5 = true;
         ItemStack var6 = this.getEquipmentInSlot(var4);
         if (var6 != null) {
            if (var4 == 0) {
               if (var3.getItem() instanceof ItemSword && !(var6.getItem() instanceof ItemSword)) {
                  var5 = true;
               } else if (var3.getItem() instanceof ItemSword && var6.getItem() instanceof ItemSword) {
                  ItemSword var9 = (ItemSword)var3.getItem();
                  ItemSword var11 = (ItemSword)var6.getItem();
                  if (var9.getDamageVsEntity() != var11.getDamageVsEntity()) {
                     var5 = var9.getDamageVsEntity() > var11.getDamageVsEntity();
                  } else {
                     var5 = var3.getMetadata() > var6.getMetadata() || var3.hasTagCompound() && !var6.hasTagCompound();
                  }
               } else if (var3.getItem() instanceof ItemBow && var6.getItem() instanceof ItemBow) {
                  var5 = var3.hasTagCompound() && !var6.hasTagCompound();
               } else {
                  var5 = false;
               }
            } else if (var3.getItem() instanceof ItemArmor && !(var6.getItem() instanceof ItemArmor)) {
               var5 = true;
            } else if (var3.getItem() instanceof ItemArmor && var6.getItem() instanceof ItemArmor) {
               ItemArmor var7 = (ItemArmor)var3.getItem();
               ItemArmor var8 = (ItemArmor)var6.getItem();
               if (var7.damageReduceAmount != var8.damageReduceAmount) {
                  var5 = var7.damageReduceAmount > var8.damageReduceAmount;
               } else {
                  var5 = var3.getMetadata() > var6.getMetadata() || var3.hasTagCompound() && !var6.hasTagCompound();
               }
            } else {
               var5 = false;
            }
         }

         if (var5 && this.b(var3)) {
            if (var6 != null && this.rand.nextFloat() - 0.1F < this.equipmentDropChances[var4]) {
               this.entityDropItem(var6, 0.0F);
            }

            if (var3.getItem() == Items.diamond && var1.getThrower() != null) {
               EntityPlayer var10 = this.worldObj.getPlayerEntityByName(var1.getThrower());
               if (var10 != null) {
                  var10.triggerAchievement(AchievementList.diamondsToYou);
               }
            }

            this.setCurrentItemOrArmor(var4, var3);
            this.equipmentDropChances[var4] = 2.0F;
            this.persistenceRequired = true;
            this.onItemPickup(var1, 1);
            var1.setDead();
         }
      }

   }

   public boolean b(ItemStack var1) {
      return true;
   }

   public boolean canDespawn() {
      return true;
   }

   public void despawnEntity() {
      Object var2 = null;
      Object var3 = Reflector.getObjectForReflectorField(Reflector.reflectorField_9);
      Object var4 = Reflector.getObjectForReflectorField(Reflector.reflectorField_7);
      if (this.persistenceRequired) {
         this.qX = 0;
      } else if ((this.qX & 31) == 31 && (var2 = Reflector.invokeStaticObject(Reflector.reflectorMethod_37, new Object[]{this})) != var3) {
         if (var2 == var4) {
            this.qX = 0;
         } else {
            this.setDead();
         }
      } else {
         EntityPlayer var5 = this.worldObj.getClosestPlayerToEntity(this, (double)-1.0F);
         if (var5 != null) {
            double var6 = var5.posX - this.posX;
            double var8 = var5.posY - this.posY;
            double var10 = var5.posZ - this.posZ;
            double var12 = var6 * var6 + var8 * var8 + var10 * var10;
            if (this.canDespawn() && var12 > (double)16384.0F) {
               this.setDead();
            }

            if (this.qX > 600 && this.rand.nextInt(800) == 0 && var12 > (double)1024.0F && this.canDespawn()) {
               this.setDead();
            } else if (var12 < (double)1024.0F) {
               this.qX = 0;
            }
         }
      }

   }

   public final void updateEntityActionState() {
      ++this.qX;
      this.worldObj.theProfiler.startSection("checkDespawn");
      this.despawnEntity();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("sensing");
      this.senses.clearSensingCache();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("targetSelector");
      this.targetTasks.onUpdateTasks();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("goalSelector");
      this.tasks.onUpdateTasks();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("navigation");
      this.navigator.onUpdateNavigation();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("mob tick");
      this.updateAITasks();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("controls");
      this.worldObj.theProfiler.startSection("move");
      this.moveHelper.onUpdateMoveHelper();
      this.worldObj.theProfiler.endStartSection("look");
      this.lookHelper.onUpdateLook();
      this.worldObj.theProfiler.endStartSection("jump");
      this.jumpHelper.doJump();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.endSection();
   }

   public void updateAITasks() {
   }

   public int getVerticalFaceSpeed() {
      return 40;
   }

   public void faceEntity(Entity var1, float var2, float var3) {
      double var5 = var1.posX - this.posX;
      double var7 = var1.posZ - this.posZ;
      double var9;
      if (var1 instanceof EntityLivingBase var11) {
         var9 = var11.posY + (double)var11.getEyeHeight() - (this.posY + (double)this.getEyeHeight());
      } else {
         var9 = (var1.getEntityBoundingBox().minY + var1.getEntityBoundingBox().maxY) / (double)2.0F - (this.posY + (double)this.getEyeHeight());
      }

      double var15 = (double)MathHelper.sqrt_double(var5 * var5 + var7 * var7);
      float var13 = (float)(MathHelper.atan2(var7, var5) * (double)180.0F / Math.PI) - 90.0F;
      float var14 = (float)(-(MathHelper.atan2(var9, var15) * (double)180.0F / Math.PI));
      this.rotationPitch = this.updateRotation(this.rotationPitch, var14, var3);
      this.rotationYaw = this.updateRotation(this.rotationYaw, var13, var2);
   }

   public float updateRotation(float var1, float var2, float var3) {
      float var4 = MathHelper.wrapAngleTo180_float(var2 - var1);
      if (var4 > var3) {
         var4 = var3;
      }

      if (var4 < -var3) {
         var4 = -var3;
      }

      return var1 + var4;
   }

   public boolean getCanSpawnHere() {
      return true;
   }

   public boolean isNotColliding() {
      return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this) && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty() && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox());
   }

   public float getRenderSizeModifier() {
      return 1.0F;
   }

   public int getMaxSpawnedInChunk() {
      return 4;
   }

   public int getMaxFallHeight() {
      if (this.getAttackTarget() == null) {
         return 3;
      } else {
         int var1 = (int)(this.getHealth() - this.getMaxHealth() * 0.33F);
         var1 -= (3 - this.worldObj.getDifficulty().getDifficultyId()) * 4;
         if (var1 < 0) {
            var1 = 0;
         }

         return var1 + 3;
      }
   }

   public ItemStack getHeldItem() {
      return this.equipment[0];
   }

   public ItemStack getEquipmentInSlot(int var1) {
      return this.equipment[var1];
   }

   public ItemStack getCurrentArmor(int var1) {
      return this.equipment[var1 + 1];
   }

   public void setCurrentItemOrArmor(int var1, ItemStack var2) {
      this.equipment[var1] = var2;
   }

   public ItemStack[] getInventory() {
      return this.equipment;
   }

   public void dropEquipment(boolean var1, int var2) {
      for(int var4 = 0; var4 < this.getInventory().length; ++var4) {
         ItemStack var5 = this.getEquipmentInSlot(var4);
         boolean var6 = this.equipmentDropChances[var4] > 1.0F;
         if (var5 != null && (var1 || var6) && this.rand.nextFloat() - (float)var2 * 0.01F < this.equipmentDropChances[var4]) {
            if (!var6 && var5.isItemStackDamageable()) {
               int var7 = Math.max(var5.getMaxDamage() - 25, 1);
               int var8 = var5.getMaxDamage() - this.rand.nextInt(this.rand.nextInt(var7) + 1);
               if (var8 > var7) {
                  var8 = var7;
               }

               if (var8 < 1) {
                  var8 = 1;
               }

               var5.setItemDamage(var8);
            }

            this.entityDropItem(var5, 0.0F);
         }
      }

   }

   public void setEquipmentBasedOnDifficulty(DifficultyInstance var1) {
      if (this.rand.nextFloat() < 0.15F * var1.getClampedAdditionalDifficulty()) {
         int var3 = this.rand.nextInt(2);
         float var4 = this.worldObj.getDifficulty() == EnumDifficulty.HARD ? 0.1F : 0.25F;
         if (this.rand.nextFloat() < 0.095F) {
            ++var3;
         }

         if (this.rand.nextFloat() < 0.095F) {
            ++var3;
         }

         if (this.rand.nextFloat() < 0.095F) {
            ++var3;
         }

         for(int var5 = 3; var5 >= 0; --var5) {
            ItemStack var6 = this.getCurrentArmor(var5);
            if (var5 < 3 && this.rand.nextFloat() < var4) {
               break;
            }

            if (var6 == null) {
               Item var7 = getArmorItemForSlot(var5 + 1, var3);
               if (var7 != null) {
                  this.setCurrentItemOrArmor(var5 + 1, new ItemStack(var7));
               }
            }
         }
      }

   }

   public static int getArmorPosition(ItemStack var0) {
      if (var0.getItem() != Item.getItemFromBlock(Blocks.pumpkin) && var0.getItem() != Items.skull) {
         if (var0.getItem() instanceof ItemArmor) {
            switch (((ItemArmor)var0.getItem()).armorType) {
               case 0 -> {
                  return 4;
               }
               case 1 -> {
                  return 3;
               }
               case 2 -> {
                  return 2;
               }
               case 3 -> {
                  return 1;
               }
            }
         }

         return 0;
      } else {
         return 4;
      }
   }

   public static Item getArmorItemForSlot(int var0, int var1) {
      switch (var0) {
         case 4:
            if (var1 == 0) {
               return Items.leather_helmet;
            } else if (var1 == 1) {
               return Items.golden_helmet;
            } else if (var1 == 2) {
               return Items.chainmail_helmet;
            } else if (var1 == 3) {
               return Items.iron_helmet;
            } else if (var1 == 4) {
               return Items.diamond_helmet;
            }
         case 3:
            if (var1 == 0) {
               return Items.leather_chestplate;
            } else if (var1 == 1) {
               return Items.golden_chestplate;
            } else if (var1 == 2) {
               return Items.chainmail_chestplate;
            } else if (var1 == 3) {
               return Items.iron_chestplate;
            } else if (var1 == 4) {
               return Items.diamond_chestplate;
            }
         case 2:
            if (var1 == 0) {
               return Items.leather_leggings;
            } else if (var1 == 1) {
               return Items.golden_leggings;
            } else if (var1 == 2) {
               return Items.chainmail_leggings;
            } else if (var1 == 3) {
               return Items.iron_leggings;
            } else if (var1 == 4) {
               return Items.diamond_leggings;
            }
         case 1:
            if (var1 == 0) {
               return Items.leather_boots;
            } else if (var1 == 1) {
               return Items.golden_boots;
            } else if (var1 == 2) {
               return Items.chainmail_boots;
            } else if (var1 == 3) {
               return Items.iron_boots;
            } else if (var1 == 4) {
               return Items.diamond_boots;
            }
         default:
            return null;
      }
   }

   public void setEnchantmentBasedOnDifficulty(DifficultyInstance var1) {
      float var3 = var1.getClampedAdditionalDifficulty();
      if (this.getHeldItem() != null && this.rand.nextFloat() < 0.25F * var3) {
         EnchantmentHelper.addRandomEnchantment(this.rand, this.getHeldItem(), (int)(5.0F + var3 * (float)this.rand.nextInt(18)));
      }

      for(int var4 = 0; var4 < 4; ++var4) {
         ItemStack var5 = this.getCurrentArmor(var4);
         if (var5 != null && this.rand.nextFloat() < 0.5F * var3) {
            EnchantmentHelper.addRandomEnchantment(this.rand, var5, (int)(5.0F + var3 * (float)this.rand.nextInt(18)));
         }
      }

   }

   public IEntityLivingData onInitialSpawn(DifficultyInstance var1, IEntityLivingData var2) {
      this.getEntityAttribute(SharedMonsterAttributes.followRange).applyModifier(new AttributeModifier("Random spawn bonus", this.rand.nextGaussian() * 0.05, 1));
      return var2;
   }

   public boolean canBeSteered() {
      return false;
   }

   public void enablePersistence() {
      this.persistenceRequired = true;
   }

   public void setEquipmentDropChance(int var1, float var2) {
      this.equipmentDropChances[var1] = var2;
   }

   public boolean canPickUpLoot() {
      return this.canPickUpLoot;
   }

   public void setCanPickUpLoot(boolean var1) {
      this.canPickUpLoot = var1;
   }

   public boolean isNoDespawnRequired() {
      return this.persistenceRequired;
   }

   public final boolean interactFirst(EntityPlayer var1) {
      if (this.getLeashed() && this.getLeashedToEntity() == var1) {
         this.clearLeashed(true, !var1.capabilities.isCreativeMode);
         return true;
      } else {
         ItemStack var2 = var1.inventory.getCurrentItem();
         if (var2 != null && var2.getItem() == Items.lead && this.allowLeashing()) {
            if (!(this instanceof EntityTameable) || !((EntityTameable)this).WAlt()) {
               this.setLeashedToEntity(var1, true);
               --var2.stackSize;
               return true;
            }

            if (((EntityTameable)this).isOwner(var1)) {
               this.setLeashedToEntity(var1, true);
               --var2.stackSize;
               return true;
            }
         }

         if (this.interact(var1)) {
            return true;
         } else {
            return super.interactFirst(var1);
         }
      }
   }

   public boolean interact(EntityPlayer var1) {
      return false;
   }

   public void updateLeashedState() {
      if (this.leashNBTTag != null) {
         this.recreateLeash();
      }

      if (this.isLeashed) {
         if (!this.isEntityAlive()) {
            this.clearLeashed(true, true);
         }

         if (this.leashedToEntity == null || this.leashedToEntity.isDead) {
            this.clearLeashed(true, true);
         }
      }

   }

   public void clearLeashed(boolean var1, boolean var2) {
      if (this.isLeashed) {
         this.isLeashed = false;
         this.leashedToEntity = null;
         if (!this.worldObj.isRemote && var2) {
            this.dropItem(Items.lead, 1);
         }

         if (!this.worldObj.isRemote && var1 && this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S1BPacketEntityAttach(1, this, (Entity)null));
         }
      }

   }

   public boolean allowLeashing() {
      return !this.getLeashed() && !(this instanceof IMob);
   }

   public boolean getLeashed() {
      return this.isLeashed;
   }

   public Entity getLeashedToEntity() {
      return this.leashedToEntity;
   }

   public void setLeashedToEntity(Entity var1, boolean var2) {
      this.isLeashed = true;
      this.leashedToEntity = var1;
      if (!this.worldObj.isRemote && var2 && this.worldObj instanceof WorldServer) {
         ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S1BPacketEntityAttach(1, this, this.leashedToEntity));
      }

   }

   public void recreateLeash() {
      if (this.isLeashed && this.leashNBTTag != null) {
         if (this.leashNBTTag.hasKey("UUIDMost", 4) && this.leashNBTTag.hasKey("UUIDLeast", 4)) {
            UUID var5 = new UUID(this.leashNBTTag.getLong("UUIDMost"), this.leashNBTTag.getLong("UUIDLeast"));

            for(EntityLivingBase var4 : client.util.DecompilerRuntime.<EntityLivingBase>asIterable(this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().p((double)10.0F, (double)10.0F, (double)10.0F)))) {
               if (var4.getUniqueID().equals(var5)) {
                  this.leashedToEntity = var4;
                  break;
               }
            }
         } else if (this.leashNBTTag.hasKey("X", 99) && this.leashNBTTag.hasKey("Y", 99) && this.leashNBTTag.hasKey("Z", 99)) {
            BlockPos var2 = new BlockPos(this.leashNBTTag.getInteger("X"), this.leashNBTTag.getInteger("Y"), this.leashNBTTag.getInteger("Z"));
            EntityLeashKnot var3 = EntityLeashKnot.getKnotForPosition(this.worldObj, var2);
            if (var3 == null) {
               var3 = EntityLeashKnot.createKnot(this.worldObj, var2);
            }

            this.leashedToEntity = var3;
         } else {
            this.clearLeashed(false, true);
         }
      }

      this.leashNBTTag = null;
   }

   public boolean replaceItemInInventory(int var1, ItemStack var2) {
      int var4;
      if (var1 == 99) {
         var4 = 0;
      } else {
         var4 = var1 - 100 + 1;
         if (var4 < 0 || var4 >= this.equipment.length) {
            return false;
         }
      }

      if (var2 != null && getArmorPosition(var2) != var4 && (var4 != 4 || !(var2.getItem() instanceof ItemBlock))) {
         return false;
      } else {
         this.setCurrentItemOrArmor(var4, var2);
         return true;
      }
   }

   public boolean isServerWorld() {
      return super.isServerWorld() && !this.isAIDisabled();
   }

   public void setNoAI(boolean var1) {
      this.dataWatcher.updateObject(15, (byte)(var1 ? 1 : 0));
   }

   public boolean isAIDisabled() {
      return this.dataWatcher.getWatchableObjectByte(15) != 0;
   }

   public boolean U() {
      if (this.isChild()) {
         return false;
      } else if (this.hurtTime > 0) {
         return false;
      } else if (this.ticksExisted < 20) {
         return false;
      } else {
         World var1 = this.getEntityWorld();
         if (var1 == null) {
            return false;
         } else if (var1.playerEntities.size() != 1) {
            return false;
         } else {
            Entity var2 = (Entity)var1.playerEntities.get(0);
            double var3 = Math.max(Math.abs(this.posX - var2.posX) - (double)16.0F, (double)0.0F);
            double var5 = Math.max(Math.abs(this.posZ - var2.posZ) - (double)16.0F, (double)0.0F);
            double var7 = var3 * var3 + var5 * var5;
            return !this.isInRangeToRenderDist(var7);
         }
      }
   }

   public void L() {
      ++this.qX;
      if (this instanceof EntityMob) {
         float var1 = this.getBrightness(1.0F);
         if (var1 > 0.5F) {
            this.qX += 2;
         }
      }

      this.despawnEntity();
   }

   public Team getTeam() {
      UUID var1 = this.getUniqueID();
      if (this.Kn != var1) {
         this.Kn = var1;
         this.Ky = var1.toString();
      }

      return this.worldObj.getScoreboard().getPlayersTeam(this.Ky);
   }
}
