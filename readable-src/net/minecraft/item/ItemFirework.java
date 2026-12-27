package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemFirework extends Item {
   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      if (!var3.isRemote) {
         EntityFireworkRocket var9 = new EntityFireworkRocket(var3, (double)((float)var4.getX() + var6), (double)((float)var4.getY() + var7), (double)((float)var4.getZ() + var8), var1);
         var3.spawnEntityInWorld(var9);
         if (!var2.capabilities.isCreativeMode) {
            --var1.stackSize;
         }

         return true;
      } else {
         return false;
      }
   }

   public void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4) {
      if (var1.hasTagCompound()) {
         NBTTagCompound var6 = var1.getTagCompound().getCompoundTag("Fireworks");
         if (var6 != null) {
            if (var6.hasKey("Flight", 99)) {
               String var10001 = StatCollector.translateToLocal("item.fireworks.flight");
               var3.add(var10001 + " " + var6.getByte("Flight"));
            }

            NBTTagList var7 = var6.getTagList("Explosions", 10);
            if (var7 != null && var7.tagCount() > 0) {
               for(int var8 = 0; var8 < var7.tagCount(); ++var8) {
                  NBTTagCompound var9 = var7.getCompoundTagAt(var8);
                  ArrayList var10 = Lists.newArrayList();
                  ItemFireworkCharge.addExplosionInfo(var9, var10);
                  if (var10.size() > 0) {
                     for(int var11 = 1; var11 < var10.size(); ++var11) {
                        var10.set(var11, "  " + (String)var10.get(var11));
                     }

                     var3.addAll(var10);
                  }
               }
            }
         }
      }

   }
}
