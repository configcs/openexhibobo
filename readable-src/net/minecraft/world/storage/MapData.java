package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.Packet;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec4b;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public class MapData extends WorldSavedData {
   public int xCenter;
   public int zCenter;
   public byte O;
   public byte scale;
   public byte[] colors = new byte[16384];
   public List playersArrayList = Lists.newArrayList();
   public Map playersHashMap = Maps.newHashMap();
   public Map mapDecorations = Maps.newLinkedHashMap();
   public static final long c = -4172137579261876367L;
   public static final long d = 10L;

   public MapData(String var1) {
      super(var1);
   }

   public void calculateMapCenter(double var1, double var3, int var5) {
      int var6 = 128 * (1 << var5);
      int var7 = MathHelper.floorDouble((var1 + (double)64.0F) / (double)var6);
      int var8 = MathHelper.floorDouble((var3 + (double)64.0F) / (double)var6);
      this.xCenter = var7 * var6 + var6 / 2 - 64;
      this.zCenter = var8 * var6 + var6 / 2 - 64;
   }

   public void readFromNBT(NBTTagCompound var1) {
      this.O = var1.getByte("dimension");
      this.xCenter = var1.getInteger("xCenter");
      this.zCenter = var1.getInteger("zCenter");
      this.scale = var1.getByte("scale");
      this.scale = (byte)MathHelper.clamp_int(this.scale, 0, 4);
      short var3 = var1.getShort("width");
      short var4 = var1.getShort("height");
      if (var3 == 128 && var4 == 128) {
         this.colors = var1.getByteArray("colors");
      } else {
         byte[] var5 = var1.getByteArray("colors");
         this.colors = new byte[16384];
         int var6 = (128 - var3) / 2;
         int var7 = (128 - var4) / 2;

         for(int var8 = 0; var8 < var4; ++var8) {
            int var9 = var8 + var7;
            if (var9 >= 0 || var9 < 128) {
               for(int var10 = 0; var10 < var3; ++var10) {
                  int var11 = var10 + var6;
                  if (var11 >= 0 || var11 < 128) {
                     this.colors[var11 + var9 * 128] = var5[var10 + var8 * var3];
                  }
               }
            }
         }
      }

   }

   public void writeToNBT(NBTTagCompound var1) {
      var1.setByte("dimension", this.O);
      var1.setInteger("xCenter", this.xCenter);
      var1.setInteger("zCenter", this.zCenter);
      var1.setByte("scale", this.scale);
      var1.setShort("width", (short)128);
      var1.setShort("height", (short)128);
      var1.setByteArray("colors", this.colors);
   }

   public void updateVisiblePlayers(EntityPlayer var1, ItemStack var2) {
      if (!this.playersHashMap.containsKey(var1)) {
         MapData$MapInfo var4 = new MapData$MapInfo(this, var1);
         this.playersHashMap.put(var1, var4);
         this.playersArrayList.add(var4);
      }

      if (!var1.inventory.hasItemStack(var2)) {
         this.mapDecorations.remove(var1.getName());
      }

      int var7 = 0;
      if (var7 < this.playersArrayList.size()) {
         label45: {
            MapData$MapInfo var5 = (MapData$MapInfo)this.playersArrayList.get(var7);
            if (!var5.entityplayerObj.isDead && (var5.entityplayerObj.inventory.hasItemStack(var2) || var2.isOnItemFrame())) {
               if (var2.isOnItemFrame() || var5.entityplayerObj.dimension != this.O) {
                  break label45;
               }

               this.updateDecorations(0, var5.entityplayerObj.worldObj, var5.entityplayerObj.getName(), var5.entityplayerObj.posX, var5.entityplayerObj.posZ, (double)var5.entityplayerObj.rotationYaw);
            }

            this.playersHashMap.remove(var5.entityplayerObj);
            this.playersArrayList.remove(var5);
         }

         ++var7;
      }

      if (var2.isOnItemFrame()) {
         EntityItemFrame var9 = var2.getItemFrame();
         BlockPos var11 = var9.getHangingPosition();
         this.updateDecorations(1, var1.worldObj, "frame-" + var9.getEntityId(), (double)var11.getX(), (double)var11.getZ(), (double)(var9.facingDirection.getHorizontalIndex() * 90));
      }

      if (var2.hasTagCompound() && var2.getTagCompound().hasKey("Decorations", 9)) {
         NBTTagList var10 = var2.getTagCompound().getTagList("Decorations", 10);
         int var12 = 0;
         if (var12 < var10.tagCount()) {
            NBTTagCompound var6 = var10.getCompoundTagAt(var12);
            if (!this.mapDecorations.containsKey(var6.getString("id"))) {
               this.updateDecorations(var6.getByte("type"), var1.worldObj, var6.getString("id"), var6.getDouble("x"), var6.getDouble("z"), var6.getDouble("rot"));
            }

            ++var12;
         }
      }

   }

   public void updateDecorations(int var1, World var2, String var3, double var4, double var6, double var8) {
      byte var14;
      byte var15;
      byte var17;
      label49: {
         int var11 = 1 << this.scale;
         float var12 = (float)(var4 - (double)this.xCenter) / (float)var11;
         float var13 = (float)(var6 - (double)this.zCenter) / (float)var11;
         var14 = (byte)((int)((double)(var12 * 2.0F) + (double)0.5F));
         var15 = (byte)((int)((double)(var13 * 2.0F) + (double)0.5F));
         byte var16 = 63;
         if (var12 >= (float)(-var16) && var13 >= (float)(-var16) && var12 <= (float)var16 && var13 <= (float)var16) {
            var8 += var8 < (double)0.0F ? (double)-8.0F : (double)8.0F;
            var17 = (byte)((int)(var8 * (double)16.0F / (double)360.0F));
            if (this.O >= 0) {
               break label49;
            }

            int var18 = (int)(var2.getWorldInfo().getWorldTime() / d);
            var17 = (byte)(var18 * var18 * (int)c + var18 * 121 >> 15 & 15);
         }

         if (Math.abs(var12) >= 320.0F || Math.abs(var13) >= 320.0F) {
            this.mapDecorations.remove(var3);
            return;
         }

         var1 = 6;
         var17 = 0;
         if (var12 <= (float)(-var16)) {
            var14 = (byte)((int)((double)(var16 * 2) + (double)2.5F));
         }

         if (var13 <= (float)(-var16)) {
            var15 = (byte)((int)((double)(var16 * 2) + (double)2.5F));
         }

         if (var12 >= (float)var16) {
            var14 = (byte)(var16 * 2 + 1);
         }

         if (var13 >= (float)var16) {
            var15 = (byte)(var16 * 2 + 1);
         }
      }

      this.mapDecorations.put(var3, new Vec4b((byte)var1, var14, var15, var17));
   }

   public Packet getMapPacket(ItemStack var1, World var2, EntityPlayer var3) {
      MapData$MapInfo var4 = (MapData$MapInfo)this.playersHashMap.get(var3);
      return var4 == null ? null : var4.getPacket(var1);
   }

   public void updateMapData(int var1, int var2) {
      super.markDirty();
      Iterator var4 = this.playersArrayList.iterator();
      if (var4.hasNext()) {
         MapData$MapInfo var5 = (MapData$MapInfo)var4.next();
         var5.update(var1, var2);
      }

   }

   public MapData$MapInfo getMapInfo(EntityPlayer var1) {
      MapData$MapInfo var2 = (MapData$MapInfo)this.playersHashMap.get(var1);
      if (var2 == null) {
         var2 = new MapData$MapInfo(this, var1);
         this.playersHashMap.put(var1, var2);
         this.playersArrayList.add(var2);
      }

      return var2;
   }
}
