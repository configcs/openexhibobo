package net.minecraft.village;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class Village {
   public World worldObj;
   public final List villageDoorInfoList = Lists.newArrayList();
   public BlockPos centerHelper;
   public BlockPos center;
   public int villageRadius;
   public int lastAddDoorTimestamp;
   public int tickCounter;
   public int numVillagers;
   public int noBreedTicks;
   public TreeMap playerReputation;
   public List villageAgressors;
   public int numIronGolems;

   public Village() {
      this.centerHelper = BlockPos.ORIGIN;
      this.center = BlockPos.ORIGIN;
      this.playerReputation = new TreeMap();
      this.villageAgressors = Lists.newArrayList();
   }

   public Village(World var1) {
      this.centerHelper = BlockPos.ORIGIN;
      this.center = BlockPos.ORIGIN;
      this.playerReputation = new TreeMap();
      this.villageAgressors = Lists.newArrayList();
      this.worldObj = var1;
   }

   public void setWorld(World var1) {
      this.worldObj = var1;
   }

   public void tick(int var1) {
      this.tickCounter = var1;
      this.removeDeadAndOutOfRangeDoors();
      this.removeDeadAndOldAgressors();
      if (var1 % 20 == 0) {
         this.updateNumVillagers();
      }

      if (var1 % 30 == 0) {
         this.updateNumIronGolems();
      }

      int var2 = this.numVillagers / 10;
      if (this.numIronGolems < var2 && this.villageDoorInfoList.size() > 20 && this.worldObj.rand.nextInt(7000) == 0) {
         Vec3 var3 = this.J(this.center, 2, 4, 2);
         if (var3 != null) {
            EntityIronGolem var4 = new EntityIronGolem(this.worldObj);
            var4.setPosition(var3.xCoord, var3.yCoord, var3.zCoord);
            this.worldObj.spawnEntityInWorld(var4);
            ++this.numIronGolems;
         }
      }

   }

   public Vec3 J(BlockPos var1, int var2, int var3, int var4) {
      for(int var6 = 0; var6 < 10; ++var6) {
         BlockPos var7 = var1.add(this.worldObj.rand.nextInt(16) - 8, this.worldObj.rand.nextInt(6) - 3, this.worldObj.rand.nextInt(16) - 8);
         if (this.z(var7) && this.H(new BlockPos(var2, var3, var4), var7)) {
            return new Vec3((double)var7.getX(), (double)var7.getY(), (double)var7.getZ());
         }
      }

      return null;
   }

   public boolean H(BlockPos var1, BlockPos var2) {
      if (!World.P(this.worldObj, var2.down())) {
         return false;
      } else {
         int var4 = var2.getX() - var1.getX() / 2;
         int var5 = var2.getZ() - var1.getZ() / 2;

         for(int var6 = var4; var6 < var4 + var1.getX(); ++var6) {
            for(int var7 = var2.getY(); var7 < var2.getY() + var1.getY(); ++var7) {
               for(int var8 = var5; var8 < var5 + var1.getZ(); ++var8) {
                  if (this.worldObj.getBlockState(new BlockPos(var6, var7, var8)).getBlock().isNormalCube()) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   public void updateNumIronGolems() {
      List var1 = this.worldObj.getEntitiesWithinAABB(EntityIronGolem.class, new AxisAlignedBB((double)(this.center.getX() - this.villageRadius), (double)(this.center.getY() - 4), (double)(this.center.getZ() - this.villageRadius), (double)(this.center.getX() + this.villageRadius), (double)(this.center.getY() + 4), (double)(this.center.getZ() + this.villageRadius)));
      this.numIronGolems = var1.size();
   }

   public void updateNumVillagers() {
      List var1 = this.worldObj.getEntitiesWithinAABB(EntityVillager.class, new AxisAlignedBB((double)(this.center.getX() - this.villageRadius), (double)(this.center.getY() - 4), (double)(this.center.getZ() - this.villageRadius), (double)(this.center.getX() + this.villageRadius), (double)(this.center.getY() + 4), (double)(this.center.getZ() + this.villageRadius)));
      this.numVillagers = var1.size();
      if (this.numVillagers == 0) {
         this.playerReputation.clear();
      }

   }

   public BlockPos getCenter() {
      return this.center;
   }

   public int getVillageRadius() {
      return this.villageRadius;
   }

   public int getNumVillageDoors() {
      return this.villageDoorInfoList.size();
   }

   public int getTicksSinceLastDoorAdding() {
      return this.tickCounter - this.lastAddDoorTimestamp;
   }

   public int getNumVillagers() {
      return this.numVillagers;
   }

   public boolean z(BlockPos var1) {
      return this.center.distanceSq(var1) < (double)(this.villageRadius * this.villageRadius);
   }

   public List getVillageDoorInfoList() {
      return this.villageDoorInfoList;
   }

   public VillageDoorInfo getNearestDoor(BlockPos var1) {
      VillageDoorInfo var3 = null;
      int var4 = Integer.MAX_VALUE;

      for(VillageDoorInfo var6 : client.util.DecompilerRuntime.<VillageDoorInfo>asIterable(this.villageDoorInfoList)) {
         int var7 = var6.getDistanceToDoorBlockSq(var1);
         if (var7 < var4) {
            var3 = var6;
            var4 = var7;
         }
      }

      return var3;
   }

   public VillageDoorInfo getDoorInfo(BlockPos var1) {
      VillageDoorInfo var3 = null;
      int var4 = Integer.MAX_VALUE;

      for(VillageDoorInfo var6 : client.util.DecompilerRuntime.<VillageDoorInfo>asIterable(this.villageDoorInfoList)) {
         int var7 = var6.getDistanceToDoorBlockSq(var1);
         if (var7 > 256) {
            var7 *= 1000;
         } else {
            var7 = var6.getDoorOpeningRestrictionCounter();
         }

         if (var7 < var4) {
            var3 = var6;
            var4 = var7;
         }
      }

      return var3;
   }

   public VillageDoorInfo getExistedDoor(BlockPos var1) {
      if (this.center.distanceSq(var1) > (double)(this.villageRadius * this.villageRadius)) {
         return null;
      } else {
         for(VillageDoorInfo var4 : client.util.DecompilerRuntime.<VillageDoorInfo>asIterable(this.villageDoorInfoList)) {
            if (var4.getDoorBlockPos().getX() == var1.getX() && var4.getDoorBlockPos().getZ() == var1.getZ() && Math.abs(var4.getDoorBlockPos().getY() - var1.getY()) <= 1) {
               return var4;
            }
         }

         return null;
      }
   }

   public void addVillageDoorInfo(VillageDoorInfo var1) {
      this.villageDoorInfoList.add(var1);
      this.centerHelper = this.centerHelper.add(var1.getDoorBlockPos());
      this.updateVillageRadiusAndCenter();
      this.lastAddDoorTimestamp = var1.getInsidePosY();
   }

   public boolean isAnnihilated() {
      return this.villageDoorInfoList.isEmpty();
   }

   public void addOrRenewAgressor(EntityLivingBase var1) {
      for(Village$VillageAggressor var4 : client.util.DecompilerRuntime.<Village$VillageAggressor>asIterable(this.villageAgressors)) {
         if (var4.agressor == var1) {
            var4.agressionTime = this.tickCounter;
            return;
         }
      }

      this.villageAgressors.add(new Village$VillageAggressor(this, var1, this.tickCounter));
   }

   public EntityLivingBase findNearestVillageAggressor(EntityLivingBase var1) {
      double var3 = Double.MAX_VALUE;
      Village$VillageAggressor var5 = null;

      for(int var6 = 0; var6 < this.villageAgressors.size(); ++var6) {
         Village$VillageAggressor var7 = (Village$VillageAggressor)this.villageAgressors.get(var6);
         double var8 = var7.agressor.getDistanceSqToEntity(var1);
         if (var8 <= var3) {
            var5 = var7;
            var3 = var8;
         }
      }

      return var5 != null ? var5.agressor : null;
   }

   public EntityPlayer getNearestTargetPlayer(EntityLivingBase var1) {
      double var3 = Double.MAX_VALUE;
      EntityPlayer var5 = null;

      for(String var7 : client.util.DecompilerRuntime.<String>asIterable(this.playerReputation.keySet())) {
         if (this.isPlayerReputationTooLow(var7)) {
            EntityPlayer var8 = this.worldObj.getPlayerEntityByName(var7);
            if (var8 != null) {
               double var9 = var8.getDistanceSqToEntity(var1);
               if (var9 <= var3) {
                  var5 = var8;
                  var3 = var9;
               }
            }
         }
      }

      return var5;
   }

   public void removeDeadAndOldAgressors() {
      Iterator var2 = this.villageAgressors.iterator();

      while(var2.hasNext()) {
         Village$VillageAggressor var3 = (Village$VillageAggressor)var2.next();
         if (!var3.agressor.isEntityAlive() || Math.abs(this.tickCounter - var3.agressionTime) > 300) {
            var2.remove();
         }
      }

   }

   public void removeDeadAndOutOfRangeDoors() {
      boolean var2 = false;
      boolean var3 = this.worldObj.rand.nextInt(50) == 0;
      Iterator var4 = this.villageDoorInfoList.iterator();

      while(var4.hasNext()) {
         VillageDoorInfo var5 = (VillageDoorInfo)var4.next();
         if (var3) {
            var5.resetDoorOpeningRestrictionCounter();
         }

         if (!this.isWoodDoor(var5.getDoorBlockPos()) || Math.abs(this.tickCounter - var5.getInsidePosY()) > 1200) {
            this.centerHelper = this.centerHelper.subtract(var5.getDoorBlockPos());
            var2 = true;
            var5.setIsDetachedFromVillageFlag(true);
            var4.remove();
         }
      }

      if (var2) {
         this.updateVillageRadiusAndCenter();
      }

   }

   public boolean isWoodDoor(BlockPos var1) {
      Block var2 = this.worldObj.getBlockState(var1).getBlock();
      return var2 instanceof BlockDoor ? var2.getMaterial() == Material.wood : false;
   }

   public void updateVillageRadiusAndCenter() {
      int var2 = this.villageDoorInfoList.size();
      if (var2 == 0) {
         this.center = new BlockPos(0, 0, 0);
         this.villageRadius = 0;
      } else {
         this.center = new BlockPos(this.centerHelper.getX() / var2, this.centerHelper.getY() / var2, this.centerHelper.getZ() / var2);
         int var3 = 0;

         for(VillageDoorInfo var5 : client.util.DecompilerRuntime.<VillageDoorInfo>asIterable(this.villageDoorInfoList)) {
            var3 = Math.max(var5.getDistanceToDoorBlockSq(this.center), var3);
         }

         this.villageRadius = Math.max(32, (int)Math.sqrt((double)var3) + 1);
      }

   }

   public int getReputationForPlayer(String var1) {
      Integer var2 = (Integer)this.playerReputation.get(var1);
      return var2 != null ? var2 : 0;
   }

   public int setReputationForPlayer(String var1, int var2) {
      int var3 = this.getReputationForPlayer(var1);
      int var4 = MathHelper.clamp_int(var3 + var2, -30, 10);
      this.playerReputation.put(var1, var4);
      return var4;
   }

   public boolean isPlayerReputationTooLow(String var1) {
      return this.getReputationForPlayer(var1) <= -15;
   }

   public void readVillageDataFromNBT(NBTTagCompound var1) {
      this.numVillagers = var1.getInteger("PopSize");
      this.villageRadius = var1.getInteger("Radius");
      this.numIronGolems = var1.getInteger("Golems");
      this.lastAddDoorTimestamp = var1.getInteger("Stable");
      this.tickCounter = var1.getInteger("Tick");
      this.noBreedTicks = var1.getInteger("MTick");
      this.center = new BlockPos(var1.getInteger("CX"), var1.getInteger("CY"), var1.getInteger("CZ"));
      this.centerHelper = new BlockPos(var1.getInteger("ACX"), var1.getInteger("ACY"), var1.getInteger("ACZ"));
      NBTTagList var3 = var1.getTagList("Doors", 10);

      for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
         NBTTagCompound var5 = var3.getCompoundTagAt(var4);
         VillageDoorInfo var6 = new VillageDoorInfo(new BlockPos(var5.getInteger("X"), var5.getInteger("Y"), var5.getInteger("Z")), var5.getInteger("IDX"), var5.getInteger("IDZ"), var5.getInteger("TS"));
         this.villageDoorInfoList.add(var6);
      }

      NBTTagList var9 = var1.getTagList("Players", 10);

      for(int var10 = 0; var10 < var9.tagCount(); ++var10) {
         NBTTagCompound var11 = var9.getCompoundTagAt(var10);
         if (var11.hasKey("UUID")) {
            PlayerProfileCache var7 = MinecraftServer.getServer().getPlayerProfileCache();
            GameProfile var8 = var7.getProfileByUUID(UUID.fromString(var11.getString("UUID")));
            if (var8 != null) {
               this.playerReputation.put(var8.getName(), var11.getInteger("S"));
            }
         } else {
            this.playerReputation.put(var11.getString("Name"), var11.getInteger("S"));
         }
      }

   }

   public void writeVillageDataToNBT(NBTTagCompound var1) {
      var1.setInteger("PopSize", this.numVillagers);
      var1.setInteger("Radius", this.villageRadius);
      var1.setInteger("Golems", this.numIronGolems);
      var1.setInteger("Stable", this.lastAddDoorTimestamp);
      var1.setInteger("Tick", this.tickCounter);
      var1.setInteger("MTick", this.noBreedTicks);
      var1.setInteger("CX", this.center.getX());
      var1.setInteger("CY", this.center.getY());
      var1.setInteger("CZ", this.center.getZ());
      var1.setInteger("ACX", this.centerHelper.getX());
      var1.setInteger("ACY", this.centerHelper.getY());
      var1.setInteger("ACZ", this.centerHelper.getZ());
      NBTTagList var3 = new NBTTagList();

      for(VillageDoorInfo var5 : client.util.DecompilerRuntime.<VillageDoorInfo>asIterable(this.villageDoorInfoList)) {
         NBTTagCompound var6 = new NBTTagCompound();
         var6.setInteger("X", var5.getDoorBlockPos().getX());
         var6.setInteger("Y", var5.getDoorBlockPos().getY());
         var6.setInteger("Z", var5.getDoorBlockPos().getZ());
         var6.setInteger("IDX", var5.A());
         var6.setInteger("IDZ", var5.T());
         var6.setInteger("TS", var5.getInsidePosY());
         var3.appendTag(var6);
      }

      var1.setTag("Doors", var3);
      NBTTagList var10 = new NBTTagList();

      for(String var12 : client.util.DecompilerRuntime.<String>asIterable(this.playerReputation.keySet())) {
         NBTTagCompound var7 = new NBTTagCompound();
         PlayerProfileCache var8 = MinecraftServer.getServer().getPlayerProfileCache();
         GameProfile var9 = var8.getGameProfileForUsername(var12);
         if (var9 != null) {
            var7.setString("UUID", var9.getId().toString());
            var7.setInteger("S", (Integer)this.playerReputation.get(var12));
            var10.appendTag(var7);
         }
      }

      var1.setTag("Players", var10);
   }

   public void endMatingSeason() {
      this.noBreedTicks = this.tickCounter;
   }

   public boolean isMatingSeason() {
      return this.noBreedTicks == 0 || this.tickCounter - this.noBreedTicks >= 3600;
   }

   public void setDefaultPlayerReputation(int var1) {
      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(this.playerReputation.keySet())) {
         this.setReputationForPlayer(var4, var1);
      }

   }
}
