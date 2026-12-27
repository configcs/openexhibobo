package net.minecraft.entity.item;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class EntityPainting extends EntityHanging {
   public EntityPainting$EnumArt art;

   public EntityPainting(World var1) {
      super(var1);
   }

   public EntityPainting(World var1, BlockPos var2, EnumFacing var3) {
      super(var1, var2);
      ArrayList var5 = Lists.newArrayList();
      EntityPainting$EnumArt[] var6 = EntityPainting$EnumArt.values();
      int var7 = var6.length;
      int var8 = 0;
      if (var8 < var7) {
         EntityPainting$EnumArt var9 = var6[var8];
         this.art = var9;
         this.updateFacingWithBoundingBox(var3);
         if (this.onValidSurface()) {
            var5.add(var9);
         }

         ++var8;
      }

      if (!var5.isEmpty()) {
         this.art = (EntityPainting$EnumArt)var5.get(this.rand.nextInt(var5.size()));
      }

      this.updateFacingWithBoundingBox(var3);
   }

   public EntityPainting(World var1, BlockPos var2, EnumFacing var3, String var4) {
      this(var1, var2, var3);

      for(EntityPainting$EnumArt var9 : EntityPainting$EnumArt.values()) {
         if (var9.title.equals(var4)) {
            this.art = var9;
            break;
         }
      }

      this.updateFacingWithBoundingBox(var3);
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      var1.setString("Motive", this.art.title);
      super.writeEntityToNBT(var1);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      String var3 = var1.getString("Motive");

      for(EntityPainting$EnumArt var7 : EntityPainting$EnumArt.values()) {
         if (var7.title.equals(var3)) {
            this.art = var7;
         }
      }

      if (this.art == null) {
         this.art = EntityPainting$EnumArt.KEBAB;
      }

      super.readEntityFromNBT(var1);
   }

   public int B() {
      return this.art.sizeX;
   }

   public int X() {
      return this.art.sizeY;
   }

   public void onBroken(Entity var1) {
      if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
         if (var1 instanceof EntityPlayer) {
            EntityPlayer var2 = (EntityPlayer)var1;
            if (var2.capabilities.isCreativeMode) {
               return;
            }
         }

         this.entityDropItem(new ItemStack(Items.painting), 0.0F);
      }

   }

   public void setLocationAndAngles(double var1, double var3, double var5, float var7, float var8) {
      BlockPos var9 = this.hangingPosition.add(var1 - this.posX, var3 - this.posY, var5 - this.posZ);
      this.setPosition((double)var9.getX(), (double)var9.getY(), (double)var9.getZ());
   }

   public void setPositionAndRotation2(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
      BlockPos var11 = this.hangingPosition.add(var1 - this.posX, var3 - this.posY, var5 - this.posZ);
      this.setPosition((double)var11.getX(), (double)var11.getY(), (double)var11.getZ());
   }
}
