package net.minecraft.entity.monster;

import com.google.common.collect.Sets;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityEnderman extends EntityMob {
   public static final UUID attackingSpeedBoostModifierUUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
   public static final AttributeModifier attackingSpeedBoostModifier;
   public static final Set carriableBlocks;
   public boolean isAggressive;

   public EntityEnderman(World var1) {
      super(var1);
      this.setSize(0.6F, 2.9F);
      this.stepHeight = 1.0F;
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIAttackOnCollide(this, (double)1.0F, false));
      this.tasks.addTask(7, new EntityAIWander(this, (double)1.0F));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.tasks.addTask(10, new EntityEnderman$AIPlaceBlock(this));
      this.tasks.addTask(11, new EntityEnderman$AITakeBlock(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false, new Class[0]));
      this.targetTasks.addTask(2, new EntityEnderman$AIFindPlayer(this));
      this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityEndermite.class, 10, true, false, new EntityEnderman$1(this)));
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)40.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.3F);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)7.0F);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)64.0F);
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Short((short)0));
      this.dataWatcher.addObject(17, new Byte((byte)0));
      this.dataWatcher.addObject(18, new Byte((byte)0));
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      IBlockState var2 = this.getHeldBlockState();
      var1.setShort("carried", (short)Block.getIdFromBlock(var2.getBlock()));
      var1.setShort("carriedData", (short)var2.getBlock().getMetaFromState(var2));
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      IBlockState var3;
      if (var1.hasKey("carried", 8)) {
         var3 = Block.getBlockFromName(var1.getString("carried")).getStateFromMeta(var1.getShort("carriedData") & '\uffff');
      } else {
         var3 = Block.getBlockById(var1.getShort("carried")).getStateFromMeta(var1.getShort("carriedData") & '\uffff');
      }

      this.setHeldBlockState(var3);
   }

   public boolean shouldAttackPlayer(EntityPlayer var1) {
      ItemStack var2 = var1.inventory.armorInventory[3];
      if (var2 != null && var2.getItem() == Item.getItemFromBlock(Blocks.pumpkin)) {
         return false;
      } else {
         Vec3 var3 = var1.getLook(1.0F).normalize();
         Vec3 var4 = new Vec3(this.posX - var1.posX, this.getEntityBoundingBox().minY + (double)(this.height / 2.0F) - (var1.posY + (double)var1.getEyeHeight()), this.posZ - var1.posZ);
         double var5 = var4.lengthVector();
         var4 = var4.normalize();
         double var7 = var3.dotProduct(var4);
         return var7 > (double)1.0F - 0.025 / var5 ? var1.canEntityBeSeen(this) : false;
      }
   }

   public float getEyeHeight() {
      return 2.55F;
   }

   public void onLivingUpdate() {
      if (this.worldObj.isRemote) {
         for(int var2 = 0; var2 < 2; ++var2) {
            this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, this.posX + (this.rand.nextDouble() - (double)0.5F) * (double)this.width, this.posY + this.rand.nextDouble() * (double)this.height - (double)0.25F, this.posZ + (this.rand.nextDouble() - (double)0.5F) * (double)this.width, (this.rand.nextDouble() - (double)0.5F) * (double)2.0F, -this.rand.nextDouble(), (this.rand.nextDouble() - (double)0.5F) * (double)2.0F, new int[0]);
         }
      }

      this.isJumping = false;
      super.onLivingUpdate();
   }

   public void updateAITasks() {
      if (this.isWet()) {
         this.attackEntityFrom(DamageSource.drown, 1.0F);
      }

      if (this.isScreaming() && !this.isAggressive && this.rand.nextInt(100) == 0) {
         this.setScreaming(false);
      }

      if (this.worldObj.b()) {
         float var1 = this.getBrightness(1.0F);
         if (var1 > 0.5F && this.worldObj.canSeeSky(new BlockPos(this)) && this.rand.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F) {
            this.setAttackTarget((EntityLivingBase)null);
            this.setScreaming(false);
            this.isAggressive = false;
            this.teleportRandomly();
         }
      }

      super.updateAITasks();
   }

   public boolean teleportRandomly() {
      double var1 = this.posX + (this.rand.nextDouble() - (double)0.5F) * (double)64.0F;
      double var3 = this.posY + (double)(this.rand.nextInt(64) - 32);
      double var5 = this.posZ + (this.rand.nextDouble() - (double)0.5F) * (double)64.0F;
      return this.teleportTo(var1, var3, var5);
   }

   public boolean teleportToEntity(Entity var1) {
      Vec3 var2 = new Vec3(this.posX - var1.posX, this.getEntityBoundingBox().minY + (double)(this.height / 2.0F) - var1.posY + (double)var1.getEyeHeight(), this.posZ - var1.posZ);
      var2 = var2.normalize();
      double var3 = (double)16.0F;
      double var5 = this.posX + (this.rand.nextDouble() - (double)0.5F) * (double)8.0F - var2.xCoord * var3;
      double var7 = this.posY + (double)(this.rand.nextInt(16) - 8) - var2.yCoord * var3;
      double var9 = this.posZ + (this.rand.nextDouble() - (double)0.5F) * (double)8.0F - var2.zCoord * var3;
      return this.teleportTo(var5, var7, var9);
   }

   public boolean teleportTo(double var1, double var3, double var5) {
      double var8 = this.posX;
      double var10 = this.posY;
      double var12 = this.posZ;
      this.posX = var1;
      this.posY = var3;
      this.posZ = var5;
      boolean var14 = false;
      BlockPos var15 = new BlockPos(this.posX, this.posY, this.posZ);
      if (this.worldObj.isBlockLoaded(var15)) {
         boolean var16 = false;

         while(!var16 && var15.getY() > 0) {
            BlockPos var17 = var15.down();
            Block var18 = this.worldObj.getBlockState(var17).getBlock();
            if (var18.getMaterial().blocksMovement()) {
               var16 = true;
            } else {
               --this.posY;
               var15 = var17;
            }
         }

         if (var16) {
            super.setPositionAndUpdate(this.posX, this.posY, this.posZ);
            if (this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty() && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox())) {
               var14 = true;
            }
         }
      }

      if (!var14) {
         this.setPosition(var8, var10, var12);
         return false;
      } else {
         short var29 = 128;

         for(int var30 = 0; var30 < var29; ++var30) {
            double var31 = (double)var30 / ((double)var29 - (double)1.0F);
            float var20 = (this.rand.nextFloat() - 0.5F) * 0.2F;
            float var21 = (this.rand.nextFloat() - 0.5F) * 0.2F;
            float var22 = (this.rand.nextFloat() - 0.5F) * 0.2F;
            double var23 = var8 + (this.posX - var8) * var31 + (this.rand.nextDouble() - (double)0.5F) * (double)this.width * (double)2.0F;
            double var25 = var10 + (this.posY - var10) * var31 + this.rand.nextDouble() * (double)this.height;
            double var27 = var12 + (this.posZ - var12) * var31 + (this.rand.nextDouble() - (double)0.5F) * (double)this.width * (double)2.0F;
            this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, var23, var25, var27, (double)var20, (double)var21, (double)var22, new int[0]);
         }

         this.worldObj.playSoundEffect(var8, var10, var12, "mob.endermen.portal", 1.0F, 1.0F);
         this.playSound("mob.endermen.portal", 1.0F, 1.0F);
         return true;
      }
   }

   public String getLivingSound() {
      return this.isScreaming() ? "mob.endermen.scream" : "mob.endermen.idle";
   }

   public String getHurtSound() {
      return "mob.endermen.hit";
   }

   public String getDeathSound() {
      return "mob.endermen.death";
   }

   public Item getDropItem() {
      return Items.ender_pearl;
   }

   public void dropFewItems(boolean var1, int var2) {
      Item var4 = this.getDropItem();
      if (var4 != null) {
         int var5 = this.rand.nextInt(2 + var2);

         for(int var6 = 0; var6 < var5; ++var6) {
            this.dropItem(var4, 1);
         }
      }

   }

   public void setHeldBlockState(IBlockState var1) {
      this.dataWatcher.updateObject(16, (short)(Block.getStateId(var1) & '\uffff'));
   }

   public IBlockState getHeldBlockState() {
      return Block.getStateById(this.dataWatcher.getWatchableObjectShort(16) & '\uffff');
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else {
         if (var1.getEntity() == null || !(var1.getEntity() instanceof EntityEndermite)) {
            if (!this.worldObj.isRemote) {
               this.setScreaming(true);
            }

            if (var1 instanceof EntityDamageSource && var1.getEntity() instanceof EntityPlayer) {
               if (var1.getEntity() instanceof EntityPlayerMP && ((EntityPlayerMP)var1.getEntity()).theItemInWorldManager.isCreative()) {
                  this.setScreaming(false);
               } else {
                  this.isAggressive = true;
               }
            }

            if (var1 instanceof EntityDamageSourceIndirect) {
               this.isAggressive = false;

               for(int var5 = 0; var5 < 64; ++var5) {
                  if (this.teleportRandomly()) {
                     return true;
                  }
               }

               return false;
            }
         }

         boolean var4 = super.attackEntityFrom(var1, var2);
         if (var1.T() && this.rand.nextInt(10) != 0) {
            this.teleportRandomly();
         }

         return var4;
      }
   }

   public boolean isScreaming() {
      return this.dataWatcher.getWatchableObjectByte(18) > 0;
   }

   public void setScreaming(boolean var1) {
      this.dataWatcher.updateObject(18, (byte)(var1 ? 1 : 0));
   }

   static {
      attackingSpeedBoostModifier = (new AttributeModifier(attackingSpeedBoostModifierUUID, "Attacking speed boost", (double)0.15F, 0)).setSaved(false);
      carriableBlocks = Sets.newIdentityHashSet();
      carriableBlocks.add(Blocks.grass);
      carriableBlocks.add(Blocks.dirt);
      carriableBlocks.add(Blocks.sand);
      carriableBlocks.add(Blocks.gravel);
      carriableBlocks.add(Blocks.yellow_flower);
      carriableBlocks.add(Blocks.red_flower);
      carriableBlocks.add(Blocks.brown_mushroom);
      carriableBlocks.add(Blocks.red_mushroom);
      carriableBlocks.add(Blocks.tnt);
      carriableBlocks.add(Blocks.cactus);
      carriableBlocks.add(Blocks.clay);
      carriableBlocks.add(Blocks.pumpkin);
      carriableBlocks.add(Blocks.melon_block);
      carriableBlocks.add(Blocks.mycelium);
   }
}
