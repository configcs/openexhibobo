package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.network.Packet;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityTracker {
   public static final Logger logger = LogManager.getLogger();
   public final WorldServer theWorld;
   public Set trackedEntities = Sets.newHashSet();
   public IntHashMap trackedEntityHashTable = new IntHashMap();
   public int maxTrackingDistanceThreshold;

   public EntityTracker(WorldServer var1) {
      this.theWorld = var1;
      this.maxTrackingDistanceThreshold = var1.getMinecraftServer().getConfigurationManager().getEntityViewDistance();
   }

   public void trackEntity(Entity var1) {
      if (var1 instanceof EntityPlayerMP) {
         this.trackEntity(var1, 512, 2);
         EntityPlayerMP var3 = (EntityPlayerMP)var1;

         for(EntityTrackerEntry var5 : client.util.DecompilerRuntime.<EntityTrackerEntry>asIterable(this.trackedEntities)) {
            if (var5.trackedEntity != var3) {
               var5.updatePlayerEntity(var3);
            }
         }
      } else if (var1 instanceof EntityFishHook) {
         this.addEntityToTracker(var1, 64, 5, true);
      } else if (var1 instanceof EntityArrow) {
         this.addEntityToTracker(var1, 64, 20, false);
      } else if (var1 instanceof EntitySmallFireball) {
         this.addEntityToTracker(var1, 64, 10, false);
      } else if (var1 instanceof EntityFireball) {
         this.addEntityToTracker(var1, 64, 10, false);
      } else if (var1 instanceof EntitySnowball) {
         this.addEntityToTracker(var1, 64, 10, true);
      } else if (var1 instanceof EntityEnderPearl) {
         this.addEntityToTracker(var1, 64, 10, true);
      } else if (var1 instanceof EntityEnderEye) {
         this.addEntityToTracker(var1, 64, 4, true);
      } else if (var1 instanceof EntityEgg) {
         this.addEntityToTracker(var1, 64, 10, true);
      } else if (var1 instanceof EntityPotion) {
         this.addEntityToTracker(var1, 64, 10, true);
      } else if (var1 instanceof EntityExpBottle) {
         this.addEntityToTracker(var1, 64, 10, true);
      } else if (var1 instanceof EntityFireworkRocket) {
         this.addEntityToTracker(var1, 64, 10, true);
      } else if (var1 instanceof EntityItem) {
         this.addEntityToTracker(var1, 64, 20, true);
      } else if (var1 instanceof EntityMinecart) {
         this.addEntityToTracker(var1, 80, 3, true);
      } else if (var1 instanceof EntityBoat) {
         this.addEntityToTracker(var1, 80, 3, true);
      } else if (var1 instanceof EntitySquid) {
         this.addEntityToTracker(var1, 64, 3, true);
      } else if (var1 instanceof EntityWither) {
         this.addEntityToTracker(var1, 80, 3, false);
      } else if (var1 instanceof EntityBat) {
         this.addEntityToTracker(var1, 80, 3, false);
      } else if (var1 instanceof EntityDragon) {
         this.addEntityToTracker(var1, 160, 3, true);
      } else if (var1 instanceof IAnimals) {
         this.addEntityToTracker(var1, 80, 3, true);
      } else if (var1 instanceof EntityTNTPrimed) {
         this.addEntityToTracker(var1, 160, 10, true);
      } else if (var1 instanceof EntityFallingBlock) {
         this.addEntityToTracker(var1, 160, 20, true);
      } else if (var1 instanceof EntityHanging) {
         this.addEntityToTracker(var1, 160, Integer.MAX_VALUE, false);
      } else if (var1 instanceof EntityArmorStand) {
         this.addEntityToTracker(var1, 160, 3, true);
      } else if (var1 instanceof EntityXPOrb) {
         this.addEntityToTracker(var1, 160, 20, true);
      } else if (var1 instanceof EntityEnderCrystal) {
         this.addEntityToTracker(var1, 256, Integer.MAX_VALUE, false);
      }

   }

   public void trackEntity(Entity var1, int var2, int var3) {
      this.addEntityToTracker(var1, var2, var3, false);
   }

   public void addEntityToTracker(Entity var1, int var2, int var3, boolean var4) {
      if (var2 > this.maxTrackingDistanceThreshold) {
         var2 = this.maxTrackingDistanceThreshold;
      }

      try {
         if (this.trackedEntityHashTable.containsItem(var1.getEntityId())) {
            throw new IllegalStateException("Entity is already tracked!");
         }

         EntityTrackerEntry var5 = new EntityTrackerEntry(var1, var2, var3, var4);
         this.trackedEntities.add(var5);
         this.trackedEntityHashTable.addKey(var1.getEntityId(), var5);
         var5.updatePlayerEntities(this.theWorld.playerEntities);
      } catch (Throwable var11) {
         CrashReport var6 = CrashReport.makeCrashReport(var11, "Adding entity to track");
         CrashReportCategory var7 = var6.makeCategory("Entity To Track");
         var7.addCrashSection("Tracking range", var2 + " blocks");
         var7.addCrashSectionCallable("Update interval", new EntityTracker$1(this, var3));
         var1.addEntityCrashInfo(var7);
         CrashReportCategory var8 = var6.makeCategory("Entity That Is Already Tracked");
         ((EntityTrackerEntry)this.trackedEntityHashTable.lookup(var1.getEntityId())).trackedEntity.addEntityCrashInfo(var8);

         try {
            throw new ReportedException(var6);
         } catch (ReportedException var10) {
            logger.error("\"Silently\" catching entity tracking error.", var10);
         }
      }

   }

   public void untrackEntity(Entity var1) {
      if (var1 instanceof EntityPlayerMP var3) {
         for(EntityTrackerEntry var5 : client.util.DecompilerRuntime.<EntityTrackerEntry>asIterable(this.trackedEntities)) {
            var5.v(var3);
         }
      }

      EntityTrackerEntry var6 = (EntityTrackerEntry)this.trackedEntityHashTable.removeObject(var1.getEntityId());
      if (var6 != null) {
         this.trackedEntities.remove(var6);
         var6.sendDestroyEntityPacketToTrackedPlayers();
      }

   }

   public void updateTrackedEntities() {
      ArrayList var2 = Lists.newArrayList();

      for(EntityTrackerEntry var4 : client.util.DecompilerRuntime.<EntityTrackerEntry>asIterable(this.trackedEntities)) {
         var4.updatePlayerList(this.theWorld.playerEntities);
         if (var4.playerEntitiesUpdated && var4.trackedEntity instanceof EntityPlayerMP) {
            var2.add((EntityPlayerMP)var4.trackedEntity);
         }
      }

      for(int var7 = 0; var7 < var2.size(); ++var7) {
         EntityPlayerMP var8 = (EntityPlayerMP)var2.get(var7);

         for(EntityTrackerEntry var6 : client.util.DecompilerRuntime.<EntityTrackerEntry>asIterable(this.trackedEntities)) {
            if (var6.trackedEntity != var8) {
               var6.updatePlayerEntity(var8);
            }
         }
      }

   }

   public void w(EntityPlayerMP var1) {
      for(EntityTrackerEntry var4 : client.util.DecompilerRuntime.<EntityTrackerEntry>asIterable(this.trackedEntities)) {
         if (var4.trackedEntity == var1) {
            var4.updatePlayerEntities(this.theWorld.playerEntities);
         } else {
            var4.updatePlayerEntity(var1);
         }
      }

   }

   public void sendToAllTrackingEntity(Entity var1, Packet var2) {
      EntityTrackerEntry var3 = (EntityTrackerEntry)this.trackedEntityHashTable.lookup(var1.getEntityId());
      if (var3 != null) {
         var3.sendPacketToTrackedPlayers(var2);
      }

   }

   public void d(Entity var1, Packet var2) {
      EntityTrackerEntry var3 = (EntityTrackerEntry)this.trackedEntityHashTable.lookup(var1.getEntityId());
      if (var3 != null) {
         var3.O(var2);
      }

   }

   public void removePlayerFromTrackers(EntityPlayerMP var1) {
      for(EntityTrackerEntry var4 : client.util.DecompilerRuntime.<EntityTrackerEntry>asIterable(this.trackedEntities)) {
         var4.g(var1);
      }

   }

   public void R(EntityPlayerMP var1, Chunk var2) {
      for(EntityTrackerEntry var5 : client.util.DecompilerRuntime.<EntityTrackerEntry>asIterable(this.trackedEntities)) {
         if (var5.trackedEntity != var1 && var5.trackedEntity.chunkCoordX == var2.xPosition && var5.trackedEntity.chunkCoordZ == var2.zPosition) {
            var5.updatePlayerEntity(var1);
         }
      }

   }
}
