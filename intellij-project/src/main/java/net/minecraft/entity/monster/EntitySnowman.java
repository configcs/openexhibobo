package net.minecraft.entity.monster;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntitySnowman extends EntityGolem implements IRangedAttackMob {
   public static final String eb = "random.bow";

   public EntitySnowman(World var1) {
      super(var1);
      this.setSize(0.7F, 1.9F);
      ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
      this.tasks.addTask(1, new EntityAIArrowAttack(this, (double)1.25F, 20, 10.0F));
      this.tasks.addTask(2, new EntityAIWander(this, (double)1.0F));
      this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
      this.tasks.addTask(4, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityLiving.class, 10, true, false, IMob.mobSelector));
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)4.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.2F);
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (!this.worldObj.isRemote) {
         int var2 = MathHelper.floorDouble(this.posX);
         int var3 = MathHelper.floorDouble(this.posY);
         int var4 = MathHelper.floorDouble(this.posZ);
         if (this.isWet()) {
            this.attackEntityFrom(DamageSource.drown, 1.0F);
         }

         if (this.worldObj.getBiomeGenForCoords(new BlockPos(var2, 0, var4)).getFloatTemperature(new BlockPos(var2, var3, var4)) > 1.0F) {
            this.attackEntityFrom(DamageSource.onFire, 1.0F);
         }

         for(int var5 = 0; var5 < 4; ++var5) {
            var2 = MathHelper.floorDouble(this.posX + (double)((float)(var5 % 2 * 2 - 1) * 0.25F));
            var3 = MathHelper.floorDouble(this.posY);
            var4 = MathHelper.floorDouble(this.posZ + (double)((float)(var5 / 2 % 2 * 2 - 1) * 0.25F));
            BlockPos var6 = new BlockPos(var2, var3, var4);
            if (this.worldObj.getBlockState(var6).getBlock().getMaterial() == Material.air && this.worldObj.getBiomeGenForCoords(new BlockPos(var2, 0, var4)).getFloatTemperature(var6) < 0.8F && Blocks.snow_layer.canPlaceBlockAt(this.worldObj, var6)) {
               this.worldObj.setBlockState(var6, Blocks.snow_layer.getDefaultState());
            }
         }
      }

   }

   public Item getDropItem() {
      return Items.snowball;
   }

   public void dropFewItems(boolean var1, int var2) {
      int var4 = this.rand.nextInt(16);

      for(int var5 = 0; var5 < var4; ++var5) {
         this.dropItem(Items.snowball, 1);
      }

   }

   public void attackEntityWithRangedAttack(EntityLivingBase var1, float var2) {
      EntitySnowball var3 = new EntitySnowball(this.worldObj, this);
      double var4 = var1.posY + (double)var1.getEyeHeight() - (double)1.1F;
      double var6 = var1.posX - this.posX;
      double var8 = var4 - var3.posY;
      double var10 = var1.posZ - this.posZ;
      float var12 = MathHelper.sqrt_double(var6 * var6 + var10 * var10) * 0.2F;
      var3.setThrowableHeading(var6, var8 + (double)var12, var10, 1.6F, 12.0F);
      this.playSound("random.bow", 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
      this.worldObj.spawnEntityInWorld(var3);
   }

   public float getEyeHeight() {
      return 1.7F;
   }
}
