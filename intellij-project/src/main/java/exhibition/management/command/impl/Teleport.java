package exhibition.management.command.impl;

import client.command.Command;
import client.event.Event;
import client.event.EventBus;
import client.event.EventListener;
import client.event.EventSubscribe;
import client.event.MoveEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.management.NotificationType;
import client.network.PacketUtil;
import client.util.ChatUtil;
import client.util.RotationUtil;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.HypixelUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer$C06PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

public class Teleport extends Command implements EventListener {
   public static boolean teleportActive;
   public static boolean cancelRequested;
   public EntityPlayer entityPlayer = null;
   public boolean alternateMode = false;
   public double targetX;
   public double targetZ;
   public double maxHeight;
   public int stage = 0;
   public int ticksRemaining = 60;

   public Teleport(String[] var1, String var2) {
      super(var1, var2);
      cancelRequested = false;
   }

   public void execute(String[] var1) {
      if (var1 == null || var1.length != 1 && var1.length != 2 && var1.length != 3 && var1.length != 4) {
         if (teleportActive && !cancelRequested) {
            cancelRequested = true;
         }

         this.showUsage();
      } else if (this.mc.getIntegratedServer() == null && HypixelUtil.isOnHypixel()) {
         if (!this.mc.thePlayer.onGround) {
            NotificationManager.getInstance().postTyped("Must be on ground", "You must be on ground to use Teleport.", NotificationType.notificationType);
         } else if (!this.mc.thePlayer.isAllowEdit() && !HypixelUtil.isScoreboardTitleContaining("HOUSING")) {
            NotificationManager.getInstance().postTyped("Cannot use here", "You must be in game to use Teleport.", NotificationType.notificationType);
         } else if (this.stage == 0 && !teleportActive) {
            this.alternateMode = false;
            this.maxHeight = (double)50.0F;
            this.entityPlayer = null;
            if (var1.length == 1) {
               String var8 = var1[0];

               for(Entity var9 : client.util.DecompilerRuntime.<Entity>asIterable(this.mc.theWorld.getLoadedEntityList())) {
                  if (var9 instanceof EntityPlayer && var9.getName().equalsIgnoreCase(var8)) {
                     this.entityPlayer = (EntityPlayer)var9;
                     this.stage = 0;
                     EventBus.processEventListener(this);
                     teleportActive = true;
                     return;
                  }
               }

               if (var8.equalsIgnoreCase("cancel") && teleportActive && !cancelRequested) {
                  cancelRequested = true;
               } else {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §f" + var1[0] + "§c does not exist.");
                  this.showUsage();
               }
            } else {
               try {
                  double var3 = Double.parseDouble(var1[0]);
                  double var5 = Double.parseDouble(var1[1]);
                  if (var1.length == 3) {
                     this.maxHeight = Math.max((double)9.0F, Double.parseDouble(var1[2]));
                  }

                  this.targetX = var3;
                  this.targetZ = var5;
                  this.entityPlayer = null;
                  this.stage = 0;
                  teleportActive = true;
                  EventBus.processEventListener(this);
               } catch (Exception var7) {
                  this.showUsage();
               }
            }
         } else {
            NotificationManager.getInstance().postTyped("Already Teleporting", "Disabled as Teleport is teleporting.", NotificationType.notificationType_2);
         }
      } else {
         NotificationManager.getInstance().postTyped("Hypixel Only", "You must be on Hypixel to use Teleport.", NotificationType.notificationType);
      }
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerMotionEvent.class, MoveEvent.class}
   )
   public void onEvent(Event var1) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && !cancelRequested) {
         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
            if (var3.isPost()) {
               return;
            }

            if (this.entityPlayer != null && !this.mc.theWorld.getLoadedEntityList().contains(this.entityPlayer)) {
               NotificationManager.getInstance().postNotification("Canceled Teleport", this.entityPlayer.getName() + " does no longer exist.", 1000L, NotificationType.notificationType_3);
               EventBus.processEventListener_2(this);
               teleportActive = false;
               this.entityPlayer = null;
               this.stage = 0;
               return;
            }

            if (this.stage == 0) {
               return;
            }

            if (this.stage == 1) {
               --this.ticksRemaining;
               var3.setCancelled(true);
               if (this.ticksRemaining % 20 == 0) {
                  PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(this.mc.thePlayer.posX, this.mc.thePlayer.posY + 1.0013359791121417, this.mc.thePlayer.posZ, false));
               } else {
                  PacketUtil.processPacket(new C03PacketPlayer(false));
               }

               if (this.ticksRemaining < 0) {
                  NotificationManager.getInstance().postNotification("Canceled Teleport", "Took too long to teleport.", 1000L, NotificationType.notificationType_3);
                  EventBus.processEventListener_2(this);
                  teleportActive = false;
                  this.entityPlayer = null;
                  this.stage = 0;
                  return;
               }
            }

            if (this.stage == 2) {
               var3.setCancelled(true);
               double var27 = (double)8.5F;

               for(double var6 = this.maxHeight; var27 < var6; var27 += (double)0.42F) {
                  PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(this.mc.thePlayer.posX, this.mc.thePlayer.posY + var27, this.mc.thePlayer.posZ, false));
               }

               double var8 = this.mc.thePlayer.posX;
               double var10 = this.mc.thePlayer.posZ;
               int var12 = 0;
               if (this.entityPlayer != null) {
                  this.targetX = this.entityPlayer.posX;
                  this.targetZ = this.entityPlayer.posZ;
                  this.entityPlayer = null;
               }

               double var13 = this.targetX - var8;
               double var15 = this.targetZ - var10;
               float var17 = RotationUtil.getYawDeltaTo(this.targetX, this.targetZ, 0.0F);

               while(Math.hypot(var13, var15) > (double)2.0F) {
                  double var18 = Math.hypot(var13, var15);
                  double var20 = Math.min((double)9.0F, var18);
                  double var22 = Math.cos(Math.toRadians((double)(var17 + 90.0F)));
                  double var24 = Math.sin(Math.toRadians((double)(var17 + 90.0F)));
                  var8 += var20 * var22;
                  var10 += var20 * var24;
                  var13 = this.targetX - var8;
                  var15 = this.targetZ - var10;
                  PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var8, this.mc.thePlayer.posY + var27, var10, var12 % 7 == 0));
                  ++var12;
                  if (var12 > 1000) {
                     break;
                  }
               }

               this.mc.thePlayer.setPositionAndUpdate(var8, this.mc.thePlayer.posY + var27, var10);
               this.stage = 3;
               this.ticksRemaining = 5;
               return;
            }

            if (this.stage == 3) {
               --this.ticksRemaining;
               if (this.ticksRemaining <= 0) {
                  EventBus.processEventListener_2(this);
                  teleportActive = false;
                  this.stage = 0;
                  return;
               }
            }
         }

         PacketEvent var26 = (PacketEvent)var1.getEvent();
         Packet var4 = var26.getPacket();
         if (var4 instanceof C03PacketPlayer && this.stage == 0) {
            NotificationManager.getInstance().postNotification("Teleporting", "Teleporting to " + (this.entityPlayer != null ? this.entityPlayer.getName() : this.targetX + " " + this.targetZ), 1000L, NotificationType.notificationType_4);
            if (this.entityPlayer != null) {
               this.targetX = this.entityPlayer.posX;
               this.targetZ = this.entityPlayer.posZ;
               this.entityPlayer = null;
            }

            var26.setPacket(new C03PacketPlayer$C04PacketPlayerPosition(this.targetX, this.mc.thePlayer.posY - (double)3.0F, this.targetZ, false));
            EventBus.processEventListener_2(this);
            teleportActive = false;
            this.entityPlayer = null;
            this.stage = 0;
         } else {
            if (var4 instanceof S08PacketPlayerPosLook && this.stage == 1) {
               S08PacketPlayerPosLook var5 = (S08PacketPlayerPosLook)var4;
               NotificationManager.getInstance().postNotification("Teleporting", "Teleporting to " + (this.entityPlayer != null ? this.entityPlayer.getName() : this.targetX + " " + this.targetZ), 1000L, NotificationType.notificationType_4);
               PacketUtil.processPacket(new C03PacketPlayer$C06PacketPlayerPosLook(var5.getX(), var5.getY(), var5.getZ(), var5.getYaw(), var5.getPitch(), false));
               this.stage = 2;
               var1.setCancelled(true);
            }

            if (var1 instanceof MoveEvent) {
               MoveEvent var28 = (MoveEvent)var1.getEvent();
               var28.computeMoveEvent((double)0.0F);
               if (this.stage > 1) {
                  var28.computeMoveEvent_2(this.mc.thePlayer.motionY = (double)0.0F);
               }

               var28.computeMoveEvent_3((double)0.0F);
            }

         }
      } else {
         cancelRequested = false;
         NotificationManager.getInstance().postNotification("Canceled Teleport", "Teleportation has been cancelled.", 1000L, NotificationType.notificationType_3);
         EventBus.processEventListener_2(this);
         teleportActive = false;
         this.entityPlayer = null;
         this.stage = 0;
      }
   }

   public String getHow() {
      return "<player name> OR <x> <z> [height]";
   }
}
