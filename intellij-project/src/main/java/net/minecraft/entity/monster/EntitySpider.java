package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateClimber;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntitySpider extends EntityMob {
   public static final long fb = -597396864593035265L;

   public EntitySpider(World var1) {
      super(var1);
      this.setSize(1.4F, 0.9F);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(3, new EntityAILeapAtTarget(this, 0.4F));
      this.tasks.addTask(4, new EntitySpider$AISpiderAttack(this, EntityPlayer.class));
      this.tasks.addTask(4, new EntitySpider$AISpiderAttack(this, EntityIronGolem.class));
      this.tasks.addTask(5, new EntityAIWander(this, 0.8));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(6, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false, new Class[0]));
      this.targetTasks.addTask(2, new EntitySpider$AISpiderTarget(this, EntityPlayer.class));
      this.targetTasks.addTask(3, new EntitySpider$AISpiderTarget(this, EntityIronGolem.class));
   }

   public double getMountedYOffset() {
      return (double)(this.height * 0.5F);
   }

   public PathNavigate getNewNavigator(World var1) {
      return new PathNavigateClimber(this, var1);
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote) {
         this.setBesideClimbableBlock(this.isCollidedHorizontally);
      }

   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)16.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.3F);
   }

   public String getLivingSound() {
      return "mob.spider.say";
   }

   public String getHurtSound() {
      return "mob.spider.say";
   }

   public String getDeathSound() {
      return "mob.spider.death";
   }

   public void playStepSound(BlockPos var1, Block var2) {
      this.playSound("mob.spider.step", 0.15F, 1.0F);
   }

   public Item getDropItem() {
      return Items.string;
   }

   public void dropFewItems(boolean var1, int var2) {
      super.dropFewItems(var1, var2);
      if (var1 && (this.rand.nextInt(3) == 0 || this.rand.nextInt(1 + var2) > 0)) {
         this.dropItem(Items.spider_eye, 1);
      }

   }

   public boolean isOnLadder() {
      return this.isBesideClimbableBlock();
   }

   public void setInWeb() {
   }

   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.ARTHROPOD;
   }

   public boolean isPotionApplicable(PotionEffect var1) {
      return var1.getPotionID() == Potion.poison.id ? false : super.isPotionApplicable(var1);
   }

   public boolean isBesideClimbableBlock() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setBesideClimbableBlock(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(16);
      if (var1) {
         var3 = (byte)(var3 | 1);
      } else {
         var3 = (byte)(var3 & -2);
      }

      this.dataWatcher.updateObject(16, var3);
   }

   public IEntityLivingData onInitialSpawn(DifficultyInstance var1, IEntityLivingData var2) {
      var2 = super.onInitialSpawn(var1, var2);
      if (this.worldObj.rand.nextInt(100) == 0) {
         EntitySkeleton var3 = new EntitySkeleton(this.worldObj);
         var3.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
         var3.onInitialSpawn(var1, (IEntityLivingData)null);
         this.worldObj.spawnEntityInWorld(var3);
         var3.mountEntity(this);
      }

      if (var2 == null) {
         var2 = new EntitySpider$GroupData();
         if (this.worldObj.getDifficulty() == EnumDifficulty.HARD && this.worldObj.rand.nextFloat() < 0.1F * var1.getClampedAdditionalDifficulty()) {
            ((EntitySpider$GroupData)var2).g(this.worldObj.rand);
         }
      }

      if (var2 instanceof EntitySpider$GroupData) {
         int var5 = ((EntitySpider$GroupData)var2).potionEffectId;
         if (var5 > 0 && Potion.potionTypes[var5] != null) {
            this.addPotionEffect(new PotionEffect(var5, (int)fb));
         }
      }

      return var2;
   }

   public float getEyeHeight() {
      return 0.65F;
   }
}
