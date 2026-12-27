package exhibition.module.impl.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MoveEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.event.RenderGuiEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.ChatUtil;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.HypixelUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer$C06PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S45PacketTitle$Type;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class FreecamTP extends Module {
   public Vec3 vec3 = null;
   public List pathPositions = new ArrayList();
   public int state = -1;
   public int countdownTicks = 60;
   public Setting tpback = new Setting("TPBACK", false);

   public FreecamTP(ModuleInfo var1) {
      super(var1);

      try {
         this.isSetting(this.tpback);
      } catch (Exception var3) {
         var3.printStackTrace();
      }

   }

   public void onDisable() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (this.state == 2) {
            if (!(Boolean)this.tpback.getValue()) {
               mc.thePlayer.setPositionAndUpdate(mc.thePlayer.posX, mc.thePlayer.posY + 1.0013359791121417, mc.thePlayer.posZ);
               mc.thePlayer.onGround = false;
            }

            NotificationManager.getInstance().postTyped("Stopped Teleporting.", "Re-enable to teleport again.", NotificationType.notificationType_4);
            this.pathPositions.clear();
            this.state = -1;
         } else {
            if ((Boolean)this.tpback.getValue()) {
               if (this.state == 1) {
                  this.state = 2;
                  NotificationManager.getInstance().postTyped("Path Set.", "Waiting for death.", NotificationType.notificationType_4);
                  this.toggle();
               }
            } else if (this.state == 1) {
               this.state = 2;
               NotificationManager.getInstance().postTyped("Path Set.", "Waiting to teleport.", NotificationType.notificationType_4);
               mc.thePlayer.setPositionAndUpdate(this.vec3.k(), this.vec3.u(), this.vec3.j());
               this.toggle();
            }

         }
      } else {
         this.state = -1;
      }
   }

   public void onEnable() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (!HypixelUtil.isOnHypixel()) {
            NotificationManager.getInstance().postTyped("Hypixel Only", "You can only FreecamTP on Hypixel.", NotificationType.notificationType);
            this.state = -1;
            this.toggle();
         } else {
            if (this.state == 2 && (Boolean)this.tpback.getValue()) {
               ChatUtil.sendClientMessage("EEEEEE");
            }

            if (this.state <= 0) {
               if ((Boolean)this.tpback.getValue()) {
                  this.pathPositions.clear();
                  this.state = 1;
                  this.pathPositions.add(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + (double)0.42F, mc.thePlayer.posZ));
                  mc.thePlayer.setPositionAndUpdate(mc.thePlayer.posX, mc.thePlayer.posY + (double)0.42F, mc.thePlayer.posZ);
               } else {
                  this.state = 0;
                  this.countdownTicks = 112;
               }
            }

         }
      } else {
         this.state = -1;
      }
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerMotionEvent.class, MoveEvent.class, RenderGuiEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof RenderGuiEvent && this.state < 3) {
            ScaledResolution var3 = new ScaledResolution(mc);
            double var4 = var3.getScaledWidth_double() / (double)2.0F;
            double var6 = var3.getScaledHeight_double() / (double)2.0F - (double)30.0F;
            if ((Boolean)this.tpback.getValue()) {
               return;
            }

            byte var8 = 80;
            double var9 = (double)var8 / (double)2.0F;
            RenderUtil.drawBorderedRect(var4 - var9, var6 - (double)2.0F, var4 + var9, var6 + (double)2.0F, (double)1.0F, ColorUtil.grayscale(0, 100), ColorUtil.grayscale(0, 150));
            float var11 = (float)this.countdownTicks;
            float var12 = var11 + 1.0F;
            float var13 = var12 + (var11 - var12) * mc.timer.renderPartialTicks;
            double var14 = (double)(var8 - 2) * Math.max(Math.min((double)var13 / (double)120.0F, (double)1.0F), (double)0.0F);
            RenderUtil.drawRectImmediate(var4 - var9 + (double)1.0F, var6 - (double)1.0F, var4 - var9 + (double)1.0F + var14, var6 + (double)1.0F, ColorPalette.colorRGBA_7.toArgb());
         }

         if (var1 instanceof Render3DEvent) {
            if (this.pathPositions.size() < 2) {
               return;
            }

            RenderUtil.begin3D();
            GL11.glColor4f(0.0F, 1.0F, 0.0F, 0.75F);
            GL11.glLineWidth(5.0F);
            GL11.glBegin(3);

            for(Vec3 var37 : client.util.DecompilerRuntime.<Vec3>asIterable(this.pathPositions)) {
               double var5 = var37.k() - RenderManager.P;
               double var7 = var37.u() - RenderManager.g;
               double var56 = var37.j() - RenderManager.m;
               GL11.glVertex3d(var5, var7, var56);
            }

            GL11.glEnd();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderUtil.end3D();
         }

         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var34 = (PlayerMotionEvent)var1.getEvent();
            if (var34.isPost()) {
               return;
            }

            if (this.state == 0) {
               this.setText("");
               if (!(Boolean)this.tpback.getValue()) {
                  if (mc.thePlayer.posY % (double)0.015625F == (double)0.0F) {
                     PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 5.3424E-4, mc.thePlayer.posZ, true));
                  }

                  double[] var42 = new double[]{(double)0.42F, 0.7531999805212024, 1.0013359791121417};

                  for(double var55 : var42) {
                     PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + var55, mc.thePlayer.posZ, false));
                  }
               }

               this.vec3 = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
               this.pathPositions.clear();
               this.state = 1;
               var34.setCancelled(true);
               return;
            }

            if (this.state == 1) {
               --this.countdownTicks;
               this.setText(String.valueOf((Boolean)this.tpback.getValue() ? this.pathPositions.size() : this.pathPositions.size() + " " + this.countdownTicks));
               if (mc.thePlayer.posX != mc.thePlayer.lastTickPosX || mc.thePlayer.posY != mc.thePlayer.lastTickPosY || mc.thePlayer.posZ != mc.thePlayer.lastTickPosZ) {
                  Vec3 var41 = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
                  this.pathPositions.add(var41);
               }

               var34.setCancelled(true);
               PacketUtil.processPacket(new C03PacketPlayer(false));
               return;
            }

            if (this.pathPositions.size() == 0) {
               NotificationManager.getInstance().postNotification("Canceled Teleport", "Not enough positions to teleport.", 1000L, NotificationType.notificationType);
               this.state = -1;
               this.toggle();
               return;
            }

            if (this.state == 2) {
               --this.countdownTicks;
               this.setText("Waiting " + this.pathPositions.size());
               if (!(Boolean)this.tpback.getValue()) {
                  var34.setCancelled(true);
                  if (this.countdownTicks % 20 == 0) {
                     PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 1.0013359791121417, mc.thePlayer.posZ, false));
                  } else {
                     PacketUtil.processPacket(new C03PacketPlayer(false));
                  }

                  if (this.countdownTicks < 0) {
                     NotificationManager.getInstance().postNotification("Canceled Teleport", "Took too long to find a path.", 1000L, NotificationType.notificationType);
                     this.state = -1;
                     this.toggle();
                     return;
                  }
               }
            }

            if (this.state == 3 && !(Boolean)this.tpback.getValue()) {
               var34.setCancelled(true);
               PacketUtil.processPacket(new C03PacketPlayer(false));
               int var40 = 0;
               double var45 = mc.thePlayer.posX;
               double var52 = mc.thePlayer.posY;
               double var58 = mc.thePlayer.posZ;

               for(Vec3 var61 : client.util.DecompilerRuntime.<Vec3>asIterable(this.pathPositions)) {
                  PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var45 = var61.xCoord, var52 = var61.yCoord, var58 = var61.zCoord, var40 % 7 == 0));
                  ++var40;
               }

               mc.thePlayer.setPositionAndUpdate(var45, var52, var58);
               this.state = -1;
               this.toggle();
               return;
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var35 = (PacketEvent)var1.getEvent();
            Packet var38 = var35.getPacket();
            if (var38 instanceof S08PacketPlayerPosLook) {
               S08PacketPlayerPosLook var43 = (S08PacketPlayerPosLook)var38;
               if (!(Boolean)this.tpback.getValue() && this.state == 2) {
                  NotificationManager.getInstance().postNotification("Teleporting", "Teleporting to position.", 1000L, NotificationType.notificationType_4);
                  PacketUtil.processPacket(new C03PacketPlayer$C06PacketPlayerPosLook(var43.getX(), var43.getY(), var43.getZ(), var43.getYaw(), var43.getPitch(), false));
                  this.state = 3;
                  var1.setCancelled(true);
               }

               if ((Boolean)this.tpback.getValue() && this.state == 3) {
                  var1.setCancelled(true);
                  PacketUtil.processPacket(new C03PacketPlayer$C06PacketPlayerPosLook(var43.getX(), var43.getY(), var43.getZ(), var43.getYaw(), var43.getPitch(), false));
                  mc.thePlayer.setPositionAndUpdate(var43.getX(), var43.getY(), var43.getZ());
                  Vec3 var47 = (Vec3)this.pathPositions.get(0);
                  double var51 = var43.getX();
                  double var57 = var43.getZ();
                  double var59 = var47.k();
                  double var62 = var47.u();
                  double var15 = var47.j();
                  PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var43.getX(), var62, var43.getZ(), false));
                  int var17 = 0;
                  double var18 = var59 - var51;
                  double var20 = var15 - var57;
                  double var22;
                  if (var20 < (double)0.0F && var18 < (double)0.0F) {
                     var22 = (double)90.0F + Math.toDegrees(Math.atan(var20 / var18));
                  } else if (var20 < (double)0.0F && var18 > (double)0.0F) {
                     var22 = (double)-90.0F + Math.toDegrees(Math.atan(var20 / var18));
                  } else {
                     var22 = Math.toDegrees(-Math.atan(var18 / var20));
                  }

                  float var24 = MathHelper.wrapAngleTo180_float(-(0.0F - (float)var22));

                  while(Math.hypot(var18, var20) > (double)2.0F) {
                     double var25 = Math.hypot(var18, var20);
                     double var27 = Math.min((double)3.5F, var25);
                     double var29 = Math.cos(Math.toRadians((double)(var24 + 90.0F)));
                     double var31 = Math.sin(Math.toRadians((double)(var24 + 90.0F)));
                     var51 += var27 * var29;
                     var57 += var27 * var31;
                     var18 = var59 - var51;
                     var20 = var15 - var57;
                     PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var51, var62, var57, var17 % 7 == 0));
                     ++var17;
                     if (var17 > 1000) {
                        ChatUtil.sendClientMessage("BRUH?");
                        break;
                     }
                  }

                  double var63 = var47.k();
                  double var64 = var47.u();
                  double var65 = var47.j();

                  for(Vec3 var32 : client.util.DecompilerRuntime.<Vec3>asIterable(this.pathPositions)) {
                     PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var63 = var32.xCoord, var64 = var32.yCoord, var65 = var32.zCoord, false));
                     ++var17;
                  }

                  PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var63, var64 + (double)0.42F, var65, false));
                  PacketUtil.processPacket(new C03PacketPlayer(false));
                  mc.thePlayer.setPositionAndUpdate(var63, var64, var65);
                  this.state = 2;
                  ChatUtil.sendClientMessage("§a§lTeleported. Waiting for death again.");
               }
            }

            if (var38 instanceof S45PacketTitle) {
               S45PacketTitle var44 = (S45PacketTitle)var38;
               if (var44.getType().equals(S45PacketTitle$Type.TITLE)) {
                  String var48 = var44.getMessage().getUnformattedText();
                  if (var48.equals("YOU DIED") && (Boolean)this.tpback.getValue() && this.state == 2) {
                     ChatUtil.sendClientMessage("§a§lSHOULD TELEPORT");
                     this.state = 3;
                  }
               }
            }
         }

         if (var1 instanceof MoveEvent) {
            MoveEvent var36 = (MoveEvent)var1.getEvent();
            if (this.state == 0) {
               var36.computeMoveEvent(mc.thePlayer.motionX = (double)0.0F);
               var36.computeMoveEvent_2(mc.thePlayer.motionY = (double)0.0F);
               var36.computeMoveEvent_3(mc.thePlayer.motionZ = (double)0.0F);
               return;
            }

            if (this.state < 2) {
               double var39 = (Boolean)this.tpback.getValue() ? (double)4.0F : (double)5.0F;
               if (mc.thePlayer.movementInput.jump) {
                  var36.computeMoveEvent_2(mc.thePlayer.motionY = var39 / (double)2.0F);
               } else if (mc.thePlayer.movementInput.sneak) {
                  var36.computeMoveEvent_2(mc.thePlayer.motionY = -var39 / (double)2.0F);
               } else {
                  var36.computeMoveEvent_2(mc.thePlayer.motionY = (double)0.0F);
               }

               double var49 = (double)mc.thePlayer.movementInput.moveForward;
               double var54 = (double)mc.thePlayer.movementInput.moveStrafe;
               float var10 = mc.thePlayer.rotationYaw;
               if (var49 == (double)0.0F && var54 == (double)0.0F) {
                  var36.computeMoveEvent((double)0.0F);
                  var36.computeMoveEvent_3((double)0.0F);
               } else {
                  var36.computeMoveEvent((double)((float)(-(Math.sin((double)mc.thePlayer.computeMovementYawRadians(var10)) * var39))));
                  var36.computeMoveEvent_3((double)((float)(Math.cos((double)mc.thePlayer.computeMovementYawRadians(var10)) * var39)));
               }
            }

            if (this.state > 1 && !(Boolean)this.tpback.getValue()) {
               var36.computeMoveEvent((double)0.0F);
               var36.computeMoveEvent_2(mc.thePlayer.motionY = (double)0.0F);
               var36.computeMoveEvent_3((double)0.0F);
            }
         }

      } else {
         this.state = -1;
      }
   }
}
