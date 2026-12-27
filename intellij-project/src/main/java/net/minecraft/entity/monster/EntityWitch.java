package net.minecraft.entity.monster;

import java.util.List;
import java.util.UUID;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityWitch extends EntityMob implements IRangedAttackMob {
   public static final UUID MODIFIER_UUID = UUID.fromString("5CD17E52-A79A-43D3-A529-90FDE04B181E");
   public static final AttributeModifier MODIFIER;
   public static final Item[] witchDrops;
   public int witchAttackTimer;

   public EntityWitch(World var1) {
      super(var1);
      this.setSize(0.6F, 1.95F);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIArrowAttack(this, (double)1.0F, 60, 10.0F));
      this.tasks.addTask(2, new EntityAIWander(this, (double)1.0F));
      this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(3, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false, new Class[0]));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));
   }

   public void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(21, (byte)0);
   }

   public String getLivingSound() {
      return null;
   }

   public String getHurtSound() {
      return null;
   }

   public String getDeathSound() {
      return null;
   }

   public void setAggressive(boolean var1) {
      this.getDataWatcher().updateObject(21, (byte)(var1 ? 1 : 0));
   }

   public boolean getAggressive() {
      return this.getDataWatcher().getWatchableObjectByte(21) == 1;
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)26.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.25F);
   }

   public void onLivingUpdate() {
      if (!this.worldObj.isRemote) {
         if (this.getAggressive()) {
            if (this.witchAttackTimer-- <= 0) {
               this.setAggressive(false);
               ItemStack var6 = this.getHeldItem();
               this.setCurrentItemOrArmor(0, (ItemStack)null);
               if (var6 != null && var6.getItem() == Items.potionitem) {
                  List var7 = Items.potionitem.getEffects(var6);
                  if (var7 != null) {
                     for(PotionEffect var5 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var7)) {
                        this.addPotionEffect(new PotionEffect(var5));
                     }
                  }
               }

               this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).removeModifier(MODIFIER);
            }
         } else {
            short var2 = -1;
            if (this.rand.nextFloat() < 0.15F && this.isInsideOfMaterial(Material.water) && !this.isPotionActive(Potion.waterBreathing)) {
               var2 = 8237;
            } else if (this.rand.nextFloat() < 0.15F && this.isBurning() && !this.isPotionActive(Potion.fireResistance)) {
               var2 = 16307;
            } else if (this.rand.nextFloat() < 0.05F && this.getHealth() < this.getMaxHealth()) {
               var2 = 16341;
            } else if (this.rand.nextFloat() < 0.25F && this.getAttackTarget() != null && !this.isPotionActive(Potion.moveSpeed) && this.getAttackTarget().getDistanceSqToEntity(this) > (double)121.0F) {
               var2 = 16274;
            } else if (this.rand.nextFloat() < 0.25F && this.getAttackTarget() != null && !this.isPotionActive(Potion.moveSpeed) && this.getAttackTarget().getDistanceSqToEntity(this) > (double)121.0F) {
               var2 = 16274;
            }

            if (var2 > -1) {
               this.setCurrentItemOrArmor(0, new ItemStack(Items.potionitem, 1, var2));
               this.witchAttackTimer = this.getHeldItem().getMaxItemUseDuration();
               this.setAggressive(true);
               IAttributeInstance var3 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
               var3.removeModifier(MODIFIER);
               var3.applyModifier(MODIFIER);
            }
         }

         if (this.rand.nextFloat() < 7.5E-4F) {
            this.worldObj.setEntityState(this, (byte)15);
         }
      }

      super.onLivingUpdate();
   }

   public void handleStatusUpdate(byte var1) {
      if (var1 == 15) {
         for(int var3 = 0; var3 < this.rand.nextInt(35) + 10; ++var3) {
            this.worldObj.spawnParticle(EnumParticleTypes.SPELL_WITCH, this.posX + this.rand.nextGaussian() * (double)0.13F, this.getEntityBoundingBox().maxY + (double)0.5F + this.rand.nextGaussian() * (double)0.13F, this.posZ + this.rand.nextGaussian() * (double)0.13F, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }
      } else {
         super.handleStatusUpdate(var1);
      }

   }

   public float applyPotionDamageCalculations(DamageSource var1, float var2) {
      var2 = super.applyPotionDamageCalculations(var1, var2);
      if (var1.getEntity() == this) {
         var2 = 0.0F;
      }

      if (var1.O()) {
         var2 = (float)((double)var2 * 0.15);
      }

      return var2;
   }

   public void dropFewItems(boolean var1, int var2) {
      int var4 = this.rand.nextInt(3) + 1;

      for(int var5 = 0; var5 < var4; ++var5) {
         int var6 = this.rand.nextInt(3);
         Item var7 = witchDrops[this.rand.nextInt(witchDrops.length)];
         if (var2 > 0) {
            var6 += this.rand.nextInt(var2 + 1);
         }

         for(int var8 = 0; var8 < var6; ++var8) {
            this.dropItem(var7, 1);
         }
      }

   }

   public void attackEntityWithRangedAttack(EntityLivingBase var1, float var2) {
      if (!this.getAggressive()) {
         EntityPotion var4 = new EntityPotion(this.worldObj, this, 32732);
         double var5 = var1.posY + (double)var1.getEyeHeight() - (double)1.1F;
         var4.rotationPitch -= -20.0F;
         double var7 = var1.posX + var1.motionX - this.posX;
         double var9 = var5 - this.posY;
         double var11 = var1.posZ + var1.motionZ - this.posZ;
         float var13 = MathHelper.sqrt_double(var7 * var7 + var11 * var11);
         if (var13 >= 8.0F && !var1.isPotionActive(Potion.moveSlowdown)) {
            var4.setPotionDamage(32698);
         } else if (var1.getHealth() >= 8.0F && !var1.isPotionActive(Potion.poison)) {
            var4.setPotionDamage(32660);
         } else if (var13 <= 3.0F && !var1.isPotionActive(Potion.weakness) && this.rand.nextFloat() < 0.25F) {
            var4.setPotionDamage(32696);
         }

         var4.setThrowableHeading(var7, var9 + (double)(var13 * 0.2F), var11, 0.75F, 8.0F);
         this.worldObj.spawnEntityInWorld(var4);
      }

   }

   public float getEyeHeight() {
      return 1.62F;
   }

   static {
      MODIFIER = (new AttributeModifier(MODIFIER_UUID, "Drinking speed penalty", (double)-0.25F, 0)).setSaved(false);
      witchDrops = new Item[]{Items.glowstone_dust, Items.sugar, Items.redstone, Items.spider_eye, Items.glass_bottle, Items.gunpowder, Items.stick, Items.stick};
   }
}
