package net.minecraft.item;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemBoat extends Item {
   public ItemBoat() {
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabTransport);
   }

   public ItemStack onItemRightClick(ItemStack var1, World var2, EntityPlayer var3) {
      float var5 = 1.0F;
      float var6 = var3.prevRotationPitch + (var3.rotationPitch - var3.prevRotationPitch) * var5;
      float var7 = var3.prevRotationYaw + (var3.rotationYaw - var3.prevRotationYaw) * var5;
      double var8 = var3.prevPosX + (var3.posX - var3.prevPosX) * (double)var5;
      double var10 = var3.prevPosY + (var3.posY - var3.prevPosY) * (double)var5 + (double)var3.getEyeHeight();
      double var12 = var3.prevPosZ + (var3.posZ - var3.prevPosZ) * (double)var5;
      Vec3 var14 = new Vec3(var8, var10, var12);
      float var15 = MathHelper.cos(-var7 * ((float)Math.PI / 180F) - (float)Math.PI);
      float var16 = MathHelper.sin(-var7 * ((float)Math.PI / 180F) - (float)Math.PI);
      float var17 = -MathHelper.cos(-var6 * ((float)Math.PI / 180F));
      float var18 = MathHelper.sin(-var6 * ((float)Math.PI / 180F));
      float var19 = var16 * var17;
      float var20 = var15 * var17;
      double var21 = (double)5.0F;
      Vec3 var23 = var14.addVector((double)var19 * var21, (double)var18 * var21, (double)var20 * var21);
      MovingObjectPosition var24 = var2.rayTraceBlocks(var14, var23, true);
      if (var24 == null) {
         return var1;
      } else {
         Vec3 var25 = var3.getLook(var5);
         boolean var26 = false;
         float var27 = 1.0F;
         List var28 = var2.getEntitiesWithinAABBExcludingEntity(var3, var3.getEntityBoundingBox().addCoord(var25.xCoord * var21, var25.yCoord * var21, var25.zCoord * var21).p((double)var27, (double)var27, (double)var27));

         for(int var29 = 0; var29 < var28.size(); ++var29) {
            Entity var30 = (Entity)var28.get(var29);
            if (var30.canBeCollidedWith()) {
               float var31 = var30.getCollisionBorderSize();
               AxisAlignedBB var32 = var30.getEntityBoundingBox().p((double)var31, (double)var31, (double)var31);
               if (var32.g(var14)) {
                  var26 = true;
               }
            }
         }

         if (var26) {
            return var1;
         } else {
            if (var24.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
               BlockPos var33 = var24.getBlockPos();
               if (var2.getBlockState(var33).getBlock() == Blocks.snow_layer) {
                  var33 = var33.down();
               }

               EntityBoat var34 = new EntityBoat(var2, (double)((float)var33.getX() + 0.5F), (double)((float)var33.getY() + 1.0F), (double)((float)var33.getZ() + 0.5F));
               var34.rotationYaw = (float)(((MathHelper.floorDouble((double)(var3.rotationYaw * 4.0F / 360.0F) + (double)0.5F) & 3) - 1) * 90);
               if (!var2.getCollidingBoundingBoxes(var34, var34.getEntityBoundingBox().p(-0.1, -0.1, -0.1)).isEmpty()) {
                  return var1;
               }

               if (!var2.isRemote) {
                  var2.spawnEntityInWorld(var34);
               }

               if (!var3.capabilities.isCreativeMode) {
                  --var1.stackSize;
               }

               var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
            }

            return var1;
         }
      }
   }
}
