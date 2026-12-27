package net.minecraft.network;

import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import com.google.common.primitives.Floats;
import com.google.common.util.concurrent.Futures;
import io.netty.buffer.Unpooled;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer$EnumChatVisibility;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemWritableBook;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C11PacketEnchantItem;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.client.C18PacketSpectate;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook$EnumFlags;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.UserListBansEntry;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldServer;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerPlayServer implements INetHandlerPlayServer, ITickable {
   public static final Logger logger = LogManager.getLogger();
   public final NetworkManager netManager;
   public final MinecraftServer serverController;
   public EntityPlayerMP playerEntity;
   public int networkTickCount;
   public int F;
   public int floatingTickCount;
   public boolean X;
   public int f;
   public long lastPingTime;
   public long lastSentPingPacket;
   public int chatSpamThresholdCount;
   public int itemDropThreshold;
   public IntHashMap j = new IntHashMap();
   public double lastPosX;
   public double lastPosY;
   public double lastPosZ;
   public boolean hasMoved = true;

   public NetHandlerPlayServer(MinecraftServer var1, NetworkManager var2, EntityPlayerMP var3) {
      this.serverController = var1;
      this.netManager = var2;
      var2.setNetHandler(this);
      this.playerEntity = var3;
      var3.playerNetServerHandler = this;
   }

   @Override
   public void update() {
      this.X = false;
      this.networkTickCount++;
      this.serverController.theProfiler.startSection("keepAlive");
      if (this.networkTickCount - this.lastSentPingPacket > 40L) {
         this.lastSentPingPacket = this.networkTickCount;
         this.lastPingTime = this.currentTimeMillis();
         this.f = (int)this.lastPingTime;
         this.sendPacket(new S00PacketKeepAlive(this.f));
      }

      this.serverController.theProfiler.endSection();
      if (this.chatSpamThresholdCount > 0) {
         this.chatSpamThresholdCount--;
      }

      if (this.itemDropThreshold > 0) {
         this.itemDropThreshold--;
      }

      if (this.playerEntity.getLastActiveTime() > 0L
         && this.serverController.getMaxPlayerIdleMinutes() > 0
         && MinecraftServer.getCurrentTimeMillis() - this.playerEntity.getLastActiveTime() > this.serverController.getMaxPlayerIdleMinutes() * 1000 * 60) {
         this.kickPlayerFromServer("You have been idle for too long!");
      }
   }

   public NetworkManager getNetworkManager() {
      return this.netManager;
   }

   public void kickPlayerFromServer(String var1) {
      ChatComponentText var2 = new ChatComponentText(var1);
      this.netManager.sendPacket(new S40PacketDisconnect(var2), new NetHandlerPlayServer$1(this, var2), new GenericFutureListener[0]);
      this.netManager.disableAutoRead();
      Futures.getUnchecked(this.serverController.addScheduledTask(new NetHandlerPlayServer$2(this)));
   }

   @Override
   public void processInput(C0CPacketInput var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.setEntityActionState(var1.getStrafeSpeed(), var1.getForwardSpeed(), var1.isJumping(), var1.isSneaking());
   }

   public boolean G(C03PacketPlayer var1) {
      return !Doubles.isFinite(var1.H())
         || !Doubles.isFinite(var1.O())
         || !Doubles.isFinite(var1.t())
         || !Floats.isFinite(var1.z())
         || !Floats.isFinite(var1.l());
   }

   @Override
   public void processPlayer(C03PacketPlayer var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      if (this.G(var1)) {
         this.kickPlayerFromServer("Invalid move packet received");
      } else {
         WorldServer var3 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
         this.X = true;
         if (!this.playerEntity.playerConqueredTheEnd) {
            double var4 = this.playerEntity.posX;
            double var6 = this.playerEntity.posY;
            double var8 = this.playerEntity.posZ;
            double var10 = 0.0;
            double var12 = var1.H() - this.lastPosX;
            double var14 = var1.O() - this.lastPosY;
            double var16 = var1.t() - this.lastPosZ;
            if (var1.isMoving()) {
               var10 = var12 * var12 + var14 * var14 + var16 * var16;
               if (!this.hasMoved && var10 < 0.25) {
                  this.hasMoved = true;
               }
            }

            if (this.hasMoved) {
               this.F = this.networkTickCount;
               if (this.playerEntity.ridingEntity != null) {
                  float var54 = this.playerEntity.rotationYaw;
                  float var19 = this.playerEntity.rotationPitch;
                  this.playerEntity.ridingEntity.updateRiderPosition();
                  double var55 = this.playerEntity.posX;
                  double var56 = this.playerEntity.posY;
                  double var57 = this.playerEntity.posZ;
                  if (var1.P()) {
                     var54 = var1.l();
                     var19 = var1.z();
                  }

                  this.playerEntity.onGround = var1.isOnGround();
                  this.playerEntity.onUpdateEntity();
                  this.playerEntity.setPositionAndRotation(var55, var56, var57, var54, var19);
                  if (this.playerEntity.ridingEntity != null) {
                     this.playerEntity.ridingEntity.updateRiderPosition();
                  }

                  this.serverController.getConfigurationManager().serverUpdateMountedMovingPlayer(this.playerEntity);
                  if (this.playerEntity.ridingEntity != null) {
                     if (var10 > 4.0) {
                        Entity var58 = this.playerEntity.ridingEntity;
                        this.playerEntity.playerNetServerHandler.sendPacket(new S18PacketEntityTeleport(var58));
                        this.setPlayerLocation(
                           this.playerEntity.posX,
                           this.playerEntity.posY,
                           this.playerEntity.posZ,
                           this.playerEntity.rotationYaw,
                           this.playerEntity.rotationPitch
                        );
                     }

                     this.playerEntity.ridingEntity.isAirBorne = true;
                  }

                  if (this.hasMoved) {
                     this.lastPosX = this.playerEntity.posX;
                     this.lastPosY = this.playerEntity.posY;
                     this.lastPosZ = this.playerEntity.posZ;
                  }

                  var3.updateEntity(this.playerEntity);
                  return;
               }

               if (this.playerEntity.isPlayerSleeping()) {
                  this.playerEntity.onUpdateEntity();
                  this.playerEntity
                     .setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
                  var3.updateEntity(this.playerEntity);
                  return;
               }

               double var18 = this.playerEntity.posY;
               this.lastPosX = this.playerEntity.posX;
               this.lastPosY = this.playerEntity.posY;
               this.lastPosZ = this.playerEntity.posZ;
               double var20 = this.playerEntity.posX;
               double var22 = this.playerEntity.posY;
               double var24 = this.playerEntity.posZ;
               float var26 = this.playerEntity.rotationYaw;
               float var27 = this.playerEntity.rotationPitch;
               if (var1.isMoving() && var1.O() == -999.0) {
                  var1.setMoving(false);
               }

               if (var1.isMoving()) {
                  var20 = var1.H();
                  var22 = var1.O();
                  var24 = var1.t();
                  if (Math.abs(var1.H()) > 3.0E7 || Math.abs(var1.t()) > 3.0E7) {
                     this.kickPlayerFromServer("Illegal position");
                     return;
                  }
               }

               if (var1.P()) {
                  var26 = var1.l();
                  var27 = var1.z();
               }

               this.playerEntity.onUpdateEntity();
               this.playerEntity.setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, var26, var27);
               if (!this.hasMoved) {
                  return;
               }

               double var28 = var20 - this.playerEntity.posX;
               double var30 = var22 - this.playerEntity.posY;
               double var32 = var24 - this.playerEntity.posZ;
               double var34 = this.playerEntity.motionX * this.playerEntity.motionX
                  + this.playerEntity.motionY * this.playerEntity.motionY
                  + this.playerEntity.motionZ * this.playerEntity.motionZ;
               double var36 = var28 * var28 + var30 * var30 + var32 * var32;
               if (var36 - var34 > 100.0
                  && (!this.serverController.isSinglePlayer() || !this.serverController.getServerOwner().equals(this.playerEntity.getName()))) {
                  Logger var10000 = logger;
                  String var10001 = this.playerEntity.getName();
                  double var42 = var32;
                  double var44 = var30;
                  double var46 = var28;
                  double var48 = var32;
                  double var50 = var30;
                  double var52 = var28;
                  var10000.warn(var10001 + " moved too quickly! " + var52 + "," + var50 + "," + var48 + " (" + var46 + ", " + var44 + ", " + var42 + ")");
                  this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
                  return;
               }

               float var38 = 0.0625F;
               boolean var39 = var3.getCollidingBoundingBoxes(this.playerEntity, this.playerEntity.getEntityBoundingBox().D(var38, var38, var38)).isEmpty();
               if (this.playerEntity.onGround && !var1.isOnGround() && var30 > 0.0) {
                  this.playerEntity.jump();
               }

               this.playerEntity.moveEntity(var28, var30, var32);
               this.playerEntity.onGround = var1.isOnGround();
               var28 = var20 - this.playerEntity.posX;
               var30 = var22 - this.playerEntity.posY;
               if (var30 > -0.5 || var30 < 0.5) {
                  var30 = 0.0;
               }

               var32 = var24 - this.playerEntity.posZ;
               var36 = var28 * var28 + var30 * var30 + var32 * var32;
               boolean var40 = false;
               if (var36 > 0.0625 && !this.playerEntity.isPlayerSleeping() && !this.playerEntity.theItemInWorldManager.isCreative()) {
                  var40 = true;
                  logger.warn(this.playerEntity.getName() + " moved wrongly!");
               }

               this.playerEntity.setPositionAndRotation(var20, var22, var24, var26, var27);
               this.playerEntity.addMovementStat(this.playerEntity.posX - var4, this.playerEntity.posY - var6, this.playerEntity.posZ - var8);
               if (!this.playerEntity.noClip) {
                  boolean var41 = var3.getCollidingBoundingBoxes(this.playerEntity, this.playerEntity.getEntityBoundingBox().D(var38, var38, var38)).isEmpty();
                  if (var39 && (var40 || !var41) && !this.playerEntity.isPlayerSleeping()) {
                     this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, var26, var27);
                     return;
                  }
               }

               AxisAlignedBB var63 = this.playerEntity.getEntityBoundingBox().p(var38, var38, var38).addCoord(0.0, -0.55, 0.0);
               if (this.serverController.isFlightAllowed() || this.playerEntity.capabilities.allowFlying || var3.x(var63)) {
                  this.floatingTickCount = 0;
               } else if (var30 >= -0.03125) {
                  this.floatingTickCount++;
                  if (this.floatingTickCount > 80) {
                     logger.warn(this.playerEntity.getName() + " was kicked for floating too long!");
                     this.kickPlayerFromServer("Flying is not enabled on this server");
                     return;
                  }
               }

               this.playerEntity.onGround = var1.isOnGround();
               this.serverController.getConfigurationManager().serverUpdateMountedMovingPlayer(this.playerEntity);
               this.playerEntity.handleFalling(this.playerEntity.posY - var18, var1.isOnGround());
            } else if (this.networkTickCount - this.F > 20) {
               this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
            }
         }
      }
   }

   public void setPlayerLocation(double var1, double var3, double var5, float var7, float var8) {
      this.setPlayerLocation(var1, var3, var5, var7, var8, Collections.emptySet());
   }

   public void setPlayerLocation(double var1, double var3, double var5, float var7, float var8, Set var9) {
      this.hasMoved = false;
      this.lastPosX = var1;
      this.lastPosY = var3;
      this.lastPosZ = var5;
      if (var9.contains(S08PacketPlayerPosLook$EnumFlags.X)) {
         this.lastPosX = this.lastPosX + this.playerEntity.posX;
      }

      if (var9.contains(S08PacketPlayerPosLook$EnumFlags.Y)) {
         this.lastPosY = this.lastPosY + this.playerEntity.posY;
      }

      if (var9.contains(S08PacketPlayerPosLook$EnumFlags.Z)) {
         this.lastPosZ = this.lastPosZ + this.playerEntity.posZ;
      }

      float var11 = var7;
      float var12 = var8;
      if (var9.contains(S08PacketPlayerPosLook$EnumFlags.Y_ROT)) {
         var11 = var7 + this.playerEntity.rotationYaw;
      }

      if (var9.contains(S08PacketPlayerPosLook$EnumFlags.X_ROT)) {
         var12 = var8 + this.playerEntity.rotationPitch;
      }

      this.playerEntity.setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, var11, var12);
      this.playerEntity.playerNetServerHandler.sendPacket(new S08PacketPlayerPosLook(var1, var3, var5, var7, var8, var9));
   }

   @Override
   public void processPlayerDigging(C07PacketPlayerDigging var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      WorldServer var3 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      BlockPos var4 = var1.getPosition();
      this.playerEntity.markPlayerActive();
      switch (NetHandlerPlayServer$4.$SwitchMap$net$minecraft$network$play$client$C07PacketPlayerDigging$Action[var1.getStatus().ordinal()]) {
         case 1:
            if (!this.playerEntity.isSpectator()) {
               this.playerEntity.dropOneItem(false);
            }

            return;
         case 2:
            if (!this.playerEntity.isSpectator()) {
               this.playerEntity.dropOneItem(true);
            }

            return;
         case 3:
            this.playerEntity.stopUsingItem();
            return;
         case 4:
         case 5:
         case 6:
            double var5 = this.playerEntity.posX - (var4.getX() + 0.5);
            double var7 = this.playerEntity.posY - (var4.getY() + 0.5) + 1.5;
            double var9 = this.playerEntity.posZ - (var4.getZ() + 0.5);
            double var11 = var5 * var5 + var7 * var7 + var9 * var9;
            if (var11 > 36.0) {
               return;
            } else if (var4.getY() >= this.serverController.getBuildLimit()) {
               return;
            } else {
               if (var1.getStatus() == C07PacketPlayerDigging$Action.START_DESTROY_BLOCK) {
                  if (!this.serverController.isBlockProtected(var3, var4, this.playerEntity) && var3.getWorldBorder().contains(var4)) {
                     this.playerEntity.theItemInWorldManager.onBlockClicked(var4, var1.getFacing());
                  } else {
                     this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var3, var4));
                  }
               } else {
                  if (var1.getStatus() == C07PacketPlayerDigging$Action.STOP_DESTROY_BLOCK) {
                     this.playerEntity.theItemInWorldManager.blockRemoving(var4);
                  } else if (var1.getStatus() == C07PacketPlayerDigging$Action.ABORT_DESTROY_BLOCK) {
                     this.playerEntity.theItemInWorldManager.cancelDestroyingBlock();
                  }

                  if (var3.getBlockState(var4).getBlock().getMaterial() != Material.air) {
                     this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var3, var4));
                  }
               }

               return;
            }
         default:
            throw new IllegalArgumentException("Invalid player action");
      }
   }

   @Override
   public void processPlayerBlockPlacement(C08PacketPlayerBlockPlacement var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      WorldServer var3 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      ItemStack var4 = this.playerEntity.inventory.getCurrentItem();
      boolean var5 = false;
      BlockPos var6 = var1.getPosition();
      EnumFacing var7 = EnumFacing.a(var1.getPlacedBlockDirection());
      this.playerEntity.markPlayerActive();
      if (var1.getPlacedBlockDirection() == 255) {
         if (var4 == null) {
            return;
         }

         this.playerEntity.theItemInWorldManager.tryUseItem(this.playerEntity, var3, var4);
      } else if (var6.getY() < this.serverController.getBuildLimit() - 1 || var7 != EnumFacing.UP && var6.getY() < this.serverController.getBuildLimit()) {
         if (this.hasMoved
            && this.playerEntity.getDistanceSq(var6.getX() + 0.5, var6.getY() + 0.5, var6.getZ() + 0.5) < 64.0
            && !this.serverController.isBlockProtected(var3, var6, this.playerEntity)
            && var3.getWorldBorder().contains(var6)) {
            this.playerEntity.theItemInWorldManager.activateBlockOrUseItem(this.playerEntity, var3, var4, var6, var7, var1.L(), var1.u(), var1.D());
         }

         var5 = true;
      } else {
         ChatComponentTranslation var8 = new ChatComponentTranslation("build.tooHigh", new Object[]{this.serverController.getBuildLimit()});
         var8.getChatStyle().setColor(EnumChatFormatting.RED);
         this.playerEntity.playerNetServerHandler.sendPacket(new S02PacketChat(var8));
         var5 = true;
      }

      if (var5) {
         this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var3, var6));
         this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var3, var6.offset(var7)));
      }

      var4 = this.playerEntity.inventory.getCurrentItem();
      if (var4 != null && var4.stackSize == 0) {
         this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = null;
         var4 = null;
      }

      if (var4 == null || var4.getMaxItemUseDuration() == 0) {
         this.playerEntity.isChangingQuantityOnly = true;
         this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = ItemStack.copyItemStack(
            this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem]
         );
         Slot var10 = this.playerEntity.openContainer.getSlotFromInventory(this.playerEntity.inventory, this.playerEntity.inventory.currentItem);
         this.playerEntity.openContainer.detectAndSendChanges();
         this.playerEntity.isChangingQuantityOnly = false;
         if (!ItemStack.areItemStacksEqual(this.playerEntity.inventory.getCurrentItem(), var1.getStack())) {
            this.sendPacket(new S2FPacketSetSlot(this.playerEntity.openContainer.windowId, var10.slotNumber, this.playerEntity.inventory.getCurrentItem()));
         }
      }
   }

   @Override
   public void handleSpectate(C18PacketSpectate var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      if (this.playerEntity.isSpectator()) {
         Entity var3 = null;

         for (WorldServer var7 : this.serverController.worldServers) {
            if (var7 != null) {
               var3 = var1.getEntity(var7);
               if (var3 != null) {
                  break;
               }
            }
         }

         if (var3 != null) {
            this.playerEntity.setSpectatingEntity(this.playerEntity);
            this.playerEntity.mountEntity((Entity)null);
            if (var3.worldObj != this.playerEntity.worldObj) {
               WorldServer var8 = this.playerEntity.getServerForPlayer();
               WorldServer var9 = (WorldServer)var3.worldObj;
               this.playerEntity.dimension = var3.dimension;
               this.sendPacket(
                  new S07PacketRespawn(
                     this.playerEntity.dimension,
                     var8.getDifficulty(),
                     var8.getWorldInfo().getTerrainType(),
                     this.playerEntity.theItemInWorldManager.getGameType()
                  )
               );
               var8.removePlayerEntityDangerously(this.playerEntity);
               this.playerEntity.isDead = false;
               this.playerEntity.setLocationAndAngles(var3.posX, var3.posY, var3.posZ, var3.rotationYaw, var3.rotationPitch);
               if (this.playerEntity.isEntityAlive()) {
                  var8.updateEntityWithOptionalForce(this.playerEntity, false);
                  var9.spawnEntityInWorld(this.playerEntity);
                  var9.updateEntityWithOptionalForce(this.playerEntity, false);
               }

               this.playerEntity.setWorld(var9);
               this.serverController.getConfigurationManager().preparePlayer(this.playerEntity, var8);
               this.playerEntity.setPositionAndUpdate(var3.posX, var3.posY, var3.posZ);
               this.playerEntity.theItemInWorldManager.setWorld(var9);
               this.serverController.getConfigurationManager().updateTimeAndWeatherForPlayer(this.playerEntity, var9);
               this.serverController.getConfigurationManager().syncPlayerInventory(this.playerEntity);
            } else {
               this.playerEntity.setPositionAndUpdate(var3.posX, var3.posY, var3.posZ);
            }
         }
      }
   }

   @Override
   public void handleResourcePackStatus(C19PacketResourcePackStatus var1) {
   }

   @Override
   public void onDisconnect(IChatComponent var1) {
      logger.info(this.playerEntity.getName() + " lost connection: " + var1);
      this.serverController.refreshStatusNextTick();
      ChatComponentTranslation var2 = new ChatComponentTranslation("multiplayer.player.left", new Object[]{this.playerEntity.getDisplayName()});
      var2.getChatStyle().setColor(EnumChatFormatting.YELLOW);
      this.serverController.getConfigurationManager().sendChatMsg(var2);
      this.playerEntity.mountEntityAndWakeUp();
      this.serverController.getConfigurationManager().playerLoggedOut(this.playerEntity);
      if (this.serverController.isSinglePlayer() && this.playerEntity.getName().equals(this.serverController.getServerOwner())) {
         logger.info("Stopping singleplayer server as player logged out");
         this.serverController.initiateShutdown();
      }
   }

   public void sendPacket(Packet var1) {
      if (var1 instanceof S02PacketChat var2) {
         EntityPlayer$EnumChatVisibility var3 = this.playerEntity.getChatVisibility();
         if (var3 == EntityPlayer$EnumChatVisibility.HIDDEN) {
            return;
         }

         if (var3 == EntityPlayer$EnumChatVisibility.SYSTEM && !var2.isChat()) {
            return;
         }
      }

      try {
         this.netManager.P(var1);
      } catch (Throwable var5) {
         CrashReport var6 = CrashReport.makeCrashReport(var5, "Sending packet");
         CrashReportCategory var4 = var6.makeCategory("Packet being sent");
         var4.addCrashSectionCallable("Packet class", new NetHandlerPlayServer$3(this, var1));
         throw new ReportedException(var6);
      }
   }

   @Override
   public void processHeldItemChange(C09PacketHeldItemChange var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      if (var1.getSlotId() >= 0 && var1.getSlotId() < InventoryPlayer.getHotbarSize()) {
         this.playerEntity.inventory.currentItem = var1.getSlotId();
         this.playerEntity.markPlayerActive();
      } else {
         logger.warn(this.playerEntity.getName() + " tried to set an invalid carried item");
      }
   }

   @Override
   public void processChatMessage(C01PacketChatMessage var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      if (this.playerEntity.getChatVisibility() == EntityPlayer$EnumChatVisibility.HIDDEN) {
         ChatComponentTranslation var3 = new ChatComponentTranslation("chat.cannotSend", new Object[0]);
         var3.getChatStyle().setColor(EnumChatFormatting.RED);
         this.sendPacket(new S02PacketChat(var3));
      } else {
         this.playerEntity.markPlayerActive();
         String var5 = var1.getMessage();
         var5 = StringUtils.normalizeSpace(var5);

         for (int var4 = 0; var4 < var5.length(); var4++) {
            if (!ChatAllowedCharacters.isAllowedCharacter(var5.charAt(var4))) {
               this.kickPlayerFromServer("Illegal characters in chat");
               return;
            }
         }

         if (var5.startsWith("/")) {
            this.handleSlashCommand(var5);
         } else {
            ChatComponentTranslation var7 = new ChatComponentTranslation("chat.type.text", new Object[]{this.playerEntity.getDisplayName(), var5});
            this.serverController.getConfigurationManager().sendChatMsgImpl(var7, false);
         }

         this.chatSpamThresholdCount += 20;
         if (this.chatSpamThresholdCount > 200 && !this.serverController.getConfigurationManager().canSendCommands(this.playerEntity.getGameProfile())) {
            this.kickPlayerFromServer("disconnect.spam");
         }
      }
   }

   public void handleSlashCommand(String var1) {
      this.serverController.getCommandManager().executeCommand(this.playerEntity, var1);
   }

   @Override
   public void handleAnimation(C0APacketAnimation var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      this.playerEntity.swingItem();
   }

   @Override
   public void processEntityAction(C0BPacketEntityAction var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      switch (NetHandlerPlayServer$4.$SwitchMap$net$minecraft$network$play$client$C0BPacketEntityAction$Action[var1.getAction().ordinal()]) {
         case 1:
            this.playerEntity.setSneaking(true);
            break;
         case 2:
            this.playerEntity.setSneaking(false);
            break;
         case 3:
            this.playerEntity.setSprinting(true);
            break;
         case 4:
            this.playerEntity.setSprinting(false);
            break;
         case 5:
            this.playerEntity.wakeUpPlayer(false, true, true);
            this.hasMoved = false;
            break;
         case 6:
            if (this.playerEntity.ridingEntity instanceof EntityHorse) {
               ((EntityHorse)this.playerEntity.ridingEntity).setJumpPower(var1.getAuxData());
            }
            break;
         case 7:
            if (this.playerEntity.ridingEntity instanceof EntityHorse) {
               ((EntityHorse)this.playerEntity.ridingEntity).openGUI(this.playerEntity);
            }
            break;
         default:
            throw new IllegalArgumentException("Invalid client command!");
      }
   }

   @Override
   public void processUseEntity(C02PacketUseEntity var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      WorldServer var3 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      Entity var4 = var1.getEntityFromWorld(var3);
      this.playerEntity.markPlayerActive();
      if (var4 != null) {
         boolean var5 = this.playerEntity.canEntityBeSeen(var4);
         double var6 = 36.0;
         if (!var5) {
            var6 = 9.0;
         }

         if (this.playerEntity.getDistanceSqToEntity(var4) < var6) {
            if (var1.getAction() == C02PacketUseEntity$Action.INTERACT) {
               this.playerEntity.interactWith(var4);
            } else if (var1.getAction() == C02PacketUseEntity$Action.INTERACT_AT) {
               var4.interactAt(this.playerEntity, var1.getHitVec());
            } else if (var1.getAction() == C02PacketUseEntity$Action.ATTACK) {
               if (var4 instanceof EntityItem || var4 instanceof EntityXPOrb || var4 instanceof EntityArrow || var4 == this.playerEntity) {
                  this.kickPlayerFromServer("Attempting to attack an invalid entity");
                  this.serverController.logWarning("Player " + this.playerEntity.getName() + " tried to attack an invalid entity");
                  return;
               }

               this.playerEntity.attackTargetEntityWithCurrentItem(var4);
            }
         }
      }
   }

   @Override
   public void processClientStatus(C16PacketClientStatus var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      C16PacketClientStatus$EnumState var3 = var1.getStatus();
      switch (NetHandlerPlayServer$4.$SwitchMap$net$minecraft$network$play$client$C16PacketClientStatus$EnumState[var3.ordinal()]) {
         case 1:
            if (this.playerEntity.playerConqueredTheEnd) {
               this.playerEntity = this.serverController.getConfigurationManager().recreatePlayerEntity(this.playerEntity, 0, true);
            } else if (this.playerEntity.getServerForPlayer().getWorldInfo().isHardcoreModeEnabled()) {
               if (this.serverController.isSinglePlayer() && this.playerEntity.getName().equals(this.serverController.getServerOwner())) {
                  this.playerEntity.playerNetServerHandler.kickPlayerFromServer("You have died. Game over, man, it's game over!");
                  this.serverController.deleteWorldAndStopServer();
               } else {
                  UserListBansEntry var4 = new UserListBansEntry(
                     this.playerEntity.getGameProfile(), (Date)null, "(You just lost the game)", (Date)null, "Death in Hardcore"
                  );
                  this.serverController.getConfigurationManager().getBannedPlayers().addEntry(var4);
                  this.playerEntity.playerNetServerHandler.kickPlayerFromServer("You have died. Game over, man, it's game over!");
               }
            } else {
               if (this.playerEntity.getHealth() > 0.0F) {
                  return;
               }

               this.playerEntity = this.serverController.getConfigurationManager().recreatePlayerEntity(this.playerEntity, 0, false);
            }
            break;
         case 2:
            this.playerEntity.getStatFile().s(this.playerEntity);
            break;
         case 3:
            this.playerEntity.triggerAchievement(AchievementList.openInventory);
      }
   }

   @Override
   public void processCloseWindow(C0DPacketCloseWindow var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.closeContainer();
   }

   @Override
   public void processClickWindow(C0EPacketClickWindow var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      if (this.playerEntity.openContainer.windowId == var1.getWindowId() && this.playerEntity.openContainer.getCanCraft(this.playerEntity)) {
         if (this.playerEntity.isSpectator()) {
            ArrayList var3 = Lists.newArrayList();

            for (int var4 = 0; var4 < this.playerEntity.openContainer.inventorySlots.size(); var4++) {
               var3.add(((Slot)this.playerEntity.openContainer.inventorySlots.get(var4)).getStack());
            }

            this.playerEntity.updateCraftingInventory(this.playerEntity.openContainer, var3);
         } else {
            ItemStack var6 = this.playerEntity.openContainer.slotClick(var1.getSlotId(), var1.getUsedButton(), var1.getMode(), this.playerEntity);
            if (ItemStack.areItemStacksEqual(var1.getClickedItem(), var6)) {
               this.playerEntity.playerNetServerHandler.sendPacket(new S32PacketConfirmTransaction(var1.getWindowId(), var1.getActionNumber(), true));
               this.playerEntity.isChangingQuantityOnly = true;
               this.playerEntity.openContainer.detectAndSendChanges();
               this.playerEntity.updateHeldItem();
               this.playerEntity.isChangingQuantityOnly = false;
            } else {
               this.j.addKey(this.playerEntity.openContainer.windowId, var1.getActionNumber());
               this.playerEntity.playerNetServerHandler.sendPacket(new S32PacketConfirmTransaction(var1.getWindowId(), var1.getActionNumber(), false));
               this.playerEntity.openContainer.setCanCraft(this.playerEntity, false);
               ArrayList var7 = Lists.newArrayList();

               for (int var5 = 0; var5 < this.playerEntity.openContainer.inventorySlots.size(); var5++) {
                  var7.add(((Slot)this.playerEntity.openContainer.inventorySlots.get(var5)).getStack());
               }

               this.playerEntity.updateCraftingInventory(this.playerEntity.openContainer, var7);
            }
         }
      }
   }

   @Override
   public void processEnchantItem(C11PacketEnchantItem var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      if (this.playerEntity.openContainer.windowId == var1.getWindowId()
         && this.playerEntity.openContainer.getCanCraft(this.playerEntity)
         && !this.playerEntity.isSpectator()) {
         this.playerEntity.openContainer.enchantItem(this.playerEntity, var1.getButton());
         this.playerEntity.openContainer.detectAndSendChanges();
      }
   }

   @Override
   public void processCreativeInventoryAction(C10PacketCreativeInventoryAction var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      if (this.playerEntity.theItemInWorldManager.isCreative()) {
         boolean var3 = var1.getSlotId() < 0;
         ItemStack var4 = var1.getStack();
         if (var4 != null && var4.hasTagCompound() && var4.getTagCompound().hasKey("BlockEntityTag", 10)) {
            NBTTagCompound var5 = var4.getTagCompound().getCompoundTag("BlockEntityTag");
            if (var5.hasKey("x") && var5.hasKey("y") && var5.hasKey("z")) {
               BlockPos var6 = new BlockPos(var5.getInteger("x"), var5.getInteger("y"), var5.getInteger("z"));
               TileEntity var7 = this.playerEntity.worldObj.getTileEntity(var6);
               if (var7 != null) {
                  NBTTagCompound var8 = new NBTTagCompound();
                  var7.writeToNBT(var8);
                  var8.removeTag("x");
                  var8.removeTag("y");
                  var8.removeTag("z");
                  var4.setTagInfo("BlockEntityTag", var8);
               }
            }
         }

         boolean var9 = var1.getSlotId() >= 1 && var1.getSlotId() < 36 + InventoryPlayer.getHotbarSize();
         boolean var10 = var4 == null || var4.getItem() != null;
         boolean var11 = var4 == null || var4.getMetadata() >= 0 && var4.stackSize <= 64 && var4.stackSize > 0;
         if (var9 && var10 && var11) {
            if (var4 == null) {
               this.playerEntity.inventoryContainer.putStackInSlot(var1.getSlotId(), (ItemStack)null);
            } else {
               this.playerEntity.inventoryContainer.putStackInSlot(var1.getSlotId(), var4);
            }

            this.playerEntity.inventoryContainer.setCanCraft(this.playerEntity, true);
         } else if (var3 && var10 && var11 && this.itemDropThreshold < 200) {
            this.itemDropThreshold += 20;
            EntityItem var12 = this.playerEntity.dropPlayerItemWithRandomChoice(var4, true);
            if (var12 != null) {
               var12.setAgeToCreativeDespawnTime();
            }
         }
      }
   }

   @Override
   public void processConfirmTransaction(C0FPacketConfirmTransaction var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      Short var2 = (Short)this.j.lookup(this.playerEntity.openContainer.windowId);
      if (var2 != null
         && var1.getUid() == var2
         && this.playerEntity.openContainer.windowId == var1.getWindowId()
         && !this.playerEntity.openContainer.getCanCraft(this.playerEntity)
         && !this.playerEntity.isSpectator()) {
         this.playerEntity.openContainer.setCanCraft(this.playerEntity, true);
      }
   }

   @Override
   public void processUpdateSign(C12PacketUpdateSign var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      WorldServer var3 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      BlockPos var4 = var1.getPosition();
      if (var3.isBlockLoaded(var4)) {
         if (!(var3.getTileEntity(var4) instanceof TileEntitySign var6)) {
            return;
         }

         if (!var6.getIsEditable() || var6.getPlayer() != this.playerEntity) {
            this.serverController.logWarning("Player " + this.playerEntity.getName() + " just tried to change non-editable sign");
            return;
         }

         IChatComponent[] var7 = var1.getLines();

         for (int var8 = 0; var8 < var7.length; var8++) {
            var6.signText[var8] = new ChatComponentText(EnumChatFormatting.getTextWithoutFormattingCodes(var7[var8].getUnformattedText()));
         }

         var6.markDirty();
         var3.markBlockForUpdate(var4);
      }
   }

   @Override
   public void processKeepAlive(C00PacketKeepAlive var1) {
      if (var1.getKey() == this.f) {
         int var2 = (int)(this.currentTimeMillis() - this.lastPingTime);
         this.playerEntity.ping = (this.playerEntity.ping * 3 + var2) / 4;
      }
   }

   public long currentTimeMillis() {
      return System.nanoTime() / 1000000L;
   }

   @Override
   public void processPlayerAbilities(C13PacketPlayerAbilities var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.capabilities.isFlying = var1.c() && this.playerEntity.capabilities.allowFlying;
   }

   @Override
   public void processTabComplete(C14PacketTabComplete var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      ArrayList var3 = Lists.newArrayList();

      for (String var5 : client.util.DecompilerRuntime.<String>asIterable(this.serverController.getTabCompletions(this.playerEntity, var1.getMessage(), var1.getTargetBlock()))) {
         var3.add(var5);
      }

      this.playerEntity.playerNetServerHandler.sendPacket(new S3APacketTabComplete((String[]) var3.toArray(new String[var3.size()])));
   }

   @Override
   public void processClientSettings(C15PacketClientSettings var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.handleClientSettings(var1);
   }

   @Override
   public void processVanilla250Packet(C17PacketCustomPayload var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.playerEntity.getServerForPlayer());
      if ("MC|BEdit".equals(var1.getChannelName())) {
         PacketBuffer var45 = new PacketBuffer(Unpooled.wrappedBuffer(var1.getBufferData()));

         try {
            ItemStack var50 = var45.readItemStackFromBuffer();
            if (var50 == null) {
               return;
            }

            if (!ItemWritableBook.isNBTValid(var50.getTagCompound())) {
               throw new IOException("Invalid book tag!");
            }

            ItemStack var53 = this.playerEntity.inventory.getCurrentItem();
            if (var53 == null) {
               return;
            }

            if (var50.getItem() == Items.writable_book && var50.getItem() == var53.getItem()) {
               var53.setTagInfo("pages", var50.getTagCompound().getTagList("pages", 8));
            }
         } catch (Exception var37) {
            logger.error("Couldn't handle book info", var37);
            return;
         } finally {
            var45.release();
         }
      } else if ("MC|BSign".equals(var1.getChannelName())) {
         PacketBuffer var44 = new PacketBuffer(Unpooled.wrappedBuffer(var1.getBufferData()));

         try {
            ItemStack var49 = var44.readItemStackFromBuffer();
            if (var49 == null) {
               return;
            }

            if (!ItemEditableBook.validBookTagContents(var49.getTagCompound())) {
               throw new IOException("Invalid book tag!");
            }

            ItemStack var52 = this.playerEntity.inventory.getCurrentItem();
            if (var52 == null) {
               return;
            }

            if (var49.getItem() == Items.written_book && var52.getItem() == Items.writable_book) {
               var52.setTagInfo("author", new NBTTagString(this.playerEntity.getName()));
               var52.setTagInfo("title", new NBTTagString(var49.getTagCompound().getString("title")));
               var52.setTagInfo("pages", var49.getTagCompound().getTagList("pages", 8));
               var52.setItem(Items.written_book);
            }
         } catch (Exception var39) {
            logger.error("Couldn't sign book", var39);
            return;
         } finally {
            var44.release();
         }
      } else {
         if ("MC|TrSel".equals(var1.getChannelName())) {
            try {
               int var3 = var1.getBufferData().readInt();
               Container var4 = this.playerEntity.openContainer;
               if (var4 instanceof ContainerMerchant) {
                  ((ContainerMerchant)var4).setCurrentRecipeIndex(var3);
               }
            } catch (Exception var36) {
               logger.error("Couldn't select trade", var36);
            }
         } else if ("MC|AdvCdm".equals(var1.getChannelName())) {
            if (!this.serverController.isCommandBlockEnabled()) {
               this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.notEnabled", new Object[0]));
            } else if (this.playerEntity.canCommandSenderUseCommand(2, "") && this.playerEntity.capabilities.isCreativeMode) {
               PacketBuffer var41 = var1.getBufferData();

               try {
                  byte var46 = var41.readByte();
                  CommandBlockLogic var5 = null;
                  if (var46 == 0) {
                     TileEntity var6 = this.playerEntity.worldObj.getTileEntity(new BlockPos(var41.readInt(), var41.readInt(), var41.readInt()));
                     if (var6 instanceof TileEntityCommandBlock) {
                        var5 = ((TileEntityCommandBlock)var6).getCommandBlockLogic();
                     }
                  } else if (var46 == 1) {
                     Entity var54 = this.playerEntity.worldObj.getEntityByID(var41.readInt());
                     if (var54 instanceof EntityMinecartCommandBlock) {
                        var5 = ((EntityMinecartCommandBlock)var54).getCommandBlockLogic();
                     }
                  }

                  String var55 = var41.readStringFromBuffer(var41.readableBytes());
                  boolean var7 = var41.readBoolean();
                  if (var5 != null) {
                     var5.setCommand(var55);
                     var5.setTrackOutput(var7);
                     if (!var7) {
                        var5.setLastOutput((IChatComponent)null);
                     }

                     var5.updateCommand();
                     this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.setCommand.success", new Object[]{var55}));
                  }
               } catch (Exception var34) {
                  logger.error("Couldn't set command block", var34);
               } finally {
                  var41.release();
               }
            } else {
               this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.notAllowed", new Object[0]));
            }
         } else if ("MC|Beacon".equals(var1.getChannelName())) {
            if (this.playerEntity.openContainer instanceof ContainerBeacon) {
               try {
                  PacketBuffer var42 = var1.getBufferData();
                  int var47 = var42.readInt();
                  int var51 = var42.readInt();
                  ContainerBeacon var56 = (ContainerBeacon)this.playerEntity.openContainer;
                  Slot var57 = var56.getSlot(0);
                  if (var57.getHasStack()) {
                     var57.decrStackSize(1);
                     IInventory var8 = var56.N();
                     var8.setField(1, var47);
                     var8.setField(2, var51);
                     var8.markDirty();
                  }
               } catch (Exception var33) {
                  logger.error("Couldn't set beacon", var33);
               }
            }
         } else if ("MC|ItemName".equals(var1.getChannelName()) && this.playerEntity.openContainer instanceof ContainerRepair var43) {
            if (var1.getBufferData() != null && var1.getBufferData().readableBytes() >= 1) {
               String var48 = ChatAllowedCharacters.filterAllowedCharacters(var1.getBufferData().readStringFromBuffer(32767));
               if (var48.length() <= 30) {
                  var43.updateItemName(var48);
               }
            } else {
               var43.updateItemName("");
            }
         }
      }
   }
}
