package net.minecraft.entity.passive;

import com.google.common.base.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.Block$SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAIRunAroundLikeCrazy;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.IInvBasic;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.Potion;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityHorse extends EntityAnimal implements IInvBasic {
   public static final Predicate horseBreedingSelector = new EntityHorse$1();
   public static final IAttribute horseJumpStrength = (new RangedAttribute((IAttribute)null, "horse.jumpStrength", 0.7, (double)0.0F, (double)2.0F)).setDescription("Jump Strength").setShouldWatch(true);
   public static final String[] O3 = new String[]{null, "textures/entity/horse/armor/horse_armor_iron.png", "textures/entity/horse/armor/horse_armor_gold.png", "textures/entity/horse/armor/horse_armor_diamond.png"};
   public static final String[] Oa = new String[]{"", "meo", "goo", "dio"};
   public static final int[] armorValues = new int[]{0, 5, 7, 11};
   public static final String[] OB = new String[]{"textures/entity/horse/horse_white.png", "textures/entity/horse/horse_creamy.png", "textures/entity/horse/horse_chestnut.png", "textures/entity/horse/horse_brown.png", "textures/entity/horse/horse_black.png", "textures/entity/horse/horse_gray.png", "textures/entity/horse/horse_darkbrown.png"};
   public static final String[] OW = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};
   public static final String[] OU = new String[]{null, "textures/entity/horse/horse_markings_white.png", "textures/entity/horse/horse_markings_whitefield.png", "textures/entity/horse/horse_markings_whitedots.png", "textures/entity/horse/horse_markings_blackdots.png"};
   public static final String[] OT = new String[]{"", "wo_", "wmo", "wdo", "bdo"};
   public int eatingHaystackCounter;
   public int openMouthCounter;
   public int jumpRearingCounter;
   public int OC;
   public int OE;
   public boolean Ot;
   public AnimalChest horseChest;
   public boolean OD;
   public int temper;
   public float jumpPower;
   public boolean OH;
   public float Od;
   public float O7;
   public float Of;
   public float prevRearingAmount;
   public float ON;
   public float Oi;
   public int gallopTime;
   public String texturePrefix;
   public String[] horseTexturesArray = new String[3];
   public boolean Os = false;

   public EntityHorse(World var1) {
      super(var1);
      this.setSize(1.4F, 1.6F);
      this.isImmuneToFire = false;
      this.setChested(false);
      ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIPanic(this, 1.2));
      this.tasks.addTask(1, new EntityAIRunAroundLikeCrazy(this, 1.2));
      this.tasks.addTask(2, new EntityAIMate(this, (double)1.0F));
      this.tasks.addTask(4, new EntityAIFollowParent(this, (double)1.0F));
      this.tasks.addTask(6, new EntityAIWander(this, 0.7));
      this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.initHorseChest();
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
      this.dataWatcher.addObject(19, (byte)0);
      this.dataWatcher.addObject(20, 0);
      this.dataWatcher.addObject(21, String.valueOf(""));
      this.dataWatcher.addObject(22, 0);
   }

   public void setHorseType(int var1) {
      this.dataWatcher.updateObject(19, (byte)var1);
      this.resetTexturePrefix();
   }

   public int getHorseType() {
      return this.dataWatcher.getWatchableObjectByte(19);
   }

   public void setHorseVariant(int var1) {
      this.dataWatcher.updateObject(20, var1);
      this.resetTexturePrefix();
   }

   public int getHorseVariant() {
      return this.dataWatcher.getWatchableObjectInt(20);
   }

   public String getName() {
      if (this.hasCustomName()) {
         return this.getCustomNameTag();
      } else {
         int var1 = this.getHorseType();
         switch (var1) {
            case 0:
            default:
               return StatCollector.translateToLocal("entity.horse.name");
            case 1:
               return StatCollector.translateToLocal("entity.donkey.name");
            case 2:
               return StatCollector.translateToLocal("entity.mule.name");
            case 3:
               return StatCollector.translateToLocal("entity.zombiehorse.name");
            case 4:
               return StatCollector.translateToLocal("entity.skeletonhorse.name");
         }
      }
   }

   public boolean getHorseWatchableBoolean(int var1) {
      return (this.dataWatcher.getWatchableObjectInt(16) & var1) != 0;
   }

   public void setHorseWatchableBoolean(int var1, boolean var2) {
      int var4 = this.dataWatcher.getWatchableObjectInt(16);
      if (var2) {
         this.dataWatcher.updateObject(16, var4 | var1);
      } else {
         this.dataWatcher.updateObject(16, var4 & ~var1);
      }

   }

   public boolean VD() {
      return !this.isChild();
   }

   public boolean isTame() {
      return this.getHorseWatchableBoolean(2);
   }

   public boolean WAlt() {
      return this.VD();
   }

   public String getOwnerId() {
      return this.dataWatcher.getWatchableObjectString(21);
   }

   public void setOwnerId(String var1) {
      this.dataWatcher.updateObject(21, var1);
   }

   public float getHorseSize() {
      return 0.5F;
   }

   public void setScaleForAge(boolean var1) {
      if (var1) {
         this.setScale(this.getHorseSize());
      } else {
         this.setScale(1.0F);
      }

   }

   public boolean VP() {
      return this.Ot;
   }

   public void K(boolean var1) {
      this.setHorseWatchableBoolean(2, var1);
   }

   public void c(boolean var1) {
      this.Ot = var1;
   }

   public boolean allowLeashing() {
      return !this.V1() && super.allowLeashing();
   }

   public void X(float var1) {
      if (var1 > 6.0F && this.isEatingHaystack()) {
         this.setEatingHaystack(false);
      }

   }

   public boolean isChested() {
      return this.getHorseWatchableBoolean(8);
   }

   public int getHorseArmorIndexSynced() {
      return this.dataWatcher.getWatchableObjectInt(22);
   }

   public int getHorseArmorIndex(ItemStack var1) {
      if (var1 == null) {
         return 0;
      } else {
         Item var2 = var1.getItem();
         return var2 == Items.iron_horse_armor ? 1 : (var2 == Items.golden_horse_armor ? 2 : (var2 == Items.diamond_horse_armor ? 3 : 0));
      }
   }

   public boolean isEatingHaystack() {
      return this.getHorseWatchableBoolean(32);
   }

   public boolean isRearing() {
      return this.getHorseWatchableBoolean(64);
   }

   public boolean isBreeding() {
      return this.getHorseWatchableBoolean(16);
   }

   public boolean Vv() {
      return this.OD;
   }

   public void setHorseArmorStack(ItemStack var1) {
      this.dataWatcher.updateObject(22, this.getHorseArmorIndex(var1));
      this.resetTexturePrefix();
   }

   public void setBreeding(boolean var1) {
      this.setHorseWatchableBoolean(16, var1);
   }

   public void setChested(boolean var1) {
      this.setHorseWatchableBoolean(8, var1);
   }

   public void A(boolean var1) {
      this.OD = var1;
   }

   public void O(boolean var1) {
      this.setHorseWatchableBoolean(4, var1);
   }

   public int getTemper() {
      return this.temper;
   }

   public void setTemper(int var1) {
      this.temper = var1;
   }

   public int increaseTemper(int var1) {
      int var2 = MathHelper.clamp_int(this.getTemper() + var1, 0, this.getMaxTemper());
      this.setTemper(var2);
      return var2;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      Entity var3 = var1.getEntity();
      return this.riddenByEntity != null && this.riddenByEntity.equals(var3) ? false : super.attackEntityFrom(var1, var2);
   }

   public int getTotalArmorValue() {
      return armorValues[this.getHorseArmorIndexSynced()];
   }

   public boolean canBePushed() {
      return this.riddenByEntity == null;
   }

   public boolean prepareChunkForSpawn() {
      int var1 = MathHelper.floorDouble(this.posX);
      int var2 = MathHelper.floorDouble(this.posZ);
      this.worldObj.getBiomeGenForCoords(new BlockPos(var1, 0, var2));
      return true;
   }

   public void dropChests() {
      if (!this.worldObj.isRemote && this.isChested()) {
         this.dropItem(Item.getItemFromBlock(Blocks.chest), 1);
         this.setChested(false);
      }

   }

   public void _Y() {
      this.openHorseMouth();
      if (!this.isSilent()) {
         this.worldObj.playSoundAtEntity(this, "eating", 1.0F, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F);
      }

   }

   public void fall(float var1, float var2) {
      if (var1 > 1.0F) {
         this.playSound("mob.horse.land", 0.4F, 1.0F);
      }

      int var3 = MathHelper.ceilFloat((var1 * 0.5F - 3.0F) * var2);
      if (var3 > 0) {
         this.attackEntityFrom(DamageSource.fall, (float)var3);
         if (this.riddenByEntity != null) {
            this.riddenByEntity.attackEntityFrom(DamageSource.fall, (float)var3);
         }

         Block var4 = this.worldObj.getBlockState(new BlockPos(this.posX, this.posY - 0.2 - (double)this.prevRotationYaw, this.posZ)).getBlock();
         if (var4.getMaterial() != Material.air && !this.isSilent()) {
            Block$SoundType var5 = var4.stepSound;
            this.worldObj.playSoundAtEntity(this, var5.getStepSound(), var5.v() * 0.5F, var5.M() * 0.75F);
         }
      }

   }

   public int getChestSize() {
      int var1 = this.getHorseType();
      return this.isChested() && (var1 == 1 || var1 == 2) ? 17 : 2;
   }

   public void initHorseChest() {
      AnimalChest var2 = this.horseChest;
      this.horseChest = new AnimalChest("HorseChest", this.getChestSize());
      this.horseChest.setCustomName(this.getName());
      if (var2 != null) {
         var2.removeInventoryChangeListener(this);
         int var3 = Math.min(var2.getSizeInventory(), this.horseChest.getSizeInventory());

         for(int var4 = 0; var4 < var3; ++var4) {
            ItemStack var5 = var2.getStackInSlot(var4);
            if (var5 != null) {
               this.horseChest.setInventorySlotContents(var4, var5.copy());
            }
         }
      }

      this.horseChest.addInventoryChangeListener(this);
      this.updateHorseSlots();
   }

   public void updateHorseSlots() {
      if (!this.worldObj.isRemote) {
         this.O(this.horseChest.getStackInSlot(0) != null);
         if (this.canWearArmor()) {
            this.setHorseArmorStack(this.horseChest.getStackInSlot(1));
         }
      }

   }

   public void onInventoryChanged(InventoryBasic var1) {
      int var3 = this.getHorseArmorIndexSynced();
      boolean var4 = this.isHorseSaddled();
      this.updateHorseSlots();
      if (this.ticksExisted > 20) {
         if (var3 == 0 && var3 != this.getHorseArmorIndexSynced()) {
            this.playSound("mob.horse.armor", 0.5F, 1.0F);
         } else if (var3 != this.getHorseArmorIndexSynced()) {
            this.playSound("mob.horse.armor", 0.5F, 1.0F);
         }

         if (!var4 && this.isHorseSaddled()) {
            this.playSound("mob.horse.leather", 0.5F, 1.0F);
         }
      }

   }

   public boolean getCanSpawnHere() {
      this.prepareChunkForSpawn();
      return super.getCanSpawnHere();
   }

   public EntityHorse getClosestHorse(Entity var1, double var2) {
      double var5 = Double.MAX_VALUE;
      Entity var7 = null;

      for(Entity var9 : client.util.DecompilerRuntime.<Entity>asIterable(this.worldObj.getEntitiesInAABBexcluding(var1, var1.getEntityBoundingBox().addCoord(var2, var2, var2), horseBreedingSelector))) {
         double var10 = var9.getDistanceSq(var1.posX, var1.posY, var1.posZ);
         if (var10 < var5) {
            var7 = var9;
            var5 = var10;
         }
      }

      return (EntityHorse)var7;
   }

   public double getHorseJumpStrength() {
      return this.getEntityAttribute(horseJumpStrength).getAttributeValue();
   }

   public String getDeathSound() {
      this.openHorseMouth();
      int var1 = this.getHorseType();
      return var1 == 3 ? "mob.horse.zombie.death" : (var1 == 4 ? "mob.horse.skeleton.death" : (var1 != 1 && var1 != 2 ? "mob.horse.death" : "mob.horse.donkey.death"));
   }

   public Item getDropItem() {
      boolean var1 = this.rand.nextInt(4) == 0;
      int var2 = this.getHorseType();
      return var2 == 4 ? Items.bone : (var2 == 3 ? (var1 ? null : Items.rotten_flesh) : Items.leather);
   }

   public String getHurtSound() {
      this.openHorseMouth();
      if (this.rand.nextInt(3) == 0) {
         this.makeHorseRear();
      }

      int var1 = this.getHorseType();
      return var1 == 3 ? "mob.horse.zombie.hit" : (var1 == 4 ? "mob.horse.skeleton.hit" : (var1 != 1 && var1 != 2 ? "mob.horse.hit" : "mob.horse.donkey.hit"));
   }

   public boolean isHorseSaddled() {
      return this.getHorseWatchableBoolean(4);
   }

   public String getLivingSound() {
      this.openHorseMouth();
      if (this.rand.nextInt(10) == 0 && !this.isMovementBlocked()) {
         this.makeHorseRear();
      }

      int var1 = this.getHorseType();
      return var1 == 3 ? "mob.horse.zombie.idle" : (var1 == 4 ? "mob.horse.skeleton.idle" : (var1 != 1 && var1 != 2 ? "mob.horse.idle" : "mob.horse.donkey.idle"));
   }

   public String getAngrySoundName() {
      this.openHorseMouth();
      this.makeHorseRear();
      int var1 = this.getHorseType();
      return var1 != 3 && var1 != 4 ? (var1 != 1 && var1 != 2 ? "mob.horse.angry" : "mob.horse.donkey.angry") : null;
   }

   public void playStepSound(BlockPos var1, Block var2) {
      Block$SoundType var4 = var2.stepSound;
      if (this.worldObj.getBlockState(var1.up()).getBlock() == Blocks.snow_layer) {
         var4 = Blocks.snow_layer.stepSound;
      }

      if (!var2.getMaterial().isLiquid()) {
         int var5 = this.getHorseType();
         if (this.riddenByEntity != null && var5 != 1 && var5 != 2) {
            ++this.gallopTime;
            if (this.gallopTime > 5 && this.gallopTime % 3 == 0) {
               this.playSound("mob.horse.gallop", var4.v() * 0.15F, var4.M());
               if (var5 == 0 && this.rand.nextInt(10) == 0) {
                  this.playSound("mob.horse.breathe", var4.v() * 0.6F, var4.M());
               }
            } else if (this.gallopTime <= 5) {
               this.playSound("mob.horse.wood", var4.v() * 0.15F, var4.M());
            }
         } else if (var4 == Block.soundTypeWood) {
            this.playSound("mob.horse.wood", var4.v() * 0.15F, var4.M());
         } else {
            this.playSound("mob.horse.soft", var4.v() * 0.15F, var4.M());
         }
      }

   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(horseJumpStrength);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)53.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.225F);
   }

   public int getMaxSpawnedInChunk() {
      return 6;
   }

   public int getMaxTemper() {
      return 100;
   }

   public float getSoundVolume() {
      return 0.8F;
   }

   public int getTalkInterval() {
      return 400;
   }

   public boolean Vd() {
      return this.getHorseType() == 0 || this.getHorseArmorIndexSynced() > 0;
   }

   public void resetTexturePrefix() {
      this.texturePrefix = null;
   }

   public boolean V0() {
      return this.Os;
   }

   public void setHorseTexturePaths() {
      this.texturePrefix = "horse/";
      this.horseTexturesArray[0] = null;
      this.horseTexturesArray[1] = null;
      this.horseTexturesArray[2] = null;
      int var2 = this.getHorseType();
      int var3 = this.getHorseVariant();
      if (var2 == 0) {
         int var4 = var3 & 255;
         int var5 = (var3 & '\uff00') >> 8;
         if (var4 >= OB.length) {
            this.Os = false;
            return;
         }

         this.horseTexturesArray[0] = OB[var4];
         this.texturePrefix = this.texturePrefix + OW[var4];
         if (var5 >= OU.length) {
            this.Os = false;
            return;
         }

         this.horseTexturesArray[1] = OU[var5];
         this.texturePrefix = this.texturePrefix + OT[var5];
      } else {
         this.horseTexturesArray[0] = "";
         this.texturePrefix = this.texturePrefix + "_" + var2 + "_";
      }

      int var6 = this.getHorseArmorIndexSynced();
      if (var6 >= O3.length) {
         this.Os = false;
      } else {
         this.horseTexturesArray[2] = O3[var6];
         this.texturePrefix = this.texturePrefix + Oa[var6];
         this.Os = true;
      }

   }

   public String getHorseTexture() {
      if (this.texturePrefix == null) {
         this.setHorseTexturePaths();
      }

      return this.texturePrefix;
   }

   public String[] getVariantTexturePaths() {
      if (this.texturePrefix == null) {
         this.setHorseTexturePaths();
      }

      return this.horseTexturesArray;
   }

   public void openGUI(EntityPlayer var1) {
      if (!this.worldObj.isRemote && (this.riddenByEntity == null || this.riddenByEntity == var1) && this.isTame()) {
         this.horseChest.setCustomName(this.getName());
         var1.displayGUIHorse(this, this.horseChest);
      }

   }

   public boolean interact(EntityPlayer var1) {
      ItemStack var3 = var1.inventory.getCurrentItem();
      if (var3 != null && var3.getItem() == Items.spawn_egg) {
         return super.interact(var1);
      } else if (!this.isTame() && this.V1()) {
         return false;
      } else if (this.isTame() && this.VD() && var1.isSneaking()) {
         this.openGUI(var1);
         return true;
      } else if (this.WAlt() && this.riddenByEntity != null) {
         return super.interact(var1);
      } else {
         if (var3 != null) {
            boolean var4 = false;
            if (this.canWearArmor()) {
               byte var5 = -1;
               if (var3.getItem() == Items.iron_horse_armor) {
                  var5 = 1;
               } else if (var3.getItem() == Items.golden_horse_armor) {
                  var5 = 2;
               } else if (var3.getItem() == Items.diamond_horse_armor) {
                  var5 = 3;
               }

               if (var5 >= 0) {
                  if (!this.isTame()) {
                     this.makeHorseRearWithSound();
                     return true;
                  }

                  this.openGUI(var1);
                  return true;
               }
            }

            if (!var4 && !this.V1()) {
               float var8 = 0.0F;
               short var6 = 0;
               byte var7 = 0;
               if (var3.getItem() == Items.wheat) {
                  var8 = 2.0F;
                  var6 = 20;
                  var7 = 3;
               } else if (var3.getItem() == Items.sugar) {
                  var8 = 1.0F;
                  var6 = 30;
                  var7 = 3;
               } else if (Block.getBlockFromItem(var3.getItem()) == Blocks.hay_block) {
                  var8 = 20.0F;
                  var6 = 180;
               } else if (var3.getItem() == Items.apple) {
                  var8 = 3.0F;
                  var6 = 60;
                  var7 = 3;
               } else if (var3.getItem() == Items.golden_carrot) {
                  var8 = 4.0F;
                  var6 = 60;
                  var7 = 5;
                  if (this.isTame() && this.getGrowingAge() == 0) {
                     var4 = true;
                     this.setInLove(var1);
                  }
               } else if (var3.getItem() == Items.golden_apple) {
                  var8 = 10.0F;
                  var6 = 240;
                  var7 = 10;
                  if (this.isTame() && this.getGrowingAge() == 0) {
                     var4 = true;
                     this.setInLove(var1);
                  }
               }

               if (this.getHealth() < this.getMaxHealth() && var8 > 0.0F) {
                  this.heal(var8);
                  var4 = true;
               }

               if (!this.VD() && var6 > 0) {
                  this.addGrowth(var6);
                  var4 = true;
               }

               if (var7 > 0 && (var4 || !this.isTame()) && var7 < this.getMaxTemper()) {
                  var4 = true;
                  this.increaseTemper(var7);
               }

               if (var4) {
                  this._Y();
               }
            }

            if (!this.isTame() && !var4) {
               if (var3 != null && var3.interactWithEntity(var1, this)) {
                  return true;
               }

               this.makeHorseRearWithSound();
               return true;
            }

            if (!var4 && this.V6() && !this.isChested() && var3.getItem() == Item.getItemFromBlock(Blocks.chest)) {
               this.setChested(true);
               this.playSound("mob.chickenplop", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
               var4 = true;
               this.initHorseChest();
            }

            if (!var4 && this.WAlt() && !this.isHorseSaddled() && var3.getItem() == Items.saddle) {
               this.openGUI(var1);
               return true;
            }

            if (var4) {
               if (!var1.capabilities.isCreativeMode && --var3.stackSize == 0) {
                  var1.inventory.setInventorySlotContents(var1.inventory.currentItem, (ItemStack)null);
               }

               return true;
            }
         }

         if (this.WAlt() && this.riddenByEntity == null) {
            if (var3 != null && var3.interactWithEntity(var1, this)) {
               return true;
            } else {
               this.mountTo(var1);
               return true;
            }
         } else {
            return super.interact(var1);
         }
      }
   }

   public void mountTo(EntityPlayer var1) {
      var1.rotationYaw = this.rotationYaw;
      var1.rotationPitch = this.rotationPitch;
      this.setEatingHaystack(false);
      this.setRearing(false);
      if (!this.worldObj.isRemote) {
         var1.mountEntity(this);
      }

   }

   public boolean canWearArmor() {
      return this.getHorseType() == 0;
   }

   public boolean V6() {
      int var1 = this.getHorseType();
      return var1 == 2 || var1 == 1;
   }

   public boolean isMovementBlocked() {
      return this.riddenByEntity != null && this.isHorseSaddled() ? true : this.isEatingHaystack() || this.isRearing();
   }

   public boolean V1() {
      int var1 = this.getHorseType();
      return var1 == 3 || var1 == 4;
   }

   public boolean isSterile() {
      return this.V1() || this.getHorseType() == 2;
   }

   public boolean isBreedingItem(ItemStack var1) {
      return false;
   }

   public void _l() {
      this.OC = 1;
   }

   public void onDeath(DamageSource var1) {
      super.onDeath(var1);
      if (!this.worldObj.isRemote) {
         this.dropChestItems();
      }

   }

   public void onLivingUpdate() {
      if (this.rand.nextInt(200) == 0) {
         this._l();
      }

      super.onLivingUpdate();
      if (!this.worldObj.isRemote) {
         if (this.rand.nextInt(900) == 0 && this.deathTime == 0) {
            this.heal(1.0F);
         }

         if (!this.isEatingHaystack() && this.riddenByEntity == null && this.rand.nextInt(300) == 0 && this.worldObj.getBlockState(new BlockPos(MathHelper.floorDouble(this.posX), MathHelper.floorDouble(this.posY) - 1, MathHelper.floorDouble(this.posZ))).getBlock() == Blocks.grass) {
            this.setEatingHaystack(true);
         }

         if (this.isEatingHaystack() && ++this.eatingHaystackCounter > 50) {
            this.eatingHaystackCounter = 0;
            this.setEatingHaystack(false);
         }

         if (this.isBreeding() && !this.VD() && !this.isEatingHaystack()) {
            EntityHorse var1 = this.getClosestHorse(this, (double)16.0F);
            if (var1 != null && this.getDistanceSqToEntity(var1) > (double)4.0F) {
               this.navigator.getPathToEntityLiving(var1);
            }
         }
      }

   }

   public void onUpdate() {
      super.onUpdate();
      if (this.worldObj.isRemote && this.dataWatcher.hasObjectChanged()) {
         this.dataWatcher.N();
         this.resetTexturePrefix();
      }

      if (this.openMouthCounter > 0 && ++this.openMouthCounter > 30) {
         this.openMouthCounter = 0;
         this.setHorseWatchableBoolean(128, false);
      }

      if (!this.worldObj.isRemote && this.jumpRearingCounter > 0 && ++this.jumpRearingCounter > 20) {
         this.jumpRearingCounter = 0;
         this.setRearing(false);
      }

      if (this.OC > 0 && ++this.OC > 8) {
         this.OC = 0;
      }

      if (this.OE > 0) {
         ++this.OE;
         if (this.OE > 300) {
            this.OE = 0;
         }
      }

      this.O7 = this.Od;
      if (this.isEatingHaystack()) {
         this.Od += (1.0F - this.Od) * 0.4F + 0.05F;
         if (this.Od > 1.0F) {
            this.Od = 1.0F;
         }
      } else {
         this.Od += (0.0F - this.Od) * 0.4F - 0.05F;
         if (this.Od < 0.0F) {
            this.Od = 0.0F;
         }
      }

      this.prevRearingAmount = this.Of;
      if (this.isRearing()) {
         this.O7 = this.Od = 0.0F;
         this.Of += (1.0F - this.Of) * 0.4F + 0.05F;
         if (this.Of > 1.0F) {
            this.Of = 1.0F;
         }
      } else {
         this.OH = false;
         this.Of += (0.8F * this.Of * this.Of * this.Of - this.Of) * 0.6F - 0.05F;
         if (this.Of < 0.0F) {
            this.Of = 0.0F;
         }
      }

      this.Oi = this.ON;
      if (this.getHorseWatchableBoolean(128)) {
         this.ON += (1.0F - this.ON) * 0.7F + 0.05F;
         if (this.ON > 1.0F) {
            this.ON = 1.0F;
         }
      } else {
         this.ON += (0.0F - this.ON) * 0.7F - 0.05F;
         if (this.ON < 0.0F) {
            this.ON = 0.0F;
         }
      }

   }

   public void openHorseMouth() {
      if (!this.worldObj.isRemote) {
         this.openMouthCounter = 1;
         this.setHorseWatchableBoolean(128, true);
      }

   }

   public boolean canMate() {
      return this.riddenByEntity == null && this.ridingEntity == null && this.isTame() && this.VD() && !this.isSterile() && this.getHealth() >= this.getMaxHealth() && this.isInLove();
   }

   public void setEating(boolean var1) {
      this.setHorseWatchableBoolean(32, var1);
   }

   public void setEatingHaystack(boolean var1) {
      this.setEating(var1);
   }

   public void setRearing(boolean var1) {
      if (var1) {
         this.setEatingHaystack(false);
      }

      this.setHorseWatchableBoolean(64, var1);
   }

   public void makeHorseRear() {
      if (!this.worldObj.isRemote) {
         this.jumpRearingCounter = 1;
         this.setRearing(true);
      }

   }

   public void makeHorseRearWithSound() {
      this.makeHorseRear();
      String var1 = this.getAngrySoundName();
      if (var1 != null) {
         this.playSound(var1, this.getSoundVolume(), this.getSoundPitch());
      }

   }

   public void dropChestItems() {
      this.dropItemsInChest(this, this.horseChest);
      this.dropChests();
   }

   public void dropItemsInChest(Entity var1, AnimalChest var2) {
      if (var2 != null && !this.worldObj.isRemote) {
         for(int var4 = 0; var4 < var2.getSizeInventory(); ++var4) {
            ItemStack var5 = var2.getStackInSlot(var4);
            if (var5 != null) {
               this.entityDropItem(var5, 0.0F);
            }
         }
      }

   }

   public boolean setTamedBy(EntityPlayer var1) {
      this.setOwnerId(var1.getUniqueID().toString());
      this.K(true);
      return true;
   }

   public void moveEntityWithHeading(float var1, float var2) {
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase && this.isHorseSaddled()) {
         this.prevRotationYaw = this.rotationYaw = this.riddenByEntity.rotationYaw;
         this.rotationPitch = this.riddenByEntity.rotationPitch * 0.5F;
         this.setRotation(this.rotationYaw, this.rotationPitch);
         this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
         var1 = ((EntityLivingBase)this.riddenByEntity).moveStrafing * 0.5F;
         var2 = ((EntityLivingBase)this.riddenByEntity).moveForward;
         if (var2 <= 0.0F) {
            var2 *= 0.25F;
            this.gallopTime = 0;
         }

         if (this.onGround && this.jumpPower == 0.0F && this.isRearing() && !this.OH) {
            var1 = 0.0F;
            var2 = 0.0F;
         }

         if (this.jumpPower > 0.0F && !this.VP() && this.onGround) {
            this.motionY = this.getHorseJumpStrength() * (double)this.jumpPower;
            if (this.isPotionActive(Potion.jump)) {
               this.motionY += (double)((float)(this.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
            }

            this.c(true);
            this.isAirBorne = true;
            if (var2 > 0.0F) {
               float var4 = MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0F);
               float var5 = MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0F);
               this.motionX += (double)(-0.4F * var4 * this.jumpPower);
               this.motionZ += (double)(0.4F * var5 * this.jumpPower);
               this.playSound("mob.horse.jump", 0.4F, 1.0F);
            }

            this.jumpPower = 0.0F;
         }

         this.stepHeight = 1.0F;
         this.jumpMovementFactor = this.getAIMoveSpeed() * 0.1F;
         if (!this.worldObj.isRemote) {
            this.setAIMoveSpeed((float)this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
            super.moveEntityWithHeading(var1, var2);
         }

         if (this.onGround) {
            this.jumpPower = 0.0F;
            this.c(false);
         }

         this.q9 = this.limbSwingAmount;
         double var11 = this.posX - this.prevPosX;
         double var6 = this.posZ - this.prevPosZ;
         float var8 = MathHelper.sqrt_double(var11 * var11 + var6 * var6) * 4.0F;
         if (var8 > 1.0F) {
            var8 = 1.0F;
         }

         this.limbSwingAmount += (var8 - this.limbSwingAmount) * 0.4F;
         this.limbSwing += this.limbSwingAmount;
      } else {
         this.stepHeight = 0.5F;
         this.jumpMovementFactor = 0.02F;
         super.moveEntityWithHeading(var1, var2);
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setBoolean("EatingHaystack", this.isEatingHaystack());
      var1.setBoolean("ChestedHorse", this.isChested());
      var1.setBoolean("HasReproduced", this.Vv());
      var1.setBoolean("Bred", this.isBreeding());
      var1.setInteger("Type", this.getHorseType());
      var1.setInteger("Variant", this.getHorseVariant());
      var1.setInteger("Temper", this.getTemper());
      var1.setBoolean("Tame", this.isTame());
      var1.setString("OwnerUUID", this.getOwnerId());
      if (this.isChested()) {
         NBTTagList var3 = new NBTTagList();

         for(int var4 = 2; var4 < this.horseChest.getSizeInventory(); ++var4) {
            ItemStack var5 = this.horseChest.getStackInSlot(var4);
            if (var5 != null) {
               NBTTagCompound var6 = new NBTTagCompound();
               var6.setByte("Slot", (byte)var4);
               var5.writeToNBT(var6);
               var3.appendTag(var6);
            }
         }

         var1.setTag("Items", var3);
      }

      if (this.horseChest.getStackInSlot(1) != null) {
         var1.setTag("ArmorItem", this.horseChest.getStackInSlot(1).writeToNBT(new NBTTagCompound()));
      }

      if (this.horseChest.getStackInSlot(0) != null) {
         var1.setTag("SaddleItem", this.horseChest.getStackInSlot(0).writeToNBT(new NBTTagCompound()));
      }

   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      this.setEatingHaystack(var1.getBoolean("EatingHaystack"));
      this.setBreeding(var1.getBoolean("Bred"));
      this.setChested(var1.getBoolean("ChestedHorse"));
      this.A(var1.getBoolean("HasReproduced"));
      this.setHorseType(var1.getInteger("Type"));
      this.setHorseVariant(var1.getInteger("Variant"));
      this.setTemper(var1.getInteger("Temper"));
      this.K(var1.getBoolean("Tame"));
      String var3 = "";
      if (var1.hasKey("OwnerUUID", 8)) {
         var3 = var1.getString("OwnerUUID");
      } else {
         String var4 = var1.getString("Owner");
         var3 = PreYggdrasilConverter.getStringUUIDFromName(var4);
      }

      if (var3.length() > 0) {
         this.setOwnerId(var3);
      }

      IAttributeInstance var10 = this.getAttributeMap().getAttributeInstanceByName("Speed");
      if (var10 != null) {
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(var10.getBaseValue() * (double)0.25F);
      }

      if (this.isChested()) {
         NBTTagList var5 = var1.getTagList("Items", 10);
         this.initHorseChest();

         for(int var6 = 0; var6 < var5.tagCount(); ++var6) {
            NBTTagCompound var7 = var5.getCompoundTagAt(var6);
            int var8 = var7.getByte("Slot") & 255;
            if (var8 >= 2 && var8 < this.horseChest.getSizeInventory()) {
               this.horseChest.setInventorySlotContents(var8, ItemStack.loadItemStackFromNBT(var7));
            }
         }
      }

      if (var1.hasKey("ArmorItem", 10)) {
         ItemStack var11 = ItemStack.loadItemStackFromNBT(var1.getCompoundTag("ArmorItem"));
         if (var11 != null && isArmorItem(var11.getItem())) {
            this.horseChest.setInventorySlotContents(1, var11);
         }
      }

      if (var1.hasKey("SaddleItem", 10)) {
         ItemStack var12 = ItemStack.loadItemStackFromNBT(var1.getCompoundTag("SaddleItem"));
         if (var12 != null && var12.getItem() == Items.saddle) {
            this.horseChest.setInventorySlotContents(0, var12);
         }
      } else if (var1.getBoolean("Saddle")) {
         this.horseChest.setInventorySlotContents(0, new ItemStack(Items.saddle));
      }

      this.updateHorseSlots();
   }

   public boolean canMateWith(EntityAnimal var1) {
      if (var1 == this) {
         return false;
      } else if (var1.getClass() != this.getClass()) {
         return false;
      } else {
         EntityHorse var2 = (EntityHorse)var1;
         if (this.canMate() && var2.canMate()) {
            int var3 = this.getHorseType();
            int var4 = var2.getHorseType();
            return var3 == var4 || var3 == 0 && var4 == 1 || var3 == 1 && var4 == 0;
         } else {
            return false;
         }
      }
   }

   public EntityAgeable createChild(EntityAgeable var1) {
      EntityHorse var3 = (EntityHorse)var1;
      EntityHorse var4 = new EntityHorse(this.worldObj);
      int var5 = this.getHorseType();
      int var6 = var3.getHorseType();
      int var7 = 0;
      if (var5 == var6) {
         var7 = var5;
      } else if (var5 == 0 && var6 == 1 || var5 == 1 && var6 == 0) {
         var7 = 2;
      }

      if (var7 == 0) {
         int var8 = this.rand.nextInt(9);
         int var9;
         if (var8 < 4) {
            var9 = this.getHorseVariant() & 255;
         } else if (var8 < 8) {
            var9 = var3.getHorseVariant() & 255;
         } else {
            var9 = this.rand.nextInt(7);
         }

         int var10 = this.rand.nextInt(5);
         if (var10 < 2) {
            var9 |= this.getHorseVariant() & '\uff00';
         } else if (var10 < 4) {
            var9 |= var3.getHorseVariant() & '\uff00';
         } else {
            var9 |= this.rand.nextInt(5) << 8 & '\uff00';
         }

         var4.setHorseVariant(var9);
      }

      var4.setHorseType(var7);
      double var14 = this.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue() + var1.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue() + (double)this.getModifiedMaxHealth();
      var4.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(var14 / (double)3.0F);
      double var16 = this.getEntityAttribute(horseJumpStrength).getBaseValue() + var1.getEntityAttribute(horseJumpStrength).getBaseValue() + this.getModifiedJumpStrength();
      var4.getEntityAttribute(horseJumpStrength).setBaseValue(var16 / (double)3.0F);
      double var12 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue() + var1.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue() + this.getModifiedMovementSpeed();
      var4.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(var12 / (double)3.0F);
      return var4;
   }

   public IEntityLivingData onInitialSpawn(DifficultyInstance var1, IEntityLivingData var2) {
      var2 = super.onInitialSpawn(var1, var2);
      int var4 = 0;
      int var5 = 0;
      if (var2 instanceof EntityHorse$GroupData) {
         var4 = ((EntityHorse$GroupData)var2).horseType;
         var5 = ((EntityHorse$GroupData)var2).horseVariant & 255 | this.rand.nextInt(5) << 8;
      } else {
         if (this.rand.nextInt(10) == 0) {
            var4 = 1;
         } else {
            int var6 = this.rand.nextInt(7);
            int var7 = this.rand.nextInt(5);
            var4 = 0;
            var5 = var6 | var7 << 8;
         }

         var2 = new EntityHorse$GroupData(var4, var5);
      }

      this.setHorseType(var4);
      this.setHorseVariant(var5);
      if (this.rand.nextInt(5) == 0) {
         this.setGrowingAge(-24000);
      }

      if (var4 != 4 && var4 != 3) {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)this.getModifiedMaxHealth());
         if (var4 == 0) {
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(this.getModifiedMovementSpeed());
         } else {
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.175F);
         }
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)15.0F);
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.2F);
      }

      if (var4 != 2 && var4 != 1) {
         this.getEntityAttribute(horseJumpStrength).setBaseValue(this.getModifiedJumpStrength());
      } else {
         this.getEntityAttribute(horseJumpStrength).setBaseValue((double)0.5F);
      }

      this.setHealth(this.getMaxHealth());
      return var2;
   }

   public float P(float var1) {
      return this.O7 + (this.Od - this.O7) * var1;
   }

   public float getRearingAmount(float var1) {
      return this.prevRearingAmount + (this.Of - this.prevRearingAmount) * var1;
   }

   public float Z(float var1) {
      return this.Oi + (this.ON - this.Oi) * var1;
   }

   public void setJumpPower(int var1) {
      if (this.isHorseSaddled()) {
         if (var1 < 0) {
            var1 = 0;
         } else {
            this.OH = true;
            this.makeHorseRear();
         }

         if (var1 >= 90) {
            this.jumpPower = 1.0F;
         } else {
            this.jumpPower = 0.4F + 0.4F * (float)var1 / 90.0F;
         }
      }

   }

   public void spawnHorseParticles(boolean var1) {
      EnumParticleTypes var3 = var1 ? EnumParticleTypes.HEART : EnumParticleTypes.SMOKE_NORMAL;

      for(int var4 = 0; var4 < 7; ++var4) {
         double var5 = this.rand.nextGaussian() * 0.02;
         double var7 = this.rand.nextGaussian() * 0.02;
         double var9 = this.rand.nextGaussian() * 0.02;
         this.worldObj.spawnParticle(var3, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, this.posY + (double)0.5F + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, var5, var7, var9, new int[0]);
      }

   }

   public void handleStatusUpdate(byte var1) {
      if (var1 == 7) {
         this.spawnHorseParticles(true);
      } else if (var1 == 6) {
         this.spawnHorseParticles(false);
      } else {
         super.handleStatusUpdate(var1);
      }

   }

   public void updateRiderPosition() {
      super.updateRiderPosition();
      if (this.prevRearingAmount > 0.0F) {
         float var1 = MathHelper.sin(this.renderYawOffset * (float)Math.PI / 180.0F);
         float var2 = MathHelper.cos(this.renderYawOffset * (float)Math.PI / 180.0F);
         float var3 = 0.7F * this.prevRearingAmount;
         float var4 = 0.15F * this.prevRearingAmount;
         this.riddenByEntity.setPosition(this.posX + (double)(var3 * var1), this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset() + (double)var4, this.posZ - (double)(var3 * var2));
         if (this.riddenByEntity instanceof EntityLivingBase) {
            ((EntityLivingBase)this.riddenByEntity).renderYawOffset = this.renderYawOffset;
         }
      }

   }

   public float getModifiedMaxHealth() {
      return 15.0F + (float)this.rand.nextInt(8) + (float)this.rand.nextInt(9);
   }

   public double getModifiedJumpStrength() {
      return (double)0.4F + this.rand.nextDouble() * 0.2 + this.rand.nextDouble() * 0.2 + this.rand.nextDouble() * 0.2;
   }

   public double getModifiedMovementSpeed() {
      return ((double)0.45F + this.rand.nextDouble() * 0.3 + this.rand.nextDouble() * 0.3 + this.rand.nextDouble() * 0.3) * (double)0.25F;
   }

   public static boolean isArmorItem(Item var0) {
      return var0 == Items.iron_horse_armor || var0 == Items.golden_horse_armor || var0 == Items.diamond_horse_armor;
   }

   public boolean isOnLadder() {
      return false;
   }

   public float getEyeHeight() {
      return this.height;
   }

   public boolean replaceItemInInventory(int var1, ItemStack var2) {
      if (var1 == 499 && this.V6()) {
         if (var2 == null && this.isChested()) {
            this.setChested(false);
            this.initHorseChest();
            return true;
         }

         if (var2 != null && var2.getItem() == Item.getItemFromBlock(Blocks.chest) && !this.isChested()) {
            this.setChested(true);
            this.initHorseChest();
            return true;
         }
      }

      int var3 = var1 - 400;
      if (var3 >= 0 && var3 < 2 && var3 < this.horseChest.getSizeInventory()) {
         if (var3 == 0 && var2 != null && var2.getItem() != Items.saddle) {
            return false;
         } else if (var3 == 1 && (var2 != null && !isArmorItem(var2.getItem()) || !this.canWearArmor())) {
            return false;
         } else {
            this.horseChest.setInventorySlotContents(var3, var2);
            this.updateHorseSlots();
            return true;
         }
      } else {
         int var4 = var1 - 500 + 2;
         if (var4 >= 2 && var4 < this.horseChest.getSizeInventory()) {
            this.horseChest.setInventorySlotContents(var4, var2);
            return true;
         } else {
            return false;
         }
      }
   }
}
