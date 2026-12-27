package exhibition.module.impl.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.MoveEvent;
import client.event.MovementEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.RenderGuiEvent;
import client.event.WorldLoadEvent;
import client.management.NotificationType;
import client.management.SettingGroup;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.movement.Scaffold;
import client.network.PacketUtil;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.ModeSetting;
import client.util.MoveHelperUtil;
import client.util.RenderUtil;
import client.util.Setting;
import com.viaversion.viabackwards.protocol.v1_19to1_18_2.Protocol1_19To1_18_2;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_18_2to1_19.packet.ServerboundPackets1_19;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.Timer;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer$C05PacketPlayerLook;
import net.minecraft.network.play.client.C03PacketPlayer$C06PacketPlayerPosLook;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;

public class Fly extends Module {
   public String speedKey = "SPEED";
   public String modeKey = "MODE";
   public String blorpKey = "BLORP";
   public String timerKey = "TIMER";
   public Setting lagExploit = new Setting("LAG-EXPLOIT", false, "Silently lag exploits before flying. May be patched.");
   public Setting choke = new Setting("CHOKE", false, "Blinks your entire flight. (Non Blorp only)");
   public Setting targetstrafe = new Setting("TARGETSTRAFE", false, "Target Strafes around players.");
   public Setting pearl = new Setting("PEARL", true);
   public Setting fireball = new Setting("FIREBALL", true);
   public Timer timer = new Timer();
   public Timer timer_2 = new Timer();
   public Timer timer_3 = new Timer();
   public double groundY;
   public double startY;
   public double traveledDistance;
   public Queue queue = new ConcurrentLinkedQueue();
   public Queue queue_2 = new ConcurrentLinkedQueue();
   public Deque deque = new ConcurrentLinkedDeque();
   public static final Queue queue_3 = new LinkedList();
   public boolean usedExploit = false;
   public boolean previousAllowFlying;
   public boolean grimBlinkActive = false;
   public boolean grimLagActive = false;
   public int lagState;
   public int lagTicks;
   public int blorpTicks;
   public int timerBoostTicks;
   public int fastPhase;
   public int grimTicks = 0;
   public double fastSpeed;
   public double currentSpeed;
   public static boolean sentinelHeldItemChange;
   public static boolean sentinelUseEntity;
   public static boolean sentinelAnimation;
   public static boolean sentinelBlockPlace;
   public static boolean sentinelInventoryClick;
   public static boolean sentinelDigging;

