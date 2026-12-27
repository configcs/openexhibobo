package net.minecraft.item;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentProcessor;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent$Serializer;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;

public class ItemEditableBook extends Item {
   public ItemEditableBook() {
      this.setMaxStackSize(1);
   }

   public static boolean validBookTagContents(NBTTagCompound var0) {
      if (!ItemWritableBook.isNBTValid(var0)) {
         return false;
      } else if (!var0.hasKey("title", 8)) {
         return false;
      } else {
         String var1 = var0.getString("title");
         return var1 != null && var1.length() <= 32 ? var0.hasKey("author", 8) : false;
      }
   }

   public static int getGeneration(ItemStack var0) {
      return var0.getTagCompound().getInteger("generation");
   }

   public String getItemStackDisplayName(ItemStack var1) {
      if (var1.hasTagCompound()) {
         NBTTagCompound var2 = var1.getTagCompound();
         String var3 = var2.getString("title");
         if (!StringUtils.isNullOrEmpty(var3)) {
            return var3;
         }
      }

      return super.getItemStackDisplayName(var1);
   }

   public void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4) {
      if (var1.hasTagCompound()) {
         NBTTagCompound var5 = var1.getTagCompound();
         String var6 = var5.getString("author");
         if (!StringUtils.isNullOrEmpty(var6)) {
            String var10001 = String.valueOf(EnumChatFormatting.GRAY);
            var3.add(var10001 + StatCollector.translateToLocalFormatted("book.byAuthor", new Object[]{var6}));
         }

         String var7 = String.valueOf(EnumChatFormatting.GRAY);
         var3.add(var7 + StatCollector.translateToLocal("book.generation." + var5.getInteger("generation")));
      }

   }

   public ItemStack onItemRightClick(ItemStack var1, World var2, EntityPlayer var3) {
      if (!var2.isRemote) {
         this.resolveContents(var1, var3);
      }

      var3.displayGUIBook(var1);
      var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
      return var1;
   }

   public void resolveContents(ItemStack var1, EntityPlayer var2) {
      if (var1 != null && var1.getTagCompound() != null) {
         NBTTagCompound var4 = var1.getTagCompound();
         if (!var4.getBoolean("resolved")) {
            var4.setBoolean("resolved", true);
            if (validBookTagContents(var4)) {
               NBTTagList var5 = var4.getTagList("pages", 8);

               for(int var6 = 0; var6 < var5.tagCount(); ++var6) {
                  String var7 = var5.getStringTagAt(var6);

                  Object var8;
                  try {
                     IChatComponent var12 = IChatComponent$Serializer.jsonToComponent(var7);
                     var8 = ChatComponentProcessor.processComponent(var2, var12, var2);
                  } catch (Exception var10) {
                     var8 = new ChatComponentText(var7);
                  }

                  var5.set(var6, new NBTTagString(IChatComponent$Serializer.componentToJson((IChatComponent)var8)));
               }

               var4.setTag("pages", var5);
               if (var2 instanceof EntityPlayerMP && var2.getCurrentEquippedItem() == var1) {
                  Slot var11 = var2.openContainer.getSlotFromInventory(var2.inventory, var2.inventory.currentItem);
                  ((EntityPlayerMP)var2).playerNetServerHandler.sendPacket(new S2FPacketSetSlot(0, var11.slotNumber, var1));
               }
            }
         }
      }

   }

   public boolean hasEffect(ItemStack var1) {
      return true;
   }
}
