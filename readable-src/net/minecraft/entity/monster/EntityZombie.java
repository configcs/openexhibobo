package net.minecraft.entity.monster;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveThroughVillage;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityZombie extends EntityMob {
   public static final IAttribute reinforcementChance = (new RangedAttribute((IAttribute)null, "zombie.spawnReinforcements", (double)0.0F, (double)0.0F, (double)1.0F)).setDescription("Spawn Reinforcements Chance");
   public static final UUID babySpeedBoostUUID = UUID.fromString("B9766B59-9566-4402-BC1F-2EE2A276D836");
   public static final AttributeModifier babySpeedBoostModifier;
   public final EntityAIBreakDoor breakDoor = new EntityAIBreakDoor(this);
   public int conversionTime;
   public boolean isBreakDoorsTaskSet = false;
   public float zombieWidth = -1.0F;
   public float zombieHeight;

   public EntityZombie(World var1) {
      super(var1);
      ((PathNavigateGround)this.getNavigator()).p(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, (double)1.0F, false));
      this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, (double)1.0F));
      this.tasks.addTask(7, new EntityAIWander(this, (double)1.0F));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.applyEntityAI();
      this.setSize(0.6F, 1.95F);
   }

   public void applyEntityAI() {
      this.tasks.addTask(4, new EntityAIAttackOnCollide(this, EntityVillager.class, (double)1.0F, true));
      this.tasks.addTask(4, new EntityAIAttackOnCollide(this, EntityIronGolem.class, (double)1.0F, true));
      this.tasks.addTask(6, new EntityAIMoveThroughVillage(this, (double)1.0F, false));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, new Class[]{EntityPigZombie.class}));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, false));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityIronGolem.class, true));
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)35.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.23F);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)3.0F);
      this.getAttributeMap().registerAttribute(reinforcementChance).setBaseValue(this.rand.nextDouble() * (double)0.1F);
   }

   public void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(12, (byte)0);
      this.getDataWatcher().addObject(13, (byte)0);
      this.getDataWatcher().addObject(14, (byte)0);
   }

   public int getTotalArmorValue() {
      int var1 = super.getTotalArmorValue() + 2;
      if (var1 > 20) {
         var1 = 20;
      }

      return var1;
   }

   public boolean isBreakDoorsTaskSet() {
      return this.isBreakDoorsTaskSet;
   }

   public void setBreakDoorsAItask(boolean var1) {
      if (this.isBreakDoorsTaskSet != var1) {
         this.isBreakDoorsTaskSet = var1;
         if (var1) {
            this.tasks.addTask(1, this.breakDoor);
         } else {
            this.tasks.removeTask(this.breakDoor);
         }
      }

   }

   public boolean isChild() {
      return this.getDataWatcher().getWatchableObjectByte(12) == 1;
   }

   public int getExperiencePoints(EntityPlayer var1) {
      if (this.isChild()) {
         this.experienceValue = (int)((float)this.experienceValue * 2.5F);
      }

      return super.getExperiencePoints(var1);
   }

   public void setChild(boolean var1) {
      this.getDataWatcher().updateObject(12, (byte)(var1 ? 1 : 0));
      if (this.worldObj != null && !this.worldObj.isRemote) {
         IAttributeInstance var2 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
         var2.removeModifier(babySpeedBoostModifier);
         if (var1) {
            var2.applyModifier(babySpeedBoostModifier);
         }
      }

      this.setChildSize(var1);
   }

   public boolean isVillager() {
      return this.getDataWatcher().getWatchableObjectByte(13) == 1;
   }

   public void setVillager(boolean var1) {
      this.getDataWatcher().updateObject(13, (byte)(var1 ? 1 : 0));
   }

   public void onLivingUpdate() {
      if (this.worldObj.b() && !this.worldObj.isRemote && !this.isChild()) {
         float var1 = this.getBrightness(1.0F);
         BlockPos var2 = new BlockPos(this.posX, (double)Math.round(this.posY), this.posZ);
         if (var1 > 0.5F && this.rand.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F && this.worldObj.canSeeSky(var2)) {
            boolean var3 = true;
            ItemStack var4 = this.getEquipmentInSlot(4);
            if (var4 != null) {
               if (var4.isItemStackDamageable()) {
                  var4.setItemDamage(var4.getItemDamage() + this.rand.nextInt(2));
                  if (var4.getItemDamage() >= var4.getMaxDamage()) {
                     this.renderBrokenItemStack(var4);
                     this.setCurrentItemOrArmor(4, (ItemStack)null);
                  }
               }

               var3 = false;
            }

            if (var3) {
               this.setFire(8);
            }
         }
      }

      if (this.isRiding() && this.getAttackTarget() != null && this.ridingEntity instanceof EntityChicken) {
         ((EntityLiving)this.ridingEntity).getNavigator().setPath(this.getNavigator().getPath(), (double)1.5F);
      }

      super.onLivingUpdate();
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (super.attackEntityFrom(var1, var2)) {
         EntityLivingBase var4 = this.getAttackTarget();
         if (var4 == null && var1.getEntity() instanceof EntityLivingBase) {
            var4 = (EntityLivingBase)var1.getEntity();
         }

         if (var4 != null && this.worldObj.getDifficulty() == EnumDifficulty.HARD && (double)this.rand.nextFloat() < this.getEntityAttribute(reinforcementChance).getAttributeValue()) {
            int var5 = MathHelper.floorDouble(this.posX);
            int var6 = MathHelper.floorDouble(this.posY);
            int var7 = MathHelper.floorDouble(this.posZ);
            EntityZombie var8 = new EntityZombie(this.worldObj);

            for(int var9 = 0; var9 < 50; ++var9) {
               int var10 = var5 + MathHelper.getRandomIntegerInRange(this.rand, 7, 40) * MathHelper.getRandomIntegerInRange(this.rand, -1, 1);
               int var11 = var6 + MathHelper.getRandomIntegerInRange(this.rand, 7, 40) * MathHelper.getRandomIntegerInRange(this.rand, -1, 1);
               int var12 = var7 + MathHelper.getRandomIntegerInRange(this.rand, 7, 40) * MathHelper.getRandomIntegerInRange(this.rand, -1, 1);
               if (World.P(this.worldObj, new BlockPos(var10, var11 - 1, var12)) && this.worldObj.getLightFromNeighbors(new BlockPos(var10, var11, var12)) < 10) {
                  var8.setPosition((double)var10, (double)var11, (double)var12);
                  if (!this.worldObj.isAnyPlayerWithinRangeAt((double)var10, (double)var11, (double)var12, (double)7.0F) && this.worldObj.checkNoEntityCollision(var8.getEntityBoundingBox(), var8) && this.worldObj.getCollidingBoundingBoxes(var8, var8.getEntityBoundingBox()).isEmpty() && !this.worldObj.isAnyLiquid(var8.getEntityBoundingBox())) {
                     this.worldObj.spawnEntityInWorld(var8);
                     var8.setAttackTarget(var4);
                     var8.onInitialSpawn(this.worldObj.getDifficultyForLocation(new BlockPos(var8)), (IEntityLivingData)null);
                     this.getEntityAttribute(reinforcementChance).applyModifier(new AttributeModifier("Zombie reinforcement caller charge", (double)-0.05F, 0));
                     var8.getEntityAttribute(reinforcementChance).applyModifier(new AttributeModifier("Zombie reinforcement callee charge", (double)-0.05F, 0));
                     break;
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void onUpdate() {
      if (!this.worldObj.isRemote && this.isConverting()) {
         int var1 = this.getConversionTimeBoost();
         this.conversionTime -= var1;
         if (this.conversionTime <= 0) {
            this.convertToVillager();
         }
      }

      super.onUpdate();
   }

   public boolean attackEntityAsMob(Entity var1) {
      boolean var2 = super.attackEntityAsMob(var1);
      if (var2) {
         int var3 = this.worldObj.getDifficulty().getDifficultyId();
         if (this.getHeldItem() == null && this.isBurning() && this.rand.nextFloat() < (float)var3 * 0.3F) {
            var1.setFire(2 * var3);
         }
      }

      return var2;
   }

   public String getLivingSound() {
      return "mob.zombie.say";
   }

   public String getHurtSound() {
      return "mob.zombie.hurt";
   }

   public String getDeathSound() {
      return "mob.zombie.death";
   }

   public void playStepSound(BlockPos var1, Block var2) {
      this.playSound("mob.zombie.step", 0.15F, 1.0F);
   }

   public Item getDropItem() {
      return Items.rotten_flesh;
   }

   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEAD;
   }

   public void addRandomDrop() {
      switch (this.rand.nextInt(3)) {
         case 0 -> this.dropItem(Items.iron_ingot, 1);
         case 1 -> this.dropItem(Items.carrot, 1);
         case 2 -> this.dropItem(Items.potato, 1);
      }

   }

   public void setEquipmentBasedOnDifficulty(DifficultyInstance var1) {
      super.setEquipmentBasedOnDifficulty(var1);
      if (this.rand.nextFloat() < (this.worldObj.getDifficulty() == EnumDifficulty.HARD ? 0.05F : 0.01F)) {
         int var3 = this.rand.nextInt(3);
         if (var3 == 0) {
            this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
         } else {
            this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_shovel));
         }
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      if (this.isChild()) {
         var1.setBoolean("IsBaby", true);
      }

      if (this.isVillager()) {
         var1.setBoolean("IsVillager", true);
      }

      var1.setInteger("ConversionTime", this.isConverting() ? this.conversionTime : -1);
      var1.setBoolean("CanBreakDoors", this.isBreakDoorsTaskSet());
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      if (var1.getBoolean("IsBaby")) {
         this.setChild(true);
      }

      if (var1.getBoolean("IsVillager")) {
         this.setVillager(true);
      }

      if (var1.hasKey("ConversionTime", 99) && var1.getInteger("ConversionTime") > -1) {
         this.startConversion(var1.getInteger("ConversionTime"));
      }

      this.setBreakDoorsAItask(var1.getBoolean("CanBreakDoors"));
   }

   public void onKillEntity(EntityLivingBase var1) {
      super.onKillEntity(var1);
      if ((this.worldObj.getDifficulty() == EnumDifficulty.NORMAL || this.worldObj.getDifficulty() == EnumDifficulty.HARD) && var1 instanceof EntityVillager) {
         if (this.worldObj.getDifficulty() != EnumDifficulty.HARD && this.rand.nextBoolean()) {
            return;
         }

         EntityLiving var2 = (EntityLiving)var1;
         EntityZombie var3 = new EntityZombie(this.worldObj);
         var3.copyLocationAndAnglesFrom(var1);
         this.worldObj.removeEntity(var1);
         var3.onInitialSpawn(this.worldObj.getDifficultyForLocation(new BlockPos(var3)), (IEntityLivingData)null);
         var3.setVillager(true);
         if (var1.isChild()) {
            var3.setChild(true);
         }

         var3.setNoAI(var2.isAIDisabled());
         if (var2.hasCustomName()) {
            var3.setCustomNameTag(var2.getCustomNameTag());
            var3.setCustomNameVisible(var2.getAlwaysRenderNameTag());
         }

         this.worldObj.spawnEntityInWorld(var3);
         this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1016, new BlockPos((int)this.posX, (int)this.posY, (int)this.posZ), 0);
      }

   }

   public float getEyeHeight() {
      float var1 = 1.74F;
      if (this.isChild()) {
         var1 = (float)((double)var1 - 0.81);
      }

      return var1;
   }

   public boolean b(ItemStack var1) {
      return var1.getItem() == Items.egg && this.isChild() && this.isRiding() ? false : super.b(var1);
   }

   public IEntityLivingData onInitialSpawn(DifficultyInstance var1, IEntityLivingData var2) {
      var2 = super.onInitialSpawn(var1, var2);
      float var4 = var1.getClampedAdditionalDifficulty();
      this.setCanPickUpLoot(this.rand.nextFloat() < 0.55F * var4);
      if (var2 == null) {
         var2 = new EntityZombie$GroupData(this, this.worldObj.rand.nextFloat() < 0.05F, this.worldObj.rand.nextFloat() < 0.05F);
      }

      if (var2 instanceof EntityZombie$GroupData var5) {
         if (var5.isVillager) {
            this.setVillager(true);
         }

         if (var5.isChild) {
            this.setChild(true);
            if ((double)this.worldObj.rand.nextFloat() < 0.05) {
               List var6 = this.worldObj.getEntitiesWithinAABB(EntityChicken.class, this.getEntityBoundingBox().p((double)5.0F, (double)3.0F, (double)5.0F), EntitySelectors.IS_STANDALONE);
               if (!var6.isEmpty()) {
                  EntityChicken var7 = (EntityChicken)var6.get(0);
                  var7.setChickenJockey(true);
                  this.mountEntity(var7);
               }
            } else if ((double)this.worldObj.rand.nextFloat() < 0.05) {
               EntityChicken var11 = new EntityChicken(this.worldObj);
               var11.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
               var11.onInitialSpawn(var1, (IEntityLivingData)null);
               var11.setChickenJockey(true);
               this.worldObj.spawnEntityInWorld(var11);
               this.mountEntity(var11);
            }
         }
      }

      this.setBreakDoorsAItask(this.rand.nextFloat() < var4 * 0.1F);
      this.setEquipmentBasedOnDifficulty(var1);
      this.setEnchantmentBasedOnDifficulty(var1);
      if (this.getEquipmentInSlot(4) == null) {
         Calendar var9 = this.worldObj.getCurrentDate();
         if (var9.get(2) + 1 == 10 && var9.get(5) == 31 && this.rand.nextFloat() < 0.25F) {
            this.setCurrentItemOrArmor(4, new ItemStack(this.rand.nextFloat() < 0.1F ? Blocks.lit_pumpkin : Blocks.pumpkin));
            this.equipmentDropChances[4] = 0.0F;
         }
      }

      this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).applyModifier(new AttributeModifier("Random spawn bonus", this.rand.nextDouble() * (double)0.05F, 0));
      double var10 = this.rand.nextDouble() * (double)1.5F * (double)var4;
      if (var10 > (double)1.0F) {
         this.getEntityAttribute(SharedMonsterAttributes.followRange).applyModifier(new AttributeModifier("Random zombie-spawn bonus", var10, 2));
      }

      if (this.rand.nextFloat() < var4 * 0.05F) {
         this.getEntityAttribute(reinforcementChance).applyModifier(new AttributeModifier("Leader zombie bonus", this.rand.nextDouble() * (double)0.25F + (double)0.5F, 0));
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).applyModifier(new AttributeModifier("Leader zombie bonus", this.rand.nextDouble() * (double)3.0F + (double)1.0F, 2));
         this.setBreakDoorsAItask(true);
      }

      return var2;
   }

   public boolean interact(EntityPlayer var1) {
      ItemStack var2 = var1.getCurrentEquippedItem();
      if (var2 != null && var2.getItem() == Items.golden_apple && var2.getMetadata() == 0 && this.isVillager() && this.isPotionActive(Potion.weakness)) {
         if (!var1.capabilities.isCreativeMode) {
            --var2.stackSize;
         }

         if (var2.stackSize <= 0) {
            var1.inventory.setInventorySlotContents(var1.inventory.currentItem, (ItemStack)null);
         }

         if (!this.worldObj.isRemote) {
            this.startConversion(this.rand.nextInt(2401) + 3600);
         }

         return true;
      } else {
         return false;
      }
   }

   public void startConversion(int var1) {
      this.conversionTime = var1;
      this.getDataWatcher().updateObject(14, (byte)1);
      this.removePotionEffect(Potion.weakness.id);
      this.addPotionEffect(new PotionEffect(Potion.damageBoost.id, var1, Math.min(this.worldObj.getDifficulty().getDifficultyId() - 1, 0)));
      this.worldObj.setEntityState(this, (byte)16);
   }

   public void handleStatusUpdate(byte var1) {
      if (var1 == 16) {
         if (!this.isSilent()) {
            this.worldObj.playSound(this.posX + (double)0.5F, this.posY + (double)0.5F, this.posZ + (double)0.5F, "mob.zombie.remedy", 1.0F + this.rand.nextFloat(), this.rand.nextFloat() * 0.7F + 0.3F, false);
         }
      } else {
         super.handleStatusUpdate(var1);
      }

   }

   public boolean canDespawn() {
      return !this.isConverting();
   }

   public boolean isConverting() {
      return this.getDataWatcher().getWatchableObjectByte(14) == 1;
   }

   public void convertToVillager() {
      EntityVillager var1 = new EntityVillager(this.worldObj);
      var1.copyLocationAndAnglesFrom(this);
      var1.onInitialSpawn(this.worldObj.getDifficultyForLocation(new BlockPos(var1)), (IEntityLivingData)null);
      var1.setLookingForHome();
      if (this.isChild()) {
         var1.setGrowingAge(-24000);
      }

      this.worldObj.removeEntity(this);
      var1.setNoAI(this.isAIDisabled());
      if (this.hasCustomName()) {
         var1.setCustomNameTag(this.getCustomNameTag());
         var1.setCustomNameVisible(this.getAlwaysRenderNameTag());
      }

      this.worldObj.spawnEntityInWorld(var1);
      var1.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
      this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1017, new BlockPos((int)this.posX, (int)this.posY, (int)this.posZ), 0);
   }

   public int getConversionTimeBoost() {
      int var2 = 1;
      if (this.rand.nextFloat() < 0.01F) {
         int var3 = 0;
         BlockPos$MutableBlockPos var4 = new BlockPos$MutableBlockPos();

         for(int var5 = (int)this.posX - 4; var5 < (int)this.posX + 4 && var3 < 14; ++var5) {
            for(int var6 = (int)this.posY - 4; var6 < (int)this.posY + 4 && var3 < 14; ++var6) {
               for(int var7 = (int)this.posZ - 4; var7 < (int)this.posZ + 4 && var3 < 14; ++var7) {
                  Block var8 = this.worldObj.getBlockState(var4.set(var5, var6, var7)).getBlock();
                  if (var8 == Blocks.iron_bars || var8 == Blocks.bed) {
                     if (this.rand.nextFloat() < 0.3F) {
                        ++var2;
                     }

                     ++var3;
                  }
               }
            }
         }
      }

      return var2;
   }

   public void setChildSize(boolean var1) {
      this.multiplySize(var1 ? 0.5F : 1.0F);
   }

   public final void setSize(float var1, float var2) {
      boolean var3 = this.zombieWidth > 0.0F && this.zombieHeight > 0.0F;
      this.zombieWidth = var1;
      this.zombieHeight = var2;
      if (!var3) {
         this.multiplySize(1.0F);
      }

   }

   public final void multiplySize(float var1) {
      super.setSize(this.zombieWidth * var1, this.zombieHeight * var1);
   }

   public double getYOffset() {
      return this.isChild() ? (double)0.0F : -0.35;
   }

   public void onDeath(DamageSource var1) {
      super.onDeath(var1);
      if (var1.getEntity() instanceof EntityCreeper && !(this instanceof EntityPigZombie) && ((EntityCreeper)var1.getEntity()).getPowered() && ((EntityCreeper)var1.getEntity()).isAIEnabled()) {
         ((EntityCreeper)var1.getEntity()).zAlt();
         this.entityDropItem(new ItemStack(Items.skull, 1, 2), 0.0F);
      }

   }

   static {
      babySpeedBoostModifier = new AttributeModifier(babySpeedBoostUUID, "Baby speed boost", (double)0.5F, 1);
   }
}
