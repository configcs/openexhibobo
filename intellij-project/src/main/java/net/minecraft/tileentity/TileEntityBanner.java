package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;

public class TileEntityBanner extends TileEntity {
   public int baseColor;
   public NBTTagList patterns;
   public boolean c;
   public List patternList;
   public List colorList;
   public String patternResourceLocation;

   public void setItemValues(ItemStack var1) {
      this.patterns = null;
      if (var1.hasTagCompound() && var1.getTagCompound().hasKey("BlockEntityTag", 10)) {
         NBTTagCompound var3 = var1.getTagCompound().getCompoundTag("BlockEntityTag");
         if (var3.hasKey("Patterns")) {
            this.patterns = (NBTTagList)var3.getTagList("Patterns", 10).copy();
         }

         if (var3.hasKey("Base", 99)) {
            this.baseColor = var3.getInteger("Base");
         }

         this.baseColor = var1.getMetadata() & 15;
      }

      this.baseColor = var1.getMetadata() & 15;
      this.patternList = null;
      this.colorList = null;
      this.patternResourceLocation = "";
      this.c = true;
   }

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      setBaseColorAndPatterns(var1, this.baseColor, this.patterns);
   }

   public static void setBaseColorAndPatterns(NBTTagCompound var0, int var1, NBTTagList var2) {
      var0.setInteger("Base", var1);
      if (var2 != null) {
         var0.setTag("Patterns", var2);
      }

   }

   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      this.baseColor = var1.getInteger("Base");
      this.patterns = var1.getTagList("Patterns", 10);
      this.patternList = null;
      this.colorList = null;
      this.patternResourceLocation = null;
      this.c = true;
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound var1 = new NBTTagCompound();
      this.writeToNBT(var1);
      return new S35PacketUpdateTileEntity(this.pos, 6, var1);
   }

   public int getBaseColor() {
      return this.baseColor;
   }

   public static int getBaseColor(ItemStack var0) {
      NBTTagCompound var1 = var0.getSubCompound("BlockEntityTag", false);
      return var1 != null && var1.hasKey("Base") ? var1.getInteger("Base") : var0.getMetadata();
   }

   public static int getPatterns(ItemStack var0) {
      NBTTagCompound var1 = var0.getSubCompound("BlockEntityTag", false);
      return var1 != null && var1.hasKey("Patterns") ? var1.getTagList("Patterns", 10).tagCount() : 0;
   }

   public List getPatternList() {
      this.initializeBannerData();
      return this.patternList;
   }

   public NBTTagList getPatterns() {
      return this.patterns;
   }

   public List getColorList() {
      this.initializeBannerData();
      return this.colorList;
   }

   public String getPatternResourceLocation() {
      this.initializeBannerData();
      return this.patternResourceLocation;
   }

   public void initializeBannerData() {
      if (this.patternList == null || this.colorList == null || this.patternResourceLocation == null) {
         if (!this.c) {
            this.patternResourceLocation = "";
         }

         this.patternList = Lists.newArrayList();
         this.colorList = Lists.newArrayList();
         this.patternList.add(TileEntityBanner$EnumBannerPattern.BASE);
         this.colorList.add(EnumDyeColor.byDyeDamage(this.baseColor));
         this.patternResourceLocation = "b" + this.baseColor;
         if (this.patterns != null) {
            int var2 = 0;
            if (var2 < this.patterns.tagCount()) {
               NBTTagCompound var3 = this.patterns.getCompoundTagAt(var2);
               TileEntityBanner$EnumBannerPattern var4 = TileEntityBanner$EnumBannerPattern.getPatternByID(var3.getString("Pattern"));
               if (var4 != null) {
                  this.patternList.add(var4);
                  int var5 = var3.getInteger("Color");
                  this.colorList.add(EnumDyeColor.byDyeDamage(var5));
                  String var10001 = this.patternResourceLocation;
                  this.patternResourceLocation = var10001 + var4.getPatternID() + var5;
               }

               ++var2;
            }
         }
      }

   }

   public static void removeBannerData(ItemStack var0) {
      NBTTagCompound var1 = var0.getSubCompound("BlockEntityTag", false);
      if (var1 != null && var1.hasKey("Patterns", 9)) {
         NBTTagList var2 = var1.getTagList("Patterns", 10);
         if (var2.tagCount() > 0) {
            var2.removeTag(var2.tagCount() - 1);
            if (var2.hasNoTags()) {
               var0.getTagCompound().removeTag("BlockEntityTag");
               if (var0.getTagCompound().hasNoTags()) {
                  var0.setTagCompound((NBTTagCompound)null);
               }
            }
         }
      }

   }
}
