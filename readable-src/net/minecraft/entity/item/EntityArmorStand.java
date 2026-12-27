package net.minecraft.entity.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Rotations;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityArmorStand extends EntityLivingBase {
   public static final Rotations DEFAULT_HEAD_ROTATION = new Rotations(0.0F, 0.0F, 0.0F);
   public static final Rotations DEFAULT_BODY_ROTATION = new Rotations(0.0F, 0.0F, 0.0F);
   public static final Rotations DEFAULT_LEFTARM_ROTATION = new Rotations(-10.0F, 0.0F, -10.0F);
   public static final Rotations DEFAULT_RIGHTARM_ROTATION = new Rotations(-15.0F, 0.0F, 10.0F);
   public static final Rotations DEFAULT_LEFTLEG_ROTATION = new Rotations(-1.0F, 0.0F, -1.0F);
   public static final Rotations DEFAULT_RIGHTLEG_ROTATION = new Rotations(1.0F, 0.0F, 1.0F);
   public final ItemStack[] contents;
   public boolean canInteract;
   public long punchCooldown;
   public int disabledSlots;
   public boolean tG;
   public Rotations headRotation;
   public Rotations bodyRotation;
   public Rotations leftArmRotation;
   public Rotations rightArmRotation;
   public Rotations leftLegRotation;
   public Rotations rightLegRotation;
   public static final long db = 5L;

   public EntityArmorStand(World var1) {
      super(var1);
      this.contents = new ItemStack[5];
      this.headRotation = DEFAULT_HEAD_ROTATION;
      this.bodyRotation = DEFAULT_BODY_ROTATION;
      this.leftArmRotation = DEFAULT_LEFTARM_ROTATION;
      this.rightArmRotation = DEFAULT_RIGHTARM_ROTATION;
      this.leftLegRotation = DEFAULT_LEFTLEG_ROTATION;
      this.rightLegRotation = DEFAULT_RIGHTLEG_ROTATION;
      this.setSilent(true);
      this.noClip = this.t();
      this.setSize(0.5F, 1.975F);
   }

   public EntityArmorStand(World var1, double var2, double var4, double var6) {
      this(var1);
      this.setPosition(var2, var4, var6);
   }

   public boolean isServerWorld() {
      return super.isServerWorld() && !this.t();
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(10, (byte)0);
      this.dataWatcher.addObject(11, DEFAULT_HEAD_ROTATION);
      this.dataWatcher.addObject(12, DEFAULT_BODY_ROTATION);
      this.dataWatcher.addObject(13, DEFAULT_LEFTARM_ROTATION);
      this.dataWatcher.addObject(14, DEFAULT_RIGHTARM_ROTATION);
      this.dataWatcher.addObject(15, DEFAULT_LEFTLEG_ROTATION);
      this.dataWatcher.addObject(16, DEFAULT_RIGHTLEG_ROTATION);
   }

   public ItemStack getHeldItem() {
      return this.contents[0];
   }

   public ItemStack getEquipmentInSlot(int var1) {
      return this.contents[var1];
   }

   public ItemStack getCurrentArmor(int var1) {
      return this.contents[var1 + 1];
   }

   public void setCurrentItemOrArmor(int var1, ItemStack var2) {
      this.contents[var1] = var2;
   }

   public ItemStack[] getInventory() {
      return this.contents;
   }

   public boolean replaceItemInInventory(int var1, ItemStack var2) {
      int var4;
      if (var1 == 99) {
         var4 = 0;
      } else {
         var4 = var1 - 100 + 1;
         if (var4 < 0 || var4 >= this.contents.length) {
            return false;
         }
      }

      if (var2 == null || EntityLiving.getArmorPosition(var2) == var4 || var4 == 4 && var2.getItem() instanceof ItemBlock) {
         this.setCurrentItemOrArmor(var4, var2);
         return true;
      } else {
         return false;
      }
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      NBTTagList var3 = new NBTTagList();

      for(int var4 = 0; var4 < this.contents.length; ++var4) {
         NBTTagCompound var5 = new NBTTagCompound();
         if (this.contents[var4] != null) {
            this.contents[var4].writeToNBT(var5);
         }

         var3.appendTag(var5);
      }

      var1.setTag("Equipment", var3);
      if (this.getAlwaysRenderNameTag() && (this.getCustomNameTag() == null || this.getCustomNameTag().length() == 0)) {
         var1.setBoolean("CustomNameVisible", this.getAlwaysRenderNameTag());
      }

      var1.setBoolean("Invisible", this.isInvisible());
      var1.setBoolean("Small", this.h());
      var1.setBoolean("ShowArms", this.f());
      var1.setInteger("DisabledSlots", this.disabledSlots);
      var1.setBoolean("NoGravity", this.t());
      var1.setBoolean("NoBasePlate", this.hasNoBasePlate());
      if (this.hasMarker()) {
         var1.setBoolean("Marker", this.hasMarker());
      }

      var1.setTag("Pose", this.readPoseFromNBT());
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      if (var1.hasKey("Equipment", 9)) {
         NBTTagList var3 = var1.getTagList("Equipment", 10);
         int var4 = 0;
         if (var4 < this.contents.length) {
            this.contents[var4] = ItemStack.loadItemStackFromNBT(var3.getCompoundTagAt(var4));
            ++var4;
         }
      }

      this.setInvisible(var1.getBoolean("Invisible"));
      this.setSmall(var1.getBoolean("Small"));
      this.setShowArms(var1.getBoolean("ShowArms"));
      this.disabledSlots = var1.getInteger("DisabledSlots");
      this.setNoGravity(var1.getBoolean("NoGravity"));
      this.setNoBasePlate(var1.getBoolean("NoBasePlate"));
      this.setMarker(var1.getBoolean("Marker"));
      this.tG = !this.hasMarker();
      this.noClip = this.t();
      NBTTagCompound var5 = var1.getCompoundTag("Pose");
      this.writePoseToNBT(var5);
   }

   public void writePoseToNBT(NBTTagCompound var1) {
      NBTTagList var3 = var1.getTagList("Head", 5);
      if (var3.tagCount() > 0) {
         this.setHeadRotation(new Rotations(var3));
      } else {
         this.setHeadRotation(DEFAULT_HEAD_ROTATION);
      }

      NBTTagList var4 = var1.getTagList("Body", 5);
      if (var4.tagCount() > 0) {
         this.setBodyRotation(new Rotations(var4));
      } else {
         this.setBodyRotation(DEFAULT_BODY_ROTATION);
      }

      NBTTagList var5 = var1.getTagList("LeftArm", 5);
      if (var5.tagCount() > 0) {
         this.setLeftArmRotation(new Rotations(var5));
      } else {
         this.setLeftArmRotation(DEFAULT_LEFTARM_ROTATION);
      }

      NBTTagList var6 = var1.getTagList("RightArm", 5);
      if (var6.tagCount() > 0) {
         this.setRightArmRotation(new Rotations(var6));
      } else {
         this.setRightArmRotation(DEFAULT_RIGHTARM_ROTATION);
      }

      NBTTagList var7 = var1.getTagList("LeftLeg", 5);
      if (var7.tagCount() > 0) {
         this.setLeftLegRotation(new Rotations(var7));
      } else {
         this.setLeftLegRotation(DEFAULT_LEFTLEG_ROTATION);
      }

      NBTTagList var8 = var1.getTagList("RightLeg", 5);
      if (var8.tagCount() > 0) {
         this.setRightLegRotation(new Rotations(var8));
      } else {
         this.setRightLegRotation(DEFAULT_RIGHTLEG_ROTATION);
      }

   }

   public NBTTagCompound readPoseFromNBT() {
      NBTTagCompound var1 = new NBTTagCompound();
      if (!DEFAULT_HEAD_ROTATION.equals(this.headRotation)) {
         var1.setTag("Head", this.headRotation.writeToNBT());
      }

      if (!DEFAULT_BODY_ROTATION.equals(this.bodyRotation)) {
         var1.setTag("Body", this.bodyRotation.writeToNBT());
      }

      if (!DEFAULT_LEFTARM_ROTATION.equals(this.leftArmRotation)) {
         var1.setTag("LeftArm", this.leftArmRotation.writeToNBT());
      }

      if (!DEFAULT_RIGHTARM_ROTATION.equals(this.rightArmRotation)) {
         var1.setTag("RightArm", this.rightArmRotation.writeToNBT());
      }

      if (!DEFAULT_LEFTLEG_ROTATION.equals(this.leftLegRotation)) {
         var1.setTag("LeftLeg", this.leftLegRotation.writeToNBT());
      }

      if (!DEFAULT_RIGHTLEG_ROTATION.equals(this.rightLegRotation)) {
         var1.setTag("RightLeg", this.rightLegRotation.writeToNBT());
      }

      return var1;
   }

   public boolean canBePushed() {
      return false;
   }

   public void collideWithEntity(Entity var1) {
   }

   public void collideWithNearbyEntities() {
      List var2 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox());
      if (var2 != null && !var2.isEmpty()) {
         for(int var3 = 0; var3 < var2.size(); ++var3) {
            Entity var4 = (Entity)var2.get(var3);
            if (var4 instanceof EntityMinecart && ((EntityMinecart)var4).getMinecartType() == EntityMinecart$EnumMinecartType.RIDEABLE && this.getDistanceSqToEntity(var4) <= 0.2) {
               var4.applyEntityCollision(this);
            }
         }
      }

   }

   public boolean interactAt(EntityPlayer var1, Vec3 var2) {
      if (this.hasMarker()) {
         return false;
      } else if (!this.worldObj.isRemote && !var1.isSpectator()) {
         byte var4 = 0;
         ItemStack var5 = var1.getCurrentEquippedItem();
         boolean var6 = var5 != null;
         if (var6 && var5.getItem() instanceof ItemArmor) {
            ItemArmor var7 = (ItemArmor)var5.getItem();
            if (var7.armorType == 3) {
               var4 = 1;
            }

            if (var7.armorType == 2) {
               var4 = 2;
            }

            if (var7.armorType == 1) {
               var4 = 3;
            }

            if (var7.armorType == 0) {
               var4 = 4;
            }
         }

         if (var6 && (var5.getItem() == Items.skull || var5.getItem() == Item.getItemFromBlock(Blocks.pumpkin))) {
            var4 = 4;
         }

         double var20 = 0.1;
         double var9 = 0.9;
         double var11 = 0.4;
         double var13 = 1.6;
         byte var15 = 0;
         boolean var16 = this.h();
         double var17 = var16 ? var2.yCoord * (double)2.0F : var2.yCoord;
         if (var17 >= 0.1 && var17 < 0.1 + (var16 ? 0.8 : 0.45) && this.contents[1] != null) {
            var15 = 1;
         }

         if (var17 >= 0.9 + (var16 ? 0.3 : (double)0.0F) && var17 < 0.9 + (var16 ? (double)1.0F : 0.7) && this.contents[3] != null) {
            var15 = 3;
         }

         if (var17 >= 0.4 && var17 < 0.4 + (var16 ? (double)1.0F : 0.8) && this.contents[2] != null) {
            var15 = 2;
         }

         if (var17 >= 1.6 && this.contents[4] != null) {
            var15 = 4;
         }

         boolean var19 = this.contents[var15] != null;
         if ((this.disabledSlots & 1 << var15) != 0 || (this.disabledSlots & 1 << var4) != 0) {
            var15 = var4;
            if ((this.disabledSlots & 1 << var4) != 0) {
               if ((this.disabledSlots & 1) != 0) {
                  return true;
               }

               var15 = 0;
            }
         }

         if (var6 && var4 == 0 && !this.f()) {
            return true;
         } else {
            if (var6) {
               this.E(var1, var4);
            }

            if (var19) {
               this.E(var1, var15);
            }

            return true;
         }
      } else {
         return true;
      }
   }

   public void E(EntityPlayer var1, int var2) {
      ItemStack var4 = this.contents[var2];
      if ((var4 == null || (this.disabledSlots & 1 << var2 + 8) == 0) && (var4 != null || (this.disabledSlots & 1 << var2 + 16) == 0)) {
         int var5 = var1.inventory.currentItem;
         ItemStack var6 = var1.inventory.getStackInSlot(var5);
         if (var1.capabilities.isCreativeMode && (var4 == null || var4.getItem() == Item.getItemFromBlock(Blocks.air)) && var6 != null) {
            ItemStack var7 = var6.copy();
            var7.stackSize = 1;
            this.setCurrentItemOrArmor(var2, var7);
         }

         if (var6 != null && var6.stackSize > 1) {
            if (var4 != null) {
               return;
            }

            ItemStack var8 = var6.copy();
            var8.stackSize = 1;
            this.setCurrentItemOrArmor(var2, var8);
            --var6.stackSize;
         }

         this.setCurrentItemOrArmor(var2, var6);
         var1.inventory.setInventorySlotContents(var5, var4);
      }

   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.worldObj.isRemote) {
         return false;
      } else if (DamageSource.outOfWorld.equals(var1)) {
         this.setDead();
         return false;
      } else if (!this.isEntityInvulnerable(var1) && !this.canInteract && !this.hasMarker()) {
         if (var1.G()) {
            this.dropContents();
            this.setDead();
            return false;
         } else if (DamageSource.inFire.equals(var1)) {
            if (!this.isBurning()) {
               this.setFire(5);
            }

            this.damageArmorStand(0.15F);
            return false;
         } else if (DamageSource.onFire.equals(var1) && this.getHealth() > 0.5F) {
            this.damageArmorStand(4.0F);
            return false;
         } else {
            boolean var4 = "arrow".equals(var1.getDamageType());
            boolean var5 = "player".equals(var1.getDamageType());
            if (!var5 && !var4) {
               return false;
            } else {
               if (var1.getSourceOfDamage() instanceof EntityArrow) {
                  var1.getSourceOfDamage().setDead();
               }

               if (var1.getEntity() instanceof EntityPlayer && !((EntityPlayer)var1.getEntity()).capabilities.allowEdit) {
                  return false;
               } else if (var1.isCreativePlayer()) {
                  this.playParticles();
                  this.setDead();
                  return false;
               } else {
                  long var6 = this.worldObj.j();
                  if (var6 - this.punchCooldown > db && !var4) {
                     this.punchCooldown = var6;
                  }

                  this.dropBlock();
                  this.playParticles();
                  this.setDead();
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   public boolean isInRangeToRenderDist(double var1) {
      double var3 = this.getEntityBoundingBox().getAverageEdgeLength() * (double)4.0F;
      if (Double.isNaN(var3) || var3 == (double)0.0F) {
         var3 = (double)4.0F;
      }

      var3 *= (double)64.0F;
      return var1 < var3 * var3;
   }

   public void playParticles() {
      if (this.worldObj instanceof WorldServer) {
         ((WorldServer)this.worldObj).spawnParticle(EnumParticleTypes.BLOCK_DUST, this.posX, this.posY + (double)this.height / (double)1.5F, this.posZ, 10, (double)(this.width / 4.0F), (double)(this.height / 4.0F), (double)(this.width / 4.0F), 0.05, new int[]{Block.getStateId(Blocks.planks.getDefaultState())});
      }

   }

   public void damageArmorStand(float var1) {
      float var3 = this.getHealth();
      var3 -= var1;
      if (var3 <= 0.5F) {
         this.dropContents();
         this.setDead();
      } else {
         this.setHealth(var3);
      }

   }

   public void dropBlock() {
      Block.spawnAsEntity(this.worldObj, new BlockPos(this), new ItemStack(Items.armor_stand));
      this.dropContents();
   }

   public void dropContents() {
      int var2 = 0;
      if (var2 < this.contents.length) {
         if (this.contents[var2] != null && this.contents[var2].stackSize > 0) {
            if (this.contents[var2] != null) {
               Block.spawnAsEntity(this.worldObj, (new BlockPos(this)).up(), this.contents[var2]);
            }

            this.contents[var2] = null;
         }

         ++var2;
      }

   }

   public float updateDistance(float var1, float var2) {
      this.prevRenderYawOffset = this.prevRotationYaw;
      this.renderYawOffset = this.rotationYaw;
      return 0.0F;
   }

   public float getEyeHeight() {
      return this.isChild() ? this.height * 0.5F : this.height * 0.9F;
   }

   public void moveEntityWithHeading(float var1, float var2) {
      if (!this.t()) {
         super.moveEntityWithHeading(var1, var2);
      }

   }

   public void onUpdate() {
      super.onUpdate();
      Rotations var2 = this.dataWatcher.getWatchableObjectRotations(11);
      if (!this.headRotation.equals(var2)) {
         this.setHeadRotation(var2);
      }

      Rotations var3 = this.dataWatcher.getWatchableObjectRotations(12);
      if (!this.bodyRotation.equals(var3)) {
         this.setBodyRotation(var3);
      }

      Rotations var4 = this.dataWatcher.getWatchableObjectRotations(13);
      if (!this.leftArmRotation.equals(var4)) {
         this.setLeftArmRotation(var4);
      }

      Rotations var5 = this.dataWatcher.getWatchableObjectRotations(14);
      if (!this.rightArmRotation.equals(var5)) {
         this.setRightArmRotation(var5);
      }

      Rotations var6 = this.dataWatcher.getWatchableObjectRotations(15);
      if (!this.leftLegRotation.equals(var6)) {
         this.setLeftLegRotation(var6);
      }

      Rotations var7 = this.dataWatcher.getWatchableObjectRotations(16);
      if (!this.rightLegRotation.equals(var7)) {
         this.setRightLegRotation(var7);
      }

      boolean var8 = this.hasMarker();
      if (!this.tG && var8) {
         this.r(false);
      } else {
         if (!this.tG || var8) {
            return;
         }

         this.r(true);
      }

      this.tG = var8;
   }

   public void r(boolean var1) {
      double var3 = this.posX;
      double var5 = this.posY;
      double var7 = this.posZ;
      if (var1) {
         this.setSize(0.5F, 1.975F);
      } else {
         this.setSize(0.0F, 0.0F);
      }

      this.setPosition(var3, var5, var7);
   }

   public void updatePotionMetadata() {
      this.setInvisible(this.canInteract);
   }

   public void setInvisible(boolean var1) {
      this.canInteract = var1;
      super.setInvisible(var1);
   }

   public boolean isChild() {
      return this.h();
   }

   public void onKillCommand() {
      this.setDead();
   }

   public boolean isImmuneToExplosions() {
      return this.isInvisible();
   }

   public void setSmall(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(10);
      if (var1) {
         var3 = (byte)(var3 | 1);
      }

      var3 = (byte)(var3 & -2);
      this.dataWatcher.updateObject(10, var3);
   }

   public boolean h() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 1) != 0;
   }

   public void setNoGravity(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(10);
      if (var1) {
         var3 = (byte)(var3 | 2);
      } else {
         var3 = (byte)(var3 & -3);
      }

      this.dataWatcher.updateObject(10, var3);
   }

   public boolean t() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 2) != 0;
   }

   public void setShowArms(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(10);
      if (var1) {
         var3 = (byte)(var3 | 4);
      } else {
         var3 = (byte)(var3 & -5);
      }

      this.dataWatcher.updateObject(10, var3);
   }

   public boolean f() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 4) != 0;
   }

   public void setNoBasePlate(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(10);
      if (var1) {
         var3 = (byte)(var3 | 8);
      } else {
         var3 = (byte)(var3 & -9);
      }

      this.dataWatcher.updateObject(10, var3);
   }

   public boolean hasNoBasePlate() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 8) != 0;
   }

   public void setMarker(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(10);
      if (var1) {
         var3 = (byte)(var3 | 16);
      } else {
         var3 = (byte)(var3 & -17);
      }

      this.dataWatcher.updateObject(10, var3);
   }

   public boolean hasMarker() {
      return (this.dataWatcher.getWatchableObjectByte(10) & 16) != 0;
   }

   public void setHeadRotation(Rotations var1) {
      this.headRotation = var1;
      this.dataWatcher.updateObject(11, var1);
   }

   public void setBodyRotation(Rotations var1) {
      this.bodyRotation = var1;
      this.dataWatcher.updateObject(12, var1);
   }

   public void setLeftArmRotation(Rotations var1) {
      this.leftArmRotation = var1;
      this.dataWatcher.updateObject(13, var1);
   }

   public void setRightArmRotation(Rotations var1) {
      this.rightArmRotation = var1;
      this.dataWatcher.updateObject(14, var1);
   }

   public void setLeftLegRotation(Rotations var1) {
      this.leftLegRotation = var1;
      this.dataWatcher.updateObject(15, var1);
   }

   public void setRightLegRotation(Rotations var1) {
      this.rightLegRotation = var1;
      this.dataWatcher.updateObject(16, var1);
   }

   public Rotations getHeadRotation() {
      return this.headRotation;
   }

   public Rotations getBodyRotation() {
      return this.bodyRotation;
   }

   public Rotations getLeftArmRotation() {
      return this.leftArmRotation;
   }

   public Rotations getRightArmRotation() {
      return this.rightArmRotation;
   }

   public Rotations getLeftLegRotation() {
      return this.leftLegRotation;
   }

   public Rotations getRightLegRotation() {
      return this.rightLegRotation;
   }

   public boolean canBeCollidedWith() {
      return super.canBeCollidedWith() && !this.hasMarker();
   }
}
