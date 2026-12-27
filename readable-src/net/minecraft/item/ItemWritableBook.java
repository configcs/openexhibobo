package net.minecraft.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class ItemWritableBook extends Item {
   public ItemWritableBook() {
      this.setMaxStackSize(1);
   }

   public ItemStack onItemRightClick(ItemStack var1, World var2, EntityPlayer var3) {
      var3.displayGUIBook(var1);
      var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
      return var1;
   }

   public static boolean isNBTValid(NBTTagCompound var0) {
      if (var0 == null) {
         return false;
      } else if (!var0.hasKey("pages", 9)) {
         return false;
      } else {
         NBTTagList var2 = var0.getTagList("pages", 8);

         for(int var3 = 0; var3 < var2.tagCount(); ++var3) {
            String var4 = var2.getStringTagAt(var3);
            if (var4 == null) {
               return false;
            }

            if (var4.length() > 32767) {
               return false;
            }
         }

         return true;
      }
   }
}
