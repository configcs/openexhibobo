package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityCow extends EntityAnimal {
   public EntityCow(World var1) {
      super(var1);
      this.setSize(0.9F, 1.3F);
      ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIPanic(this, (double)2.0F));
      this.tasks.addTask(2, new EntityAIMate(this, (double)1.0F));
      this.tasks.addTask(3, new EntityAITempt(this, (double)1.25F, Items.wheat, false));
      this.tasks.addTask(4, new EntityAIFollowParent(this, (double)1.25F));
      this.tasks.addTask(5, new EntityAIWander(this, (double)1.0F));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
      this.tasks.addTask(7, new EntityAILookIdle(this));
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.2F);
   }

   public String getLivingSound() {
      return "mob.cow.say";
   }

   public String getHurtSound() {
      return "mob.cow.hurt";
   }

   public String getDeathSound() {
      return "mob.cow.hurt";
   }

   public void playStepSound(BlockPos var1, Block var2) {
      this.playSound("mob.cow.step", 0.15F, 1.0F);
   }

   public float getSoundVolume() {
      return 0.4F;
   }

   public Item getDropItem() {
      return Items.leather;
   }

   public void dropFewItems(boolean var1, int var2) {
      int var4 = this.rand.nextInt(3) + this.rand.nextInt(1 + var2);

      for(int var5 = 0; var5 < var4; ++var5) {
         this.dropItem(Items.leather, 1);
      }

      var4 = this.rand.nextInt(3) + 1 + this.rand.nextInt(1 + var2);

      for(int var7 = 0; var7 < var4; ++var7) {
         if (this.isBurning()) {
            this.dropItem(Items.cooked_beef, 1);
         } else {
            this.dropItem(Items.beef, 1);
         }
      }

   }

   public boolean interact(EntityPlayer var1) {
      ItemStack var3 = var1.inventory.getCurrentItem();
      if (var3 != null && var3.getItem() == Items.bucket && !var1.capabilities.isCreativeMode && !this.isChild()) {
         if (var3.stackSize-- == 1) {
            var1.inventory.setInventorySlotContents(var1.inventory.currentItem, new ItemStack(Items.milk_bucket));
         } else if (!var1.inventory.addItemStackToInventory(new ItemStack(Items.milk_bucket))) {
            var1.dropPlayerItemWithRandomChoice(new ItemStack(Items.milk_bucket, 1, 0), false);
         }

         return true;
      } else {
         return super.interact(var1);
      }
   }

   public EntityCow createChild(EntityAgeable var1) {
      return new EntityCow(this.worldObj);
   }

   public float getEyeHeight() {
      return this.height;
   }

   public EntityAgeable createChild2(EntityAgeable var1) {
      return this.createChild(var1);
   }
}
