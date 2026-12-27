package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityGiantZombie extends EntityMob {
   public EntityGiantZombie(World var1) {
      super(var1);
      this.setSize(this.width * 6.0F, this.height * 6.0F);
   }

   public float getEyeHeight() {
      return 10.440001F;
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)100.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.5F);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)50.0F);
   }

   public float getBlockPathWeight(BlockPos var1) {
      return this.worldObj.getLightBrightness(var1) - 0.5F;
   }
}
