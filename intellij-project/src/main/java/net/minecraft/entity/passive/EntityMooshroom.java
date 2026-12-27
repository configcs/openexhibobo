package net.minecraft.entity.passive;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityMooshroom extends EntityCow {
   public static final String gb = "mob.sheep.shear";

   public EntityMooshroom(World var1) {
      super(var1);
      this.setSize(0.9F, 1.3F);
      this.spawnableBlock = Blocks.mycelium;
   }

   public boolean interact(EntityPlayer var1) {
      ItemStack var3 = var1.inventory.getCurrentItem();
      if (var3 != null && var3.getItem() == Items.bowl && this.getGrowingAge() >= 0) {
         if (var3.stackSize == 1) {
            var1.inventory.setInventorySlotContents(var1.inventory.currentItem, new ItemStack(Items.mushroom_stew));
            return true;
         }

         if (var1.inventory.addItemStackToInventory(new ItemStack(Items.mushroom_stew)) && !var1.capabilities.isCreativeMode) {
            var1.inventory.decrStackSize(var1.inventory.currentItem, 1);
            return true;
         }
      }

      if (var3 != null && var3.getItem() == Items.shears && this.getGrowingAge() >= 0) {
         this.setDead();
         this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, this.posX, this.posY + (double)(this.height / 2.0F), this.posZ, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         if (!this.worldObj.isRemote) {
            EntityCow var4 = new EntityCow(this.worldObj);
            var4.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
            var4.setHealth(this.getHealth());
            var4.renderYawOffset = this.renderYawOffset;
            if (this.hasCustomName()) {
               var4.setCustomNameTag(this.getCustomNameTag());
            }

            this.worldObj.spawnEntityInWorld(var4);

            for(int var5 = 0; var5 < 5; ++var5) {
               this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.posX, this.posY + (double)this.height, this.posZ, new ItemStack(Blocks.red_mushroom)));
            }

            var3.damageItem(1, var1);
            this.playSound("mob.sheep.shear", 1.0F, 1.0F);
         }

         return true;
      } else {
         return super.interact(var1);
      }
   }

   public EntityMooshroom createChild(EntityAgeable var1) {
      return new EntityMooshroom(this.worldObj);
   }

   public EntityCow createChild2(EntityAgeable var1) {
      return this.createChild(var1);
   }

   public EntityAgeable createChild3(EntityAgeable var1) {
      return this.createChild(var1);
   }
}
