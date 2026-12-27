package net.minecraft.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSavedData;

public class VillageCollection extends WorldSavedData {
   public World worldObj;
   public final List villagerPositionsList = Lists.newArrayList();
   public final List newDoors = Lists.newArrayList();
   public final List villageList = Lists.newArrayList();
   public int tickCounter;

   public VillageCollection(String var1) {
      super(var1);
   }

   public VillageCollection(World var1) {
      super(fileNameForProvider(var1.provider));
      this.worldObj = var1;
      this.markDirty();
   }

   public void setWorldsForAll(World var1) {
      this.worldObj = var1;

      for(Village var4 : client.util.DecompilerRuntime.<Village>asIterable(this.villageList)) {
         var4.setWorld(var1);
      }

   }

   public void addToVillagerPositionList(BlockPos var1) {
      if (this.villagerPositionsList.size() <= 64 && !this.positionInList(var1)) {
         this.villagerPositionsList.add(var1);
      }

   }

   public void tick() {
      ++this.tickCounter;

      for(Village var3 : client.util.DecompilerRuntime.<Village>asIterable(this.villageList)) {
         var3.tick(this.tickCounter);
      }

      this.removeAnnihilatedVillages();
      this.dropOldestVillagerPosition();
      this.addNewDoorsToVillageOrCreateVillage();
      if (this.tickCounter % 400 == 0) {
         this.markDirty();
      }

   }

   public void removeAnnihilatedVillages() {
      Iterator var2 = this.villageList.iterator();

      while(var2.hasNext()) {
         Village var3 = (Village)var2.next();
         if (var3.isAnnihilated()) {
            var2.remove();
            this.markDirty();
         }
      }

   }

   public List getVillageList() {
      return this.villageList;
   }

   public Village getNearestVillage(BlockPos var1, int var2) {
      Village var4 = null;
      double var5 = (double)Float.MAX_VALUE;

      for(Village var8 : client.util.DecompilerRuntime.<Village>asIterable(this.villageList)) {
         double var9 = var8.getCenter().distanceSq(var1);
         if (var9 < var5) {
            float var11 = (float)(var2 + var8.getVillageRadius());
            if (var9 <= (double)(var11 * var11)) {
               var4 = var8;
               var5 = var9;
            }
         }
      }

      return var4;
   }

   public void dropOldestVillagerPosition() {
      if (!this.villagerPositionsList.isEmpty()) {
         this.addDoorsAround((BlockPos)this.villagerPositionsList.remove(0));
      }

   }

   public void addNewDoorsToVillageOrCreateVillage() {
      for(int var2 = 0; var2 < this.newDoors.size(); ++var2) {
         VillageDoorInfo var3 = (VillageDoorInfo)this.newDoors.get(var2);
         Village var4 = this.getNearestVillage(var3.getDoorBlockPos(), 32);
         if (var4 == null) {
            var4 = new Village(this.worldObj);
            this.villageList.add(var4);
            this.markDirty();
         }

         var4.addVillageDoorInfo(var3);
      }

      this.newDoors.clear();
   }

   public void addDoorsAround(BlockPos var1) {
      byte var3 = 16;
      byte var4 = 4;
      byte var5 = 16;

      for(int var6 = -var3; var6 < var3; ++var6) {
         for(int var7 = -var4; var7 < var4; ++var7) {
            for(int var8 = -var5; var8 < var5; ++var8) {
               BlockPos var9 = var1.add(var6, var7, var8);
               if (this.isWoodDoor(var9)) {
                  VillageDoorInfo var10 = this.checkDoorExistence(var9);
                  if (var10 == null) {
                     this.addToNewDoorsList(var9);
                  } else {
                     var10.y(this.tickCounter);
                  }
               }
            }
         }
      }

   }

   public VillageDoorInfo checkDoorExistence(BlockPos var1) {
      for(VillageDoorInfo var4 : client.util.DecompilerRuntime.<VillageDoorInfo>asIterable(this.newDoors)) {
         if (var4.getDoorBlockPos().getX() == var1.getX() && var4.getDoorBlockPos().getZ() == var1.getZ() && Math.abs(var4.getDoorBlockPos().getY() - var1.getY()) <= 1) {
            return var4;
         }
      }

      for(Village var7 : client.util.DecompilerRuntime.<Village>asIterable(this.villageList)) {
         VillageDoorInfo var5 = var7.getExistedDoor(var1);
         if (var5 != null) {
            return var5;
         }
      }

      return null;
   }

   public void addToNewDoorsList(BlockPos var1) {
      EnumFacing var2 = BlockDoor.getFacing(this.worldObj, var1);
      EnumFacing var3 = var2.getOpposite();
      int var4 = this.countBlocksCanSeeSky(var1, var2, 5);
      int var5 = this.countBlocksCanSeeSky(var1, var3, var4 + 1);
      if (var4 != var5) {
         this.newDoors.add(new VillageDoorInfo(var1, var4 < var5 ? var2 : var3, this.tickCounter));
      }

   }

   public int countBlocksCanSeeSky(BlockPos var1, EnumFacing var2, int var3) {
      int var5 = 0;

      for(int var6 = 1; var6 <= 5; ++var6) {
         if (this.worldObj.canSeeSky(var1.offset(var2, var6))) {
            ++var5;
            if (var5 >= var3) {
               return var5;
            }
         }
      }

      return var5;
   }

   public boolean positionInList(BlockPos var1) {
      for(BlockPos var4 : client.util.DecompilerRuntime.<BlockPos>asIterable(this.villagerPositionsList)) {
         if (var4.equals(var1)) {
            return true;
         }
      }

      return false;
   }

   public boolean isWoodDoor(BlockPos var1) {
      Block var2 = this.worldObj.getBlockState(var1).getBlock();
      return var2 instanceof BlockDoor ? var2.getMaterial() == Material.wood : false;
   }

   public void readFromNBT(NBTTagCompound var1) {
      this.tickCounter = var1.getInteger("Tick");
      NBTTagList var3 = var1.getTagList("Villages", 10);

      for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
         NBTTagCompound var5 = var3.getCompoundTagAt(var4);
         Village var6 = new Village();
         var6.readVillageDataFromNBT(var5);
         this.villageList.add(var6);
      }

   }

   public void writeToNBT(NBTTagCompound var1) {
      var1.setInteger("Tick", this.tickCounter);
      NBTTagList var3 = new NBTTagList();

      for(Village var5 : client.util.DecompilerRuntime.<Village>asIterable(this.villageList)) {
         NBTTagCompound var6 = new NBTTagCompound();
         var5.writeVillageDataToNBT(var6);
         var3.appendTag(var6);
      }

      var1.setTag("Villages", var3);
   }

   public static String fileNameForProvider(WorldProvider var0) {
      return "villages" + var0.getInternalNameSuffix();
   }
}