   public Fly(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.blorpKey, new Setting(this.blorpKey, true, "Blorps you in a zorp at blips and chitz. (Hypixel Fly)"));
      this.settingMap.put(this.speedKey, new Setting(this.speedKey, (double)1.5F, "Movement speed.", (double)0.25F, (double)1.0F, (double)10.0F));
      this.settingMap.put(this.timerKey, new Setting(this.timerKey, 0, "Additional timer speed. 0 = no boost.", (double)0.25F, (double)0.0F, (double)3.0F));
      this.settingMap.put(this.modeKey, new Setting(this.modeKey, new ModeSetting("Fly Mode", "Motion", new String[]{"Vanilla", "Glide", "Fast", "Grim", "Sentinel"}), "Fly method."));
      this.isSetting(this.targetstrafe);
      this.isSetting(this.lagExploit);
      this.isSetting(this.choke);
      this.isSetting(new Setting("EXPLOITS", new SettingGroup("Exploits", new Setting[]{this.pearl, this.fireball})));
   }

   public static double getBaseMoveSpeed() {
      double var0 = 0.2875;
      if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
         int var2 = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
         var0 *= (double)1.0F + 0.2 * (double)(var2 + 1);
      }

      return var0;
   }

   public void computeGroundY() {
      double var2 = (double)1.0F;
      AxisAlignedBB var4 = mc.thePlayer.getEntityBoundingBox().p((double)0.0625F, (double)0.0625F, (double)0.0625F);

      for(this.groundY = (double)0.0F; this.groundY < mc.thePlayer.posY; this.groundY += var2) {
         AxisAlignedBB var5 = var4.offset((double)0.0F, -this.groundY, (double)0.0F);
         if (mc.theWorld.x(var5)) {
            if (var2 < (double)0.0625F) {
               break;
            }

            this.groundY -= var2;
            var2 /= (double)2.0F;
         }
      }

   }

   public void sendGroundScanPackets() {
      if (!(this.groundY > (double)300.0F)) {
         double var2 = mc.thePlayer.posY - this.groundY;
         if (!(var2 <= (double)0.0F)) {
            double var4 = mc.thePlayer.posY;

            while(var4 > var2) {
               if ((var4 -= (double)8.0F) < var2) {
                  var4 = var2;
               }

               C03PacketPlayer$C04PacketPlayerPosition var6 = new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, var4, mc.thePlayer.posZ, true);
               PacketUtil.processPacket_2(var6);
            }

            var4 = var2;

            while(var4 < mc.thePlayer.posY) {
               if ((var4 += (double)8.0F) > mc.thePlayer.posY) {
                  var4 = mc.thePlayer.posY;
               }

               C03PacketPlayer$C04PacketPlayerPosition var8 = new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, var4, mc.thePlayer.posZ, true);
               PacketUtil.processPacket_2(var8);
            }
         }
      }

   }

   public void sendBlorpPackets() {
      double var1 = mc.thePlayer.posX;
      double var3 = mc.thePlayer.posY;
      double var5 = mc.thePlayer.posZ;
      PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var1, var3 + (double)0.0625F, var5, false));
      PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var1, var3, var5, false));
      PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var1, var3 + (double)0.0625F, var5, false));
      PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(var1, var3, var5, true));
   }

   public double getHorizontalSpeed() {
      double var1 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
      double var3 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
      return Math.sqrt(var1 * var1 + var3 * var3);
   }

   public boolean isMovingInput() {
      return mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F;
   }

   public void onEnable() {
      this.grimTicks = 0;
      this.grimBlinkActive = this.grimLagActive = false;
      if (mc.thePlayer != null) {
         String var2 = ((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2();
         this.fastPhase = 0;
         this.fastSpeed = (double)0.0F;
         this.currentSpeed = (double)0.0F;
         if ((Boolean)this.lagExploit.getValue()) {
            if (!mc.thePlayer.onGround) {
               return;
            }

            this.lagTicks = 120;
            this.lagState = 0;
         }

         this.blorpTicks = 0;
         mc.timer.timerSpeed = 1.0F;
         this.startY = mc.thePlayer.posY;
         this.previousAllowFlying = mc.thePlayer.capabilities.allowFlying;
         Module[] var3 = new Module[]{(Module)Client.getModuleManager().getObjectForClass(Phase.class), (Module)Client.getModuleManager().getObjectForClass(Speed.class), (Module)Client.getModuleManager().getObjectForClass(LongJump.class), (Module)Client.getModuleManager().getObjectForClass(Scaffold.class)};
         boolean var4 = false;

         for(Module var8 : var3) {
            if (var8.isEnabled()) {
               var8.toggle();
               var4 = true;
            }
         }

         if (var4) {
            NotificationManager.getInstance().postNotification("Movement Check", "Disabled extra modules.", 1000L, NotificationType.notificationType);
         }

         if ((Boolean)((Setting)this.settingMap.get(this.blorpKey)).getValue()) {
            this.timerBoostTicks = 30;
         }

         this.clearQueues();
         if ((Boolean)this.pearl.getValue() || (Boolean)this.fireball.getValue()) {
            int var9 = -1;

            for(int var10 = 9; var10 < 45; ++var10) {
               if (mc.thePlayer.inventoryContainer.getSlot(var10).getHasStack()) {
                  boolean var12 = var10 < 36;
                  ItemStack var13 = mc.thePlayer.inventoryContainer.getSlot(var10).getStack();
                  if ((Boolean)this.pearl.getValue() && var13.getItem() instanceof ItemEnderPearl || (Boolean)this.pearl.getValue() && var13.getItem() instanceof ItemFireball) {
                     if (var12) {
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, var10, 5, 2, mc.thePlayer);
                        var9 = 5;
                     } else {
                        var9 = var10 - 36;
                     }
                     break;
                  }
               }
            }

            if (var9 != -1) {
               int var11 = mc.thePlayer.inventory.currentItem;
               mc.thePlayer.inventory.currentItem = var9;
               PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
               PacketUtil.processPacket(new C03PacketPlayer$C05PacketPlayerLook(mc.thePlayer.rotationYaw, 89.4F, mc.thePlayer.onGround));
               PacketUtil.processPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getCurrentItem()));
               mc.thePlayer.inventory.currentItem = var11;
               PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
               this.usedExploit = true;
            }
         }
      }

   }

   public void onDisable() {
      this.grimTicks = 0;
      this.grimBlinkActive = this.grimLagActive = false;

      while(!queue_3.isEmpty()) {
         PacketUtil.processPacket((Packet)queue_3.poll());
      }

      this.traveledDistance = (double)0.0F;
      if (mc.thePlayer != null) {
         this.blorpTicks = -1;
         mc.timer.timerSpeed = 1.0F;
         mc.thePlayer.capabilities.isFlying = false;
         mc.thePlayer.capabilities.allowFlying = this.previousAllowFlying;
         this.lagState = -1;
         this.lagTicks = 0;
         String var2 = ((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2();
         if (var2.equalsIgnoreCase("Fast") || var2.equalsIgnoreCase("Sentinel")) {
            mc.thePlayer.motionX = (double)0.0F;
            mc.thePlayer.motionZ = (double)0.0F;
            mc.thePlayer.motionY = (double)0.0F;
         }

         if ((Boolean)this.choke.getValue() && !(Boolean)((Setting)this.settingMap.get(this.blorpKey)).getValue()) {
            this.flushPackets();
         }
      }

   }

   public Category getCategory() {
      return Category.category_5;
   }

   public void flushPackets() {
      while(this.queue.peek() != null) {
         PacketUtil.processPacket((Packet)this.queue.poll());
      }

      while(this.queue_2.peek() != null) {
         PacketUtil.processPacket((Packet)this.queue_2.poll());
      }

      for(Packet var3 : client.util.DecompilerRuntime.<Packet>asIterable(this.deque)) {
         PacketUtil.processPacket(var3);
      }

      this.clearQueues();
   }

   public void clearQueues() {
      this.queue.clear();
      this.queue_2.clear();
      this.deque.clear();
   }

   public boolean isTargetStrafeActive() {
      return this.isEnabled() && (Boolean)this.targetstrafe.getValue();
   }

   @EventSubscribe(
      x = {MoveEvent.class, PacketEvent.class, RenderGuiEvent.class, PlayerMotionEvent.class, MovementEvent.class, WorldLoadEvent.class, MotionUpdateEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof RenderGuiEvent && (Boolean)this.lagExploit.getValue() && this.lagState < 2) {
            ScaledResolution var3 = new ScaledResolution(mc);
            double var4 = var3.getScaledWidth_double() / (double)2.0F;
            double var6 = var3.getScaledHeight_double() / (double)2.0F - (double)30.0F;
            byte var8 = 80;
            double var9 = (double)var8 / (double)2.0F;
            RenderUtil.drawBorderedRect(var4 - var9, var6 - (double)2.0F, var4 + var9, var6 + (double)2.0F, (double)1.0F, ColorUtil.grayscale(0, 100), ColorUtil.grayscale(0, 150));
            float var11 = (float)this.lagTicks;
            float var12 = var11 + 1.0F;
            float var13 = var12 + (var11 - var12) * mc.timer.renderPartialTicks;
            double var14 = (double)(var8 - 2) * Math.max(Math.min((double)var13 / (double)120.0F, (double)1.0F), (double)0.0F);
            RenderUtil.drawRectImmediate(var4 - var9 + (double)1.0F, var6 - (double)1.0F, var4 - var9 + (double)1.0F + var14, var6 + (double)1.0F, ColorPalette.colorRGBA_7.toArgb());
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var19 = (PacketEvent)var1.getEvent();
            Packet var21 = var19.getPacket();
            if (var21 instanceof C03PacketPlayer && (Boolean)this.choke.getValue()) {
               this.queue.add(var21);
               var1.setCancelled(true);
            }

            String var5 = ((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2();
            if (var5.equalsIgnoreCase("Sentinel")) {
               if (var21 instanceof C09PacketHeldItemChange) {
                  sentinelHeldItemChange = true;
               } else if (var21 instanceof C0APacketAnimation) {
                  sentinelAnimation = true;
               } else if (var21 instanceof C02PacketUseEntity) {
                  sentinelUseEntity = true;
               } else if (var21 instanceof C08PacketPlayerBlockPlacement) {
                  sentinelBlockPlace = true;
               } else if (var21 instanceof C07PacketPlayerDigging) {
                  sentinelBlockPlace = true;
                  sentinelDigging = true;
               } else if (!(var21 instanceof C0EPacketClickWindow) && (!(var21 instanceof C16PacketClientStatus) || ((C16PacketClientStatus)var21).getStatus() != C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT) && !(var21 instanceof C0DPacketCloseWindow)) {
                  if (var21 instanceof C03PacketPlayer) {
                     sentinelHeldItemChange = false;
                     sentinelAnimation = false;
                     sentinelUseEntity = false;
                     sentinelBlockPlace = false;
                     sentinelInventoryClick = false;
                     sentinelDigging = false;
                  }
               } else {
                  sentinelInventoryClick = true;
               }

               if (var21 instanceof C03PacketPlayer) {
                  C03PacketPlayer var26 = (C03PacketPlayer)var21;
                  if (!var26.isMoving() && !sentinelHeldItemChange && !sentinelAnimation && !sentinelUseEntity && !sentinelBlockPlace && !sentinelInventoryClick) {
                     var1.setCancelled(true);
                  }
               }
            }

            if (var21 instanceof S08PacketPlayerPosLook) {
               S08PacketPlayerPosLook var27 = (S08PacketPlayerPosLook)var21;
               if (this.usedExploit) {
                  this.usedExploit = false;
               }

               if (this.lagState == 1) {
                  NotificationManager.getInstance().postNotification("Teleporting", "Teleporting to position.", 1000L, NotificationType.notificationType_4);
                  PacketUtil.processPacket(new C03PacketPlayer$C06PacketPlayerPosLook(var27.getX(), var27.getY(), var27.getZ(), var27.getYaw(), var27.getPitch(), false));
                  var1.setCancelled(true);
                  this.lagState = 2;
               }

               if (var5.equalsIgnoreCase("Fast")) {
                  this.toggle();
                  NotificationManager.getInstance().postNotification("Movement Check", "Disable fly due to Flag.", 3000L, NotificationType.notificationType_2);
               }
            }

            if (this.modeKey.equals("Grim")) {
               if (((PacketEvent)var1).isInbound()) {
                  if (var21 instanceof C0FPacketConfirmTransaction && this.grimLagActive) {
                     var1.setCancelled(true);
                     if (queue_3.isEmpty()) {
                        this.grimBlinkActive = true;
                     }

                     queue_3.add(var21);
                  }

                  if (var21 instanceof C02PacketUseEntity && this.grimLagActive && !queue_3.isEmpty()) {
                     while(!queue_3.isEmpty()) {
                        PacketUtil.processPacket((Packet)queue_3.poll());
                     }
                  }
               }

               if (((PacketEvent)var1).isOutbound()) {
                  if (var21 instanceof S08PacketPlayerPosLook && this.grimLagActive && !queue_3.isEmpty()) {
                     while(!queue_3.isEmpty()) {
                        PacketUtil.processPacket((Packet)queue_3.poll());
                     }
                  }

                  if (var21 instanceof S12PacketEntityVelocity) {
                     S12PacketEntityVelocity var28 = (S12PacketEntityVelocity)var21;
                     if (var28.getEntityID() == mc.thePlayer.getEntityId()) {
                        if (this.grimLagActive || !queue_3.isEmpty()) {
                           return;
                        }

                        this.grimTicks = 0;
                        this.grimLagActive = true;
                        var1.setCancelled(true);
                     }
                  }
               }
            }
         }

         boolean var20 = (Boolean)((Setting)this.settingMap.get(this.blorpKey)).getValue();
         if (var1 instanceof MovementEvent) {
            ((MovementEvent)var1).setVal(1.0E-7);
            var1.setCancelled(true);
         }

         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var22 = (PlayerMotionEvent)var1;
            if (this.usedExploit) {
               return;
            }

            if (var22.isPre()) {
               this.currentSpeed = this.getHorizontalSpeed();
               double var24 = mc.thePlayer.posY - mc.thePlayer.lastTickPosY;
               if (var20 && var24 < (double)0.0F && this.blorpTicks == 0) {
                  EntityPlayerSP var7 = mc.thePlayer;
                  var7.posY -= var24;
                  mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
               }

               double var31 = (double)0.0F;
               float var34 = 1.4E-7F;
               float var10 = 4.3E-7F;
               if (this.blorpTicks == 0) {
                  mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + (double)0.42F, mc.thePlayer.posZ);
               }

               int var39 = this.blorpTicks % 5;
               boolean var40 = false;
               if (var39 == 0) {
                  var31 = (double)(1.4E-5F + (float)((double)var34 + (double)(var10 - var34) * Math.random()));
               }

               if (var39 == 1) {
                  var40 = true;
                  var31 = (double)(2.4E-5F + (float)((double)var34 + (double)(var10 - var34) * Math.random()));
               }

               if (var39 == 2) {
                  var31 = (double)(1.3E-5F + (float)((double)var34 + (double)(var10 - var34) * Math.random()));
               }

               if (var39 == 3) {
                  var40 = true;
                  var31 = (double)(2.3E-5F + (float)((double)var34 + (double)(var10 - var34) * Math.random()));
               }

               if (var39 == 4) {
                  var31 = (double)(1.7E-5F + (float)((double)var34 + (double)(var10 - var34) * Math.random()));
               }

               ++this.blorpTicks;
               if (var20) {
                  var22.computePlayerMotionEvent(var22.getVal() + (double)((float)var31));
                  var22.computePlayerMotionEvent_3(this.blorpTicks == 0 || var40);
               }

               this.traveledDistance += Math.hypot(mc.thePlayer.posX - mc.thePlayer.prevPosX, mc.thePlayer.posZ - mc.thePlayer.prevPosZ);
               this.setText(((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2());
               if (var20 && mc.thePlayer.isCollidedVertically) {
                  return;
               }

               if ((Boolean)this.lagExploit.getValue()) {
                  if (this.lagState == 0) {
                     if (var22.isOnGround()) {
                        PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 5.3424E-4, mc.thePlayer.posZ, true));
                     }

                     for(double var51 : new double[]{(double)0.42F, 0.7531999805212024, 1.0013359791121417}) {
                        PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + var51, mc.thePlayer.posZ, false));
                     }

                     var22.setCancelled(true);
                     this.lagState = 1;
                     return;
                  }

                  if (this.lagState == 1) {
                     --this.lagTicks;
                     var22.setCancelled(true);
                     if (this.lagTicks % 20 == 0) {
                        PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 1.0013359791121417, mc.thePlayer.posZ, false));
                     } else {
                        PacketUtil.processPacket(new C03PacketPlayer(false));
                     }

                     if (this.lagTicks < 0) {
                        this.lagState = -1;
                        NotificationManager.getInstance().postNotification("Disabled Fly", "Took too long to lagback.", 1000L, NotificationType.notificationType);
                        this.toggle();
                     }

                     return;
                  }

                  if (this.modeKey.equals("Grim") && this.grimBlinkActive) {
                     ++this.grimTicks;
                     if (this.grimTicks >= 8) {
                        for(int var42 = 0; var42 < 1; ++var42) {
                           UserConnection var46 = (UserConnection)Via.getManager().getConnectionManager().getConnections().iterator().next();
                           PacketWrapper var15 = PacketWrapper.create(ServerboundPackets1_19.CHAT_COMMAND, var46);
                           var15.write(Types.VAR_INT, mc.thePlayer.getEntityId());
                           var15.write(Types.VAR_INT, 8);
                           var15.write(Types.VAR_INT, 0);

                           try {
                              var15.sendToServer(Protocol1_19To1_18_2.class);
                           } catch (Exception var18) {
                              throw new RuntimeException(var18);
                           }
                        }
                     }

                     this.grimTicks = 0;
                     this.grimBlinkActive = false;
                  }
               }

               mc.thePlayer.fallDistance = 0.0F;
               switch (((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2()) {
                  case "Glide":
                     boolean var49 = mc.thePlayer.posY + 0.1 >= this.startY;
                     if (mc.thePlayer.isSneaking()) {
                        mc.thePlayer.motionY = (double)-0.42F;
                     } else if (mc.gameSettings.keyBindJump.L() && !var49) {
                        mc.thePlayer.motionY = (double)0.42F;
                     } else {
                        mc.thePlayer.motionY = (double)-0.01F;
                     }
                     break;
                  case "Vanilla":
                     mc.thePlayer.capabilities.isFlying = true;
                     mc.thePlayer.capabilities.allowFlying = true;
                     break;
                  case "Sentinel":
                     double var16 = (double)((Number)((Setting)this.settingMap.get(this.speedKey)).getValue()).floatValue();
                     if (mc.thePlayer.getDistance(mc.thePlayer.Tk, mc.thePlayer.TH, mc.thePlayer.To) <= (double)10.0F - var16 - 0.15) {
                        var1.setCancelled(true);
                     } else {
                        ChatOutput.getInstance().print("hi fly update");
                     }
               }
            }
         }

         if (var1 instanceof MoveEvent) {
            if (this.usedExploit && mc.thePlayer.hurtTime == 10) {
               this.usedExploit = false;
            }

            if (this.usedExploit) {
               return;
            }

            MoveEvent var23 = (MoveEvent)var1;
            String var25 = ((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2();
            if ((Boolean)this.lagExploit.getValue() && this.lagState < 2) {
               mc.thePlayer.motionX = (double)0.0F;
               mc.thePlayer.motionY = (double)0.0F;
               mc.thePlayer.motionZ = (double)0.0F;
               var23.computeMoveEvent((double)0.0F).computeMoveEvent_2((double)0.0F).computeMoveEvent_3((double)0.0F);
               return;
            }

            if (var25.equalsIgnoreCase("Fast")) {
               double var30 = (double)159.0F;
               double var33 = 1.18;
               double var38 = (double)((Number)((Setting)this.settingMap.get(this.speedKey)).getValue()).floatValue();
               switch (this.fastPhase) {
                  case 0:
                     if (this.isMovingInput() && mc.thePlayer.onGround) {
                        this.sendBlorpPackets();
                        this.fastSpeed = 0.59;
                        this.applyMoveSpeed(var23, this.fastSpeed);
                        this.fastPhase = 1;
                     }
                     break;
                  case 1:
                     this.fastSpeed *= 2.149;
                     this.applyMoveSpeed(var23, this.fastSpeed);
                     var23.computeMoveEvent_2(0.4);
                     this.fastPhase = 2;
                     break;
                  case 2:
                     this.fastSpeed = 1.18;
                     this.applyMoveSpeed(var23, this.fastSpeed);
                     var23.computeMoveEvent_2((double)0.0F);
                     this.fastPhase = 3;
                     break;
                  case 3:
                     this.fastSpeed = this.currentSpeed - this.currentSpeed / (double)159.0F;
                     this.fastSpeed = Math.max(this.fastSpeed, getBaseMoveSpeed());
                     this.applyMoveSpeed(var23, this.fastSpeed);
                     var23.computeMoveEvent_2((double)0.0F);
               }

               float var41 = ((Number)((Setting)this.settingMap.get(this.timerKey)).getValue()).floatValue();
               if (this.timerBoostTicks > 0 && var41 > 0.0F && !this.timer_2.matches(5000L)) {
                  mc.timer.timerSpeed = 1.0F + var41;
                  if (this.timerBoostTicks < 10) {
                     float var44 = (float)(this.timerBoostTicks / 10);
                     if ((double)var44 > (double)0.5F) {
                        var44 = 1.0F;
                     }

                     mc.timer.timerSpeed = 1.0F + var41 * var44;
                  }
               } else {
                  mc.timer.timerSpeed = 1.0F;
               }

               return;
            }

            if (!var25.equalsIgnoreCase("Vanilla")) {
               double var29 = (double)((Number)((Setting)this.settingMap.get(this.speedKey)).getValue()).floatValue();
               if (var20) {
                  var29 = getBaseMoveSpeed();
               }

               if (((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2().equalsIgnoreCase("Sentinel")) {
                  mc.thePlayer.motionY = mc.thePlayer.movementInput.jump ? Math.max((double)0.42F, var29 / (double)2.0F) : (mc.thePlayer.movementInput.sneak ? -Math.max((double)0.42F, var29 / (double)2.0F) : -1.0E-10);
               } else {
                  mc.thePlayer.motionY = mc.thePlayer.movementInput.jump ? Math.max((double)0.42F, var29 / (double)2.0F) : (mc.thePlayer.movementInput.sneak ? -Math.max((double)0.42F, var29 / (double)2.0F) : (double)0.0F);
               }

               var23.computeMoveEvent_2(mc.thePlayer.motionY);
               if (this.timer_2.matches(10000L)) {
                  this.timer_2.reset();
               }

               float var32 = ((Number)((Setting)this.settingMap.get(this.timerKey)).getValue()).floatValue();
               if (this.timerBoostTicks > 0 && var32 > 0.0F && !this.timer_2.matches(5000L)) {
                  mc.timer.timerSpeed = 1.0F + var32;
                  if (this.timerBoostTicks < 10) {
                     float var35 = (float)(this.timerBoostTicks / 10);
                     if ((double)var35 > (double)0.5F) {
                        var35 = 1.0F;
                     }

                     mc.timer.timerSpeed = 1.0F + var32 * var35;
                  }
               } else {
                  mc.timer.timerSpeed = 1.0F;
               }

               --this.timerBoostTicks;
               TargetStrafe var36 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
               float var37 = this.isTargetStrafeActive() && MoveHelperUtil.getStrafeInput() == (double)0.0F && MoveHelperUtil.getForwardInput() > (double)0.0F ? var36.getStrafeYaw(mc.thePlayer.rotationYaw, var23.getVal_2()) : mc.thePlayer.rotationYaw;
               if (MoveHelperUtil.getForwardInput() != (double)0.0F || MoveHelperUtil.getStrafeInput() != (double)0.0F) {
                  var23.computeMoveEvent((double)((float)(-(Math.sin((double)mc.thePlayer.computeMovementYawRadians(var37)) * var29))));
                  var23.computeMoveEvent_3((double)((float)(Math.cos((double)mc.thePlayer.computeMovementYawRadians(var37)) * var29)));
               }
            }
         }

         if (var1 instanceof WorldLoadEvent) {
            this.toggle();
            this.grimTicks = 0;
            this.grimBlinkActive = this.grimLagActive = false;
            queue_3.clear();
         }
      }

   }

   public void applyMoveSpeed(MoveEvent var1, double var2) {
      double var5 = MoveHelperUtil.getForwardInput();
      double var7 = MoveHelperUtil.getStrafeInput();
      TargetStrafe var9 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
      float var10 = this.isTargetStrafeActive() && var7 == (double)0.0F && var5 > (double)0.0F ? var9.getStrafeYaw(mc.thePlayer.rotationYaw, mc.thePlayer.motionY) : mc.thePlayer.rotationYaw;
      if (var5 == (double)0.0F && var7 == (double)0.0F) {
         var1.computeMoveEvent((double)0.0F);
         var1.computeMoveEvent_3((double)0.0F);
      } else {
         var1.computeMoveEvent(-(Math.sin((double)mc.thePlayer.computeMovementYawRadians(var10)) * var2));
         var1.computeMoveEvent_3(Math.cos((double)mc.thePlayer.computeMovementYawRadians(var10)) * var2);
      }

   }
}
