package net.minecraft.entity;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.attributes.ServersideAttributeMap;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S0EPacketSpawnObject;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S10PacketSpawnPainting;
import net.minecraft.network.play.server.S11PacketSpawnExperienceOrb;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S14PacketEntity$S15PacketEntityRelMove;
import net.minecraft.network.play.server.S14PacketEntity$S16PacketEntityLook;
import net.minecraft.network.play.server.S14PacketEntity$S17PacketEntityLookMove;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S20PacketEntityProperties;
import net.minecraft.network.play.server.S49PacketUpdateEntityNBT;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.storage.MapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityTrackerEntry {
   public static final Logger logger = LogManager.getLogger();
   public Entity trackedEntity;
   public int y;
   public int t;
   public int Q;
   public int O;
   public int r;
   public int A;
   public int h;
   public int lastHeadMotion;
   public double lastTrackedEntityMotionX;
   public double lastTrackedEntityMotionY;
   public double motionZ;
   public int E;
   public double Z;
   public double d;
   public double j;
   public boolean firstUpdateDone;
   public boolean sendVelocityUpdates;
   public int P;
   public Entity N;
   public boolean ridingEntity;
   public boolean onGround;
   public boolean playerEntitiesUpdated;
   public Set trackingPlayers = Sets.newHashSet();

   public EntityTrackerEntry(Entity var1, int var2, int var3, boolean var4) {
      this.trackedEntity = var1;
      this.y = var2;
      this.t = var3;
      this.sendVelocityUpdates = var4;
      this.Q = MathHelper.floorDouble(var1.posX * (double)32.0F);
      this.O = MathHelper.floorDouble(var1.posY * (double)32.0F);
      this.r = MathHelper.floorDouble(var1.posZ * (double)32.0F);
      this.A = MathHelper.floorFloat(var1.rotationYaw * 256.0F / 360.0F);
      this.h = MathHelper.floorFloat(var1.rotationPitch * 256.0F / 360.0F);
      this.lastHeadMotion = MathHelper.floorFloat(var1.getRotationYawHead() * 256.0F / 360.0F);
      this.onGround = var1.onGround;
   }

   public boolean equals(Object var1) {
      return var1 instanceof EntityTrackerEntry ? ((EntityTrackerEntry)var1).trackedEntity.getEntityId() == this.trackedEntity.getEntityId() : false;
   }

   public int hashCode() {
      return this.trackedEntity.getEntityId();
   }

   public void updatePlayerList(List var1) {
      this.playerEntitiesUpdated = false;
      if (!this.firstUpdateDone || this.trackedEntity.getDistanceSq(this.Z, this.d, this.j) > (double)16.0F) {
         this.Z = this.trackedEntity.posX;
         this.d = this.trackedEntity.posY;
         this.j = this.trackedEntity.posZ;
         this.firstUpdateDone = true;
         this.playerEntitiesUpdated = true;
         this.updatePlayerEntities(var1);
      }

      if (this.N != this.trackedEntity.ridingEntity || this.trackedEntity.ridingEntity != null && this.E % 60 == 0) {
         this.N = this.trackedEntity.ridingEntity;
         this.sendPacketToTrackedPlayers(new S1BPacketEntityAttach(0, this.trackedEntity, this.trackedEntity.ridingEntity));
      }

      if (this.trackedEntity instanceof EntityItemFrame && this.E % 10 == 0) {
         EntityItemFrame var3 = (EntityItemFrame)this.trackedEntity;
         ItemStack var4 = var3.getDisplayedItem();
         if (var4 != null && var4.getItem() instanceof ItemMap) {
            MapData var5 = Items.filled_map.getMapData(var4, this.trackedEntity.worldObj);

            for(EntityPlayer var7 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(var1)) {
               EntityPlayerMP var8 = (EntityPlayerMP)var7;
               var5.updateVisiblePlayers(var8, var4);
               Packet var9 = Items.filled_map.createMapDataPacket(var4, this.trackedEntity.worldObj, var8);
               if (var9 != null) {
                  var8.playerNetServerHandler.sendPacket(var9);
               }
            }
         }

         this.sendMetadataToAllAssociatedPlayers();
      }

      if (this.E % this.t == 0 || this.trackedEntity.isAirBorne || this.trackedEntity.getDataWatcher().hasObjectChanged()) {
         if (this.trackedEntity.ridingEntity == null) {
            ++this.P;
            int var25 = MathHelper.floorDouble(this.trackedEntity.posX * (double)32.0F);
            int var28 = MathHelper.floorDouble(this.trackedEntity.posY * (double)32.0F);
            int var30 = MathHelper.floorDouble(this.trackedEntity.posZ * (double)32.0F);
            int var31 = MathHelper.floorFloat(this.trackedEntity.rotationYaw * 256.0F / 360.0F);
            int var32 = MathHelper.floorFloat(this.trackedEntity.rotationPitch * 256.0F / 360.0F);
            int var33 = var25 - this.Q;
            int var34 = var28 - this.O;
            int var10 = var30 - this.r;
            Object var11 = null;
            boolean var12 = Math.abs(var33) >= 4 || Math.abs(var34) >= 4 || Math.abs(var10) >= 4 || this.E % 60 == 0;
            boolean var13 = Math.abs(var31 - this.A) >= 4 || Math.abs(var32 - this.h) >= 4;
            if (this.E > 0 || this.trackedEntity instanceof EntityArrow) {
               if (var33 >= -128 && var33 < 128 && var34 >= -128 && var34 < 128 && var10 >= -128 && var10 < 128 && this.P <= 400 && !this.ridingEntity && this.onGround == this.trackedEntity.onGround) {
                  if ((!var12 || !var13) && !(this.trackedEntity instanceof EntityArrow)) {
                     if (var12) {
                        var11 = new S14PacketEntity$S15PacketEntityRelMove(this.trackedEntity.getEntityId(), (byte)var33, (byte)var34, (byte)var10, this.trackedEntity.onGround);
                     } else if (var13) {
                        var11 = new S14PacketEntity$S16PacketEntityLook(this.trackedEntity.getEntityId(), (byte)var31, (byte)var32, this.trackedEntity.onGround);
                     }
                  } else {
                     var11 = new S14PacketEntity$S17PacketEntityLookMove(this.trackedEntity.getEntityId(), (byte)var33, (byte)var34, (byte)var10, (byte)var31, (byte)var32, this.trackedEntity.onGround);
                  }
               } else {
                  this.onGround = this.trackedEntity.onGround;
                  this.P = 0;
                  var11 = new S18PacketEntityTeleport(this.trackedEntity.getEntityId(), var25, var28, var30, (byte)var31, (byte)var32, this.trackedEntity.onGround);
               }
            }

            if (this.sendVelocityUpdates) {
               double var14 = this.trackedEntity.motionX - this.lastTrackedEntityMotionX;
               double var16 = this.trackedEntity.motionY - this.lastTrackedEntityMotionY;
               double var18 = this.trackedEntity.motionZ - this.motionZ;
               double var20 = 0.02;
               double var22 = var14 * var14 + var16 * var16 + var18 * var18;
               if (var22 > var20 * var20 || var22 > (double)0.0F && this.trackedEntity.motionX == (double)0.0F && this.trackedEntity.motionY == (double)0.0F && this.trackedEntity.motionZ == (double)0.0F) {
                  this.lastTrackedEntityMotionX = this.trackedEntity.motionX;
                  this.lastTrackedEntityMotionY = this.trackedEntity.motionY;
                  this.motionZ = this.trackedEntity.motionZ;
                  this.sendPacketToTrackedPlayers(new S12PacketEntityVelocity(this.trackedEntity.getEntityId(), this.lastTrackedEntityMotionX, this.lastTrackedEntityMotionY, this.motionZ));
               }
            }

            if (var11 != null) {
               this.sendPacketToTrackedPlayers((Packet)var11);
            }

            this.sendMetadataToAllAssociatedPlayers();
            if (var12) {
               this.Q = var25;
               this.O = var28;
               this.r = var30;
            }

            if (var13) {
               this.A = var31;
               this.h = var32;
            }

            this.ridingEntity = false;
         } else {
            int var24 = MathHelper.floorFloat(this.trackedEntity.rotationYaw * 256.0F / 360.0F);
            int var27 = MathHelper.floorFloat(this.trackedEntity.rotationPitch * 256.0F / 360.0F);
            boolean var29 = Math.abs(var24 - this.A) >= 4 || Math.abs(var27 - this.h) >= 4;
            if (var29) {
               this.sendPacketToTrackedPlayers(new S14PacketEntity$S16PacketEntityLook(this.trackedEntity.getEntityId(), (byte)var24, (byte)var27, this.trackedEntity.onGround));
               this.A = var24;
               this.h = var27;
            }

            this.Q = MathHelper.floorDouble(this.trackedEntity.posX * (double)32.0F);
            this.O = MathHelper.floorDouble(this.trackedEntity.posY * (double)32.0F);
            this.r = MathHelper.floorDouble(this.trackedEntity.posZ * (double)32.0F);
            this.sendMetadataToAllAssociatedPlayers();
            this.ridingEntity = true;
         }

         int var26 = MathHelper.floorFloat(this.trackedEntity.getRotationYawHead() * 256.0F / 360.0F);
         if (Math.abs(var26 - this.lastHeadMotion) >= 4) {
            this.sendPacketToTrackedPlayers(new S19PacketEntityHeadLook(this.trackedEntity, (byte)var26));
            this.lastHeadMotion = var26;
         }

         this.trackedEntity.isAirBorne = false;
      }

      ++this.E;
      if (this.trackedEntity.velocityChanged) {
         this.O(new S12PacketEntityVelocity(this.trackedEntity));
         this.trackedEntity.velocityChanged = false;
      }

   }

   public void sendMetadataToAllAssociatedPlayers() {
      DataWatcher var1 = this.trackedEntity.getDataWatcher();
      if (var1.hasObjectChanged()) {
         this.O(new S1CPacketEntityMetadata(this.trackedEntity.getEntityId(), var1, false));
      }

      if (this.trackedEntity instanceof EntityLivingBase) {
         ServersideAttributeMap var2 = (ServersideAttributeMap)((EntityLivingBase)this.trackedEntity).getAttributeMap();
         Set var3 = var2.getAttributeInstanceSet();
         if (!var3.isEmpty()) {
            this.O(new S20PacketEntityProperties(this.trackedEntity.getEntityId(), var3));
         }

         var3.clear();
      }

   }

   public void sendPacketToTrackedPlayers(Packet var1) {
      for(EntityPlayerMP var4 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(this.trackingPlayers)) {
         var4.playerNetServerHandler.sendPacket(var1);
      }

   }

   public void O(Packet var1) {
      this.sendPacketToTrackedPlayers(var1);
      if (this.trackedEntity instanceof EntityPlayerMP) {
         ((EntityPlayerMP)this.trackedEntity).playerNetServerHandler.sendPacket(var1);
      }

   }

   public void sendDestroyEntityPacketToTrackedPlayers() {
      for(EntityPlayerMP var3 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(this.trackingPlayers)) {
         var3.removeEntity(this.trackedEntity);
      }

   }

   public void v(EntityPlayerMP var1) {
      if (this.trackingPlayers.contains(var1)) {
         var1.removeEntity(this.trackedEntity);
         this.trackingPlayers.remove(var1);
      }

   }

   public void updatePlayerEntity(EntityPlayerMP var1) {
      if (var1 != this.trackedEntity) {
         if (this.K(var1)) {
            if (!this.trackingPlayers.contains(var1) && (this.isPlayerWatchingThisChunk(var1) || this.trackedEntity.forceSpawn)) {
               this.trackingPlayers.add(var1);
               Packet var3 = this.createSpawnPacket();
               var1.playerNetServerHandler.sendPacket(var3);
               if (!this.trackedEntity.getDataWatcher().getIsBlank()) {
                  var1.playerNetServerHandler.sendPacket(new S1CPacketEntityMetadata(this.trackedEntity.getEntityId(), this.trackedEntity.getDataWatcher(), true));
               }

               NBTTagCompound var4 = this.trackedEntity.getNBTTagCompound();
               if (var4 != null) {
                  var1.playerNetServerHandler.sendPacket(new S49PacketUpdateEntityNBT(this.trackedEntity.getEntityId(), var4));
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  ServersideAttributeMap var5 = (ServersideAttributeMap)((EntityLivingBase)this.trackedEntity).getAttributeMap();
                  Collection var6 = var5.getWatchedAttributes();
                  if (!var6.isEmpty()) {
                     var1.playerNetServerHandler.sendPacket(new S20PacketEntityProperties(this.trackedEntity.getEntityId(), var6));
                  }
               }

               this.lastTrackedEntityMotionX = this.trackedEntity.motionX;
               this.lastTrackedEntityMotionY = this.trackedEntity.motionY;
               this.motionZ = this.trackedEntity.motionZ;
               if (this.sendVelocityUpdates && !(var3 instanceof S0FPacketSpawnMob)) {
                  var1.playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(this.trackedEntity.getEntityId(), this.trackedEntity.motionX, this.trackedEntity.motionY, this.trackedEntity.motionZ));
               }

               if (this.trackedEntity.ridingEntity != null) {
                  var1.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this.trackedEntity, this.trackedEntity.ridingEntity));
               }

               if (this.trackedEntity instanceof EntityLiving && ((EntityLiving)this.trackedEntity).getLeashedToEntity() != null) {
                  var1.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(1, this.trackedEntity, ((EntityLiving)this.trackedEntity).getLeashedToEntity()));
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  for(int var8 = 0; var8 < 5; ++var8) {
                     ItemStack var11 = ((EntityLivingBase)this.trackedEntity).getEquipmentInSlot(var8);
                     if (var11 != null) {
                        var1.playerNetServerHandler.sendPacket(new S04PacketEntityEquipment(this.trackedEntity.getEntityId(), var8, var11));
                     }
                  }
               }

               if (this.trackedEntity instanceof EntityPlayer) {
                  EntityPlayer var9 = (EntityPlayer)this.trackedEntity;
                  if (var9.isPlayerSleeping()) {
                     var1.playerNetServerHandler.sendPacket(new S0APacketUseBed(var9, new BlockPos(this.trackedEntity)));
                  }
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  EntityLivingBase var10 = (EntityLivingBase)this.trackedEntity;

                  for(PotionEffect var7 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var10.getActivePotionEffects())) {
                     var1.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.trackedEntity.getEntityId(), var7));
                  }
               }
            }
         } else if (this.trackingPlayers.contains(var1)) {
            this.trackingPlayers.remove(var1);
            var1.removeEntity(this.trackedEntity);
         }
      }

   }

   public boolean K(EntityPlayerMP var1) {
      double var2 = var1.posX - (double)(this.Q / 32);
      double var4 = var1.posZ - (double)(this.r / 32);
      return var2 >= (double)(-this.y) && var2 <= (double)this.y && var4 >= (double)(-this.y) && var4 <= (double)this.y && this.trackedEntity.isSpectatedByPlayer(var1);
   }

   public boolean isPlayerWatchingThisChunk(EntityPlayerMP var1) {
      return var1.getServerForPlayer().getPlayerManager().isPlayerWatchingChunk(var1, this.trackedEntity.chunkCoordX, this.trackedEntity.chunkCoordZ);
   }

   public void updatePlayerEntities(List var1) {
      for(int var3 = 0; var3 < var1.size(); ++var3) {
         this.updatePlayerEntity((EntityPlayerMP)var1.get(var3));
      }

   }

   public Packet createSpawnPacket() {
      if (this.trackedEntity.isDead) {
         logger.warn("Fetching addPacket for removed entity");
      }

      if (this.trackedEntity instanceof EntityItem) {
         return new S0EPacketSpawnObject(this.trackedEntity, 2, 1);
      } else if (this.trackedEntity instanceof EntityPlayerMP) {
         return new S0CPacketSpawnPlayer((EntityPlayer)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityMinecart) {
         EntityMinecart var10 = (EntityMinecart)this.trackedEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 10, var10.getMinecartType().getNetworkID());
      } else if (this.trackedEntity instanceof EntityBoat) {
         return new S0EPacketSpawnObject(this.trackedEntity, 1);
      } else if (this.trackedEntity instanceof IAnimals) {
         this.lastHeadMotion = MathHelper.floorFloat(this.trackedEntity.getRotationYawHead() * 256.0F / 360.0F);
         return new S0FPacketSpawnMob((EntityLivingBase)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityFishHook) {
         EntityPlayer var9 = ((EntityFishHook)this.trackedEntity).angler;
         return new S0EPacketSpawnObject(this.trackedEntity, 90, var9 != null ? ((Entity)var9).getEntityId() : this.trackedEntity.getEntityId());
      } else if (this.trackedEntity instanceof EntityArrow) {
         Entity var8 = ((EntityArrow)this.trackedEntity).shootingEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 60, var8 != null ? var8.getEntityId() : this.trackedEntity.getEntityId());
      } else if (this.trackedEntity instanceof EntitySnowball) {
         return new S0EPacketSpawnObject(this.trackedEntity, 61);
      } else if (this.trackedEntity instanceof EntityPotion) {
         return new S0EPacketSpawnObject(this.trackedEntity, 73, ((EntityPotion)this.trackedEntity).getPotionDamage());
      } else if (this.trackedEntity instanceof EntityExpBottle) {
         return new S0EPacketSpawnObject(this.trackedEntity, 75);
      } else if (this.trackedEntity instanceof EntityEnderPearl) {
         return new S0EPacketSpawnObject(this.trackedEntity, 65);
      } else if (this.trackedEntity instanceof EntityEnderEye) {
         return new S0EPacketSpawnObject(this.trackedEntity, 72);
      } else if (this.trackedEntity instanceof EntityFireworkRocket) {
         return new S0EPacketSpawnObject(this.trackedEntity, 76);
      } else if (this.trackedEntity instanceof EntityFireball) {
         EntityFireball var7 = (EntityFireball)this.trackedEntity;
         S0EPacketSpawnObject var12 = null;
         byte var15 = 63;
         if (this.trackedEntity instanceof EntitySmallFireball) {
            var15 = 64;
         } else if (this.trackedEntity instanceof EntityWitherSkull) {
            var15 = 66;
         }

         if (var7.shootingEntity != null) {
            var12 = new S0EPacketSpawnObject(this.trackedEntity, var15, ((EntityFireball)this.trackedEntity).shootingEntity.getEntityId());
         } else {
            var12 = new S0EPacketSpawnObject(this.trackedEntity, var15, 0);
         }

         var12.V((int)(var7.accelerationX * (double)8000.0F));
         var12.f((int)(var7.accelerationY * (double)8000.0F));
         var12.e((int)(var7.accelerationZ * (double)8000.0F));
         return var12;
      } else if (this.trackedEntity instanceof EntityEgg) {
         return new S0EPacketSpawnObject(this.trackedEntity, 62);
      } else if (this.trackedEntity instanceof EntityTNTPrimed) {
         return new S0EPacketSpawnObject(this.trackedEntity, 50);
      } else if (this.trackedEntity instanceof EntityEnderCrystal) {
         return new S0EPacketSpawnObject(this.trackedEntity, 51);
      } else if (this.trackedEntity instanceof EntityFallingBlock) {
         EntityFallingBlock var6 = (EntityFallingBlock)this.trackedEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 70, Block.getStateId(var6.getBlock()));
      } else if (this.trackedEntity instanceof EntityArmorStand) {
         return new S0EPacketSpawnObject(this.trackedEntity, 78);
      } else if (this.trackedEntity instanceof EntityPainting) {
         return new S10PacketSpawnPainting((EntityPainting)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityItemFrame) {
         EntityItemFrame var5 = (EntityItemFrame)this.trackedEntity;
         S0EPacketSpawnObject var11 = new S0EPacketSpawnObject(this.trackedEntity, 71, var5.facingDirection.getHorizontalIndex());
         BlockPos var14 = var5.getHangingPosition();
         var11.M(MathHelper.floorFloat((float)(var14.getX() * 32)));
         var11.Q(MathHelper.floorFloat((float)(var14.getY() * 32)));
         var11.O(MathHelper.floorFloat((float)(var14.getZ() * 32)));
         return var11;
      } else if (this.trackedEntity instanceof EntityLeashKnot) {
         EntityLeashKnot var2 = (EntityLeashKnot)this.trackedEntity;
         S0EPacketSpawnObject var3 = new S0EPacketSpawnObject(this.trackedEntity, 77);
         BlockPos var4 = var2.getHangingPosition();
         var3.M(MathHelper.floorFloat((float)(var4.getX() * 32)));
         var3.Q(MathHelper.floorFloat((float)(var4.getY() * 32)));
         var3.O(MathHelper.floorFloat((float)(var4.getZ() * 32)));
         return var3;
      } else if (this.trackedEntity instanceof EntityXPOrb) {
         return new S11PacketSpawnExperienceOrb((EntityXPOrb)this.trackedEntity);
      } else {
         throw new IllegalArgumentException("Don't know how to add " + String.valueOf(this.trackedEntity.getClass()) + "!");
      }
   }

   public void g(EntityPlayerMP var1) {
      if (this.trackingPlayers.contains(var1)) {
         this.trackingPlayers.remove(var1);
         var1.removeEntity(this.trackedEntity);
      }

   }
}
