package net.minecraft.inventory;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class InventoryHelper {
   public static final Random RANDOM = new Random();

   public static void dropInventoryItems(World var0, BlockPos var1, IInventory var2) {
      dropInventoryItems(var0, (double)var1.getX(), (double)var1.getY(), (double)var1.getZ(), var2);
   }

   public static void dropInventoryItems(World var0, Entity var1, IInventory var2) {
      dropInventoryItems(var0, var1.posX, var1.posY, var1.posZ, var2);
   }

   public static void dropInventoryItems(World var0, double var1, double var3, double var5, IInventory var7) {
      for(int var9 = 0; var9 < var7.getSizeInventory(); ++var9) {
         ItemStack var10 = var7.getStackInSlot(var9);
         if (var10 != null) {
            spawnItemStack(var0, var1, var3, var5, var10);
         }
      }

   }

   public static void spawnItemStack(World var0, double var1, double var3, double var5, ItemStack var7) {
      float var9 = RANDOM.nextFloat() * 0.8F + 0.1F;
      float var10 = RANDOM.nextFloat() * 0.8F + 0.1F;
      float var11 = RANDOM.nextFloat() * 0.8F + 0.1F;

      while(var7.stackSize > 0) {
         int var12 = RANDOM.nextInt(21) + 10;
         if (var12 > var7.stackSize) {
            var12 = var7.stackSize;
         }

         var7.stackSize -= var12;
         EntityItem var13 = new EntityItem(var0, var1 + (double)var9, var3 + (double)var10, var5 + (double)var11, new ItemStack(var7.getItem(), var12, var7.getMetadata()));
         if (var7.hasTagCompound()) {
            var13.getEntityItem().setTagCompound((NBTTagCompound)var7.getTagCompound().copy());
         }

         float var14 = 0.05F;
         var13.motionX = RANDOM.nextGaussian() * (double)var14;
         var13.motionY = RANDOM.nextGaussian() * (double)var14 + (double)0.2F;
         var13.motionZ = RANDOM.nextGaussian() * (double)var14;
         var0.spawnEntityInWorld(var13);
      }

   }
}
