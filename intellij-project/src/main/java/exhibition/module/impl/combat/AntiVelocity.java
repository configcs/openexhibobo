package exhibition.module.impl.combat;

import client.event.BooleanValueEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MotionUpdateEvent;
import client.event.MovementInputEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.PlayerTickEvent;
import client.event.StrafeEvent;
import client.event.VelocityEvent;
import client.event.WorldLoadEvent;
import client.management.FriendManager;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.module.movement.Scaffold;
import client.module.player.BedFucker;
import client.network.PacketCondition;
import client.network.PacketDirection;
import client.network.PacketQueueGate;
import client.network.PacketUtil;
import client.util.CombatUtil;
import client.util.ModeSetting;
import client.util.RotationUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.movement.Blink;
import exhibition.module.impl.movement.LongJump;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import java.util.Iterator;
import java.util.Random;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S45PacketTitle$Type;
import net.minecraft.potion.Potion;
import net.minecraft.util.Vec3;

public class AntiVelocity extends Module {
   public ModeSetting modeSetting = new ModeSetting("Mode", "Normal", new String[]{"Normal", "JumpReset", "Delay", "CaseOh", "Hypixel", "Reduce", "Sentinel"});
   public static String HORIZONTAL_KEY = "HORIZONTAL";
   public static String VERTICAL_KEY = "VERTICAL";
   public final Setting delay = new Setting("DELAY", 200, "Maximum inbound packet hold time in Delay mode (ms).", (double)10.0F, (double)50.0F, (double)1000.0F);
   public Setting chance = new Setting("CHANCE", 100, "Chance to activate your velocity", (double)1.0F, (double)1.0F, (double)100.0F);
   public Setting alert = new Setting("ALERT", true, "Alerts you when you are KB checked by staff.");
   public Setting blorp = new Setting("BLORP", true, "Blink attack sequence to get maximum block rate(may cause missing hits).");
   public Setting nearbyOnly = new Setting("NEARBY-ONLY", false, "Only enables Anti-KB when enemies are nearby. Can be used for Hypixel KB checks.");
   boolean projectileNearby;
   public boolean jumpResetQueued = false;
   public static boolean hypixelAttackDone = false;
   public int alertWindowTicks = 0;
   public static int ticksSinceKnockback = 10;
   public boolean alertWindowActive = false;
   public Vec3 vec3 = new Vec3((double)0.0F, (double)0.0F, (double)0.0F);
   public Timer timer = new Timer();
   public Timer timer_2 = new Timer();
   public boolean kbCheckPending;
   public boolean pendingExplosion = false;
   public boolean jumpResetFromVelocity = false;
   public final Random random = new Random();
   public PacketQueueGate packetQueueGate;
   public static int kbDelayTicks = 0;
   public final Setting tickExact = new Setting("TICK-EXACT", true, "Use exact tick thresholds per KB range instead of formula.");
   public final Setting tick500 = new Setting("TICK-500", 3, "Ticks when KB <= 500.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick1000 = new Setting("TICK-1000", 4, "Ticks when KB <= 1000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick2000 = new Setting("TICK-2000", 4, "Ticks when KB <= 2000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick3000 = new Setting("TICK-3000", 5, "Ticks when KB <= 3000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick4000 = new Setting("TICK-4000", 6, "Ticks when KB <= 4000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick5000 = new Setting("TICK-5000", 6, "Ticks when KB <= 5000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick6000 = new Setting("TICK-6000", 7, "Ticks when KB <= 6000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick7000 = new Setting("TICK-7000", 7, "Ticks when KB <= 7000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick8000 = new Setting("TICK-8000", 8, "Ticks when KB <= 8000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick9000 = new Setting("TICK-9000", 8, "Ticks when KB <= 9000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public final Setting tick10000 = new Setting("TICK-10000", 9, "Ticks when KB <= 10000.", (double)1.0F, (double)0.0F, (double)20.0F);
   public static final Integer[] intValArray = new Integer[]{null, 10};

   public AntiVelocity(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(HORIZONTAL_KEY, new Setting(HORIZONTAL_KEY, 0, "Horizontal velocity percent.", (double)1.0F, (double)-200.0F, (double)200.0F));
      this.settingMap.put(VERTICAL_KEY, new Setting(VERTICAL_KEY, 0, "Vertical velocity percent.", (double)1.0F, (double)-200.0F, (double)200.0F));
      this.settingMap.put(this.alert.getText(), this.alert);
      this.settingMap.put(this.nearbyOnly.getText(), this.nearbyOnly);
      this.registerSettings(new Setting[]{this.delay});
      this.isSetting(this.chance);
      this.isSetting(this.blorp);
      this.isSetting(new Setting("MODE", this.modeSetting, "Which bypass method should be used."));
   }

   public void onEnable() {
      if (this.modeSetting.getText_2().equalsIgnoreCase("Delay") && isBlinkConflict()) {
         NotificationManager.getInstance().postTyped("Knockback Delay", "Conflicts with Blink inbound / both. Disable Blink or use outbound-only.", NotificationType.notificationType);
         this.toggle();
      } else {
         this.packetQueueGate = null;
      }
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class, StrafeEvent.class, BooleanValueEvent.class, WorldLoadEvent.class, PlayerMotionEvent.class, VelocityEvent.class, MotionUpdateEvent.class, MovementInputEvent.class, GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof GameTickEvent) {
            GameTickEvent var3 = (GameTickEvent)var1;
            if (var3.isPreTick()) {
               if (this.alertWindowActive) {
                  ++this.alertWindowTicks;
                  if (this.alertWindowTicks > 20) {
                     this.alertWindowActive = false;
                     this.alertWindowTicks = 0;
                  }
               }

               if (ticksSinceKnockback < 10) {
                  ++ticksSinceKnockback;
               }

               if (this.modeSetting.getText_2().equalsIgnoreCase("Delay")) {
                  if (!this.isEnabled() || mc.thePlayer == null || mc.theWorld == null || mc.thePlayer.isDead) {
                     this.releaseQueueGate();
                     return;
                  }

                  if (!this.hasPendingQueueGate()) {
                     return;
                  }

                  if (this.getGroundBlockReason() != null) {
                     this.releaseQueueGate();
                     return;
                  }

                  Client.packetLag.releaseDelayedPackets(PacketDirection.INBOUND, ((Number)this.delay.getValue()).longValue());
               }
            }
         }

         if (var1 instanceof PlayerTickEvent) {
            if ((Boolean)this.alert.getValue()) {
               if (this.timer_2.matches(250L) && mc.thePlayer.ticksExisted > 60) {
                  if (this.kbCheckPending && mc.thePlayer.hurtTime == 0 && mc.thePlayer.isAllowEdit()) {
                     NotificationManager.getInstance().postNotification("§cSuspicious Knockback", "You may have been KB checked!", 5000L, NotificationType.notificationType_2);
                     this.kbCheckPending = false;
                     if (this.modeSetting.getText_2().equalsIgnoreCase("Normal")) {
                        mc.thePlayer.setVelocity(this.vec3.k(), this.vec3.u(), this.vec3.j());
                     }

                     this.vec3 = null;
                  }

                  this.kbCheckPending = false;
               }

               if (this.kbCheckPending && mc.thePlayer.hurtTime > 0) {
                  this.kbCheckPending = false;
               }
            }

            this.projectileNearby = false;
            Iterator var16 = mc.theWorld.getLoadedEntityList().iterator();
            if (var16.hasNext()) {
               Entity var4 = (Entity)var16.next();
               if (var4 instanceof IProjectile && mc.thePlayer.getDistanceToEntity(var4) <= 5.0F) {
                  this.projectileNearby = true;
               }
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var17 = (PacketEvent)var1;
            Packet var22 = var17.getPacket();
            if (var22 instanceof S45PacketTitle) {
               S45PacketTitle var5 = (S45PacketTitle)var22;
               if (var5.getType().equals(S45PacketTitle$Type.TITLE)) {
                  String var6 = var5.getMessage().getUnformattedText();
                  if (var6.equals("YOU DIED")) {
                     this.timer.reset();
                  }
               }
            }

            if (var22 instanceof S12PacketEntityVelocity) {
               S12PacketEntityVelocity var27 = (S12PacketEntityVelocity)var22;
               if (var27.getEntityID() == mc.thePlayer.getEntityId() && (this.modeSetting.getText_2().equalsIgnoreCase("CaseOh") || this.modeSetting.getText_2().equalsIgnoreCase("Reduce")) || this.modeSetting.getText_2().equalsIgnoreCase("Hypixel")) {
                  kbDelayTicks = this.computeVelocityTicks(var27.getMotionX(), var27.getMotionZ());
                  ChatOutput.getInstance().print("da ticks is " + kbDelayTicks);
                  if (this.modeSetting.getText_2().equalsIgnoreCase("Hypixel") && kbDelayTicks > 6) {
                     kbDelayTicks = 6;
                  }
               }

               boolean var32 = false;
               if (HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT")) {
                  double var7 = mc.thePlayer.posX;
                  double var9 = mc.thePlayer.posY;
                  double var11 = mc.thePlayer.posZ;
                  if (var9 > Client.INSTANCE.pitSpawnY && var7 < (double)30.0F && var7 > (double)-30.0F && var11 < (double)30.0F && var11 > (double)-30.0F) {
                     var32 = true;
                  }
               }

               if (var27.getEntityID() == mc.thePlayer.getEntityId()) {
                  double var36 = (double)var27.getMotionX() / (double)8000.0F;
                  double var42 = (double)var27.getMotionY() / (double)8000.0F;
                  double var46 = (double)var27.getMotionZ() / (double)8000.0F;
                  if (var42 > (double)0.0F) {
                     ticksSinceKnockback = 0;
                  }

                  if (this.modeSetting.getText_2().equalsIgnoreCase("Delay") && var17.isInbound()) {
                     if (var27.getEntityID() != mc.thePlayer.getEntityId()) {
                        return;
                     }

                     if (this.getGroundBlockReason() != null) {
                        return;
                     }

                     if (((Number)this.chance.getValue()).doubleValue() < (double)100.0F && this.random.nextDouble() * (double)100.0F >= ((Number)this.chance.getValue()).doubleValue()) {
                        return;
                     }

                     if (this.hasPendingQueueGate()) {
                        return;
                     }

                     this.packetQueueGate = new PacketQueueGate(PacketDirection.ONLY_INBOUND, new PacketCondition(this));
                     Client.packetLag.processPacketQueueGate(this.packetQueueGate);
                  }

                  if ((Boolean)this.nearbyOnly.getValue()) {
                     boolean var13 = false;

                     for(Entity var15 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                        if (var15 instanceof EntityPlayer) {
                           if (var15 instanceof EntityPlayerSP) {
                           }

                           if (!AntiBot.isEntity(var15) && !FriendManager.isFriend(var15.getName()) && mc.thePlayer.getDistanceToEntity(var15) <= 15.0F) {
                              var13 = true;
                           }
                           break;
                        }
                     }

                     if (!var13 && !this.projectileNearby) {
                        if (!((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isActive() && this.timer.matches(500L) && var36 != (double)0.0F && var42 != (double)0.0F && var46 != (double)0.0F) {
                           this.vec3 = new Vec3((double)var27.getMotionX() / (double)8000.0F, (double)var27.getMotionY() / (double)8000.0F, (double)var27.getMotionZ() / (double)8000.0F);
                           this.kbCheckPending = true;
                           this.timer_2.reset();
                        }

                        return;
                     }
                  }

                  int var47 = ((Number)((Setting)this.settingMap.get(VERTICAL_KEY)).getValue()).intValue();
                  int var48 = ((Number)((Setting)this.settingMap.get(HORIZONTAL_KEY)).getValue()).intValue();
                  if (!var32 && (this.modeSetting.getText_2().equalsIgnoreCase("Normal") || this.modeSetting.getText_2().equalsIgnoreCase("Sentinel")) && this.random.nextInt(100) <= ((Number)this.chance.getValue()).intValue()) {
                     if (var47 != 0 || var48 != 0) {
                        var27.motionX = (int)((double)var27.motionX * (double)((float)var48 / 100.0F));
                        var27.motionY = (int)((double)var27.motionY * (double)((float)var47 / 100.0F));
                        var27.motionZ = (int)((double)var27.motionZ * (double)((float)var48 / 100.0F));
                     }

                     var1.setCancelled(true);
                  }

                  if (!((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isActive() && this.timer.matches(500L) && var36 != (double)0.0F && var42 != (double)0.0F && var46 != (double)0.0F) {
                     this.vec3 = new Vec3((double)var27.getMotionX() / (double)8000.0F, (double)var27.getMotionY() / (double)8000.0F, (double)var27.getMotionZ() / (double)8000.0F);
                     this.kbCheckPending = true;
                     this.timer_2.reset();
                  }
               }
            }

            if (var22 instanceof S27PacketExplosion) {
               S27PacketExplosion var33 = (S27PacketExplosion)var22;
               boolean var37 = false;
               if (HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT")) {
                  double var8 = mc.thePlayer.posX;
                  double var10 = mc.thePlayer.posY;
                  double var12 = mc.thePlayer.posZ;
                  if (var10 > Client.INSTANCE.pitSpawnY && var8 < (double)30.0F && var8 > (double)-30.0F && var12 < (double)30.0F && var12 > (double)-30.0F) {
                     var37 = true;
                  }
               }

               if (var33.w() != 0.0F || var33.I() != 0.0F || var33.t() != 0.0F) {
                  this.pendingExplosion = true;
               }

               if ((Boolean)this.nearbyOnly.getValue() && (double)var33.N > (double)-0.5F) {
                  boolean var40 = false;

                  for(Entity var44 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                     if (var44 instanceof EntityPlayer) {
                        if (var44 instanceof EntityPlayerSP) {
                        }

                        if (!AntiBot.isEntity(var44) && !FriendManager.isFriend(var44.getName()) && mc.thePlayer.getDistanceToEntity(var44) <= 15.0F) {
                           var40 = true;
                        }
                        break;
                     }
                  }

                  if (!var40 && !this.projectileNearby) {
                     if (!((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isActive() && this.timer.matches(500L) && var33.a != 0.0F && var33.M != 0.0F && var33.N != 0.0F) {
                        this.vec3 = new Vec3((double)var33.a, (double)var33.N, (double)var33.M);
                        this.kbCheckPending = true;
                        this.timer_2.reset();
                     }

                     return;
                  }
               }

               double var41 = ((Number)((Setting)this.settingMap.get(VERTICAL_KEY)).getValue()).doubleValue();
               double var45 = ((Number)((Setting)this.settingMap.get(HORIZONTAL_KEY)).getValue()).doubleValue();
               if (!var37 && (this.modeSetting.getText_2().equalsIgnoreCase("Normal") || this.modeSetting.getText_2().equalsIgnoreCase("Sentinel")) && this.random.nextInt(100) <= ((Number)this.chance.getValue()).intValue()) {
                  if (var41 != (double)0.0F || var45 != (double)0.0F) {
                     var33.a *= (float)(var45 / (double)100.0F);
                     var33.N *= (float)(var41 / (double)100.0F);
                     var33.M *= (float)(var45 / (double)100.0F);
                  }

                  var1.setCancelled(true);
               }

               if (!((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isActive() && this.timer.matches(500L) && var33.a != 0.0F && var33.M != 0.0F && var33.N != 0.0F) {
                  this.vec3 = new Vec3((double)var33.a, (double)var33.N, (double)var33.M);
                  this.kbCheckPending = true;
                  this.timer_2.reset();
               }
            }
         }

         if (var1 instanceof VelocityEvent) {
            VelocityEvent var18 = (VelocityEvent)var1;
            if (this.modeSetting.getText_2().equalsIgnoreCase("Normal") || this.modeSetting.getText_2().equalsIgnoreCase("Sentinel")) {
               return;
            }

            if (var18.isCancelled()) {
               this.pendingExplosion = false;
            }

            if (this.pendingExplosion) {
               this.pendingExplosion = false;
               var18.setVal(var18.getVal());
               var18.setVal_3(var18.getVal_3());
               var18.setVal_2(var18.getVal_2());
            }

            this.jumpResetFromVelocity = var18.getVal_2() > (double)0.0F && mc.thePlayer.onGround;
            int var23 = ((Number)((Setting)this.settingMap.get(HORIZONTAL_KEY)).getValue()).intValue();
            int var28 = ((Number)((Setting)this.settingMap.get(VERTICAL_KEY)).getValue()).intValue();
            if (var23 > 0) {
               var18.setVal(var18.getVal() * (double)var23 / (double)100.0F);
               var18.setVal_3(var18.getVal_3() * (double)var23 / (double)100.0F);
            }

            var18.setVal(mc.thePlayer.motionX);
            var18.setVal_3(mc.thePlayer.motionZ);
            if (var28 > 0) {
               var18.setVal_2(var18.getVal_2() * (double)var28 / (double)100.0F);
            }

            var18.setVal_2(mc.thePlayer.motionY);
         }

         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var19 = (PlayerMotionEvent)var1;
            if (var19.isPre() && this.modeSetting.getText_2().equalsIgnoreCase("Sentinel") && mc.thePlayer.hurtTime > 2) {
               var19.computePlayerMotionEvent_3(mc.thePlayer.hurtTime % 2 == 0);
            }
         }

         if (var1 instanceof MotionUpdateEvent) {
            MotionUpdateEvent var20 = (MotionUpdateEvent)var1;
            if (var20.isPre()) {
               if (this.modeSetting.getText_2().equalsIgnoreCase("CaseOh") || this.modeSetting.getText_2().equalsIgnoreCase("Reduce")) {
                  if (kbDelayTicks == 0) {
                     return;
                  }

                  ChatOutput.getInstance().print("started");
                  --kbDelayTicks;
                  KillAura var24 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);
                  if (!var24.isEnabled()) {
                     return;
                  }

                  EntityLivingBase var29 = KillAura.getEntityLivingBase_2();
                  if (var29 == null) {
                     return;
                  }

                  ChatOutput.getInstance().print("pass aura");
                  if (mc.thePlayer.isInWeb) {
                     return;
                  }

                  ChatOutput.getInstance().print("pass inweb");
                  if (!mc.thePlayer.isSprinting()) {
                     return;
                  }

                  ChatOutput.getInstance().print("pass not sprint");
                  if (!CombatUtil.isMoving()) {
                     return;
                  }

                  ChatOutput.getInstance().print("pass not moving");
                  if (var29 == mc.thePlayer) {
                     return;
                  }

                  ChatOutput.getInstance().print("pass not myself");
                  if (var24.modeSetting_2.getText_2().equalsIgnoreCase("Hypixel") && var24.autoBlockPhase == 2) {
                     return;
                  }

                  ChatOutput.getInstance().print("pass vaild hit ticks");
                  if (Client.packetActionTracker.hasAnyAction()) {
                     return;
                  }

                  ChatOutput.getInstance().print("pass badpackets");
                  PacketUtil.processPacket_2(new C0APacketAnimation());
                  PacketUtil.processPacket_2(new C02PacketUseEntity(var29, C02PacketUseEntity$Action.ATTACK));
                  EntityPlayerSP var10000 = mc.thePlayer;
                  var10000.motionX *= 0.6;
                  var10000 = mc.thePlayer;
                  var10000.motionZ *= 0.6;
                  mc.thePlayer.setSprinting(false);
                  ChatOutput.getInstance().print("me reduce");
               }

               if (this.modeSetting.getText_2().equalsIgnoreCase("Hypixel")) {
                  if (ticksSinceKnockback < kbDelayTicks) {
                     LongJump var25 = (LongJump)((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).getModule();
                     Scaffold var30 = (Scaffold)((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule();
                     if (var25.isEnabled() || var30.isEnabled()) {
                        return;
                     }

                     EntityLivingBase var34 = computeEntityLivingBase(true);
                     if (var34 == null) {
                        return;
                     }

                     if (var34 == mc.thePlayer) {
                        return;
                     }

                     BedFucker var38 = (BedFucker)((BedFucker)Client.getModuleManager().getObjectForClass(BedFucker.class)).getModule();
                     if (var38.isEnabled() && (var38.isTargeting() || var38.isBreaking())) {
                        return;
                     }

                     if (KillAura.getEntityLivingBase_2() != null) {
                        mc.thePlayer.zAlt();
                     }

                     PacketUtil.processPacket_2(new C0APacketAnimation());
                     mc.playerController.attackEntityWithEvent(var34);
                     mc.thePlayer.setSprinting(false);
                     hypixelAttackDone = true;
                     ChatOutput.getInstance().print("weird");
                  }

                  if (hypixelAttackDone) {
                     ChatOutput.getInstance().print("stop being weird");
                  }

                  hypixelAttackDone = false;
               }
            }
         }

         if (var1 instanceof MovementInputEvent) {
            MovementInputEvent var21 = (MovementInputEvent)var1;
            if (this.jumpResetFromVelocity) {
               this.jumpResetFromVelocity = false;
               if (mc.thePlayer.onGround && mc.thePlayer.isSprinting() && !mc.thePlayer.isPotionActive(Potion.jump) && !this.isInLiquidOrWeb()) {
                  var21.setJump(true);
               }
            }

            if (this.jumpResetQueued) {
               if (mc.thePlayer.onGround && mc.thePlayer.isSprinting() && !mc.thePlayer.isPotionActive(Potion.jump) && !this.isInLiquidOrWeb()) {
                  var21.setJump(true);
               }

               this.jumpResetQueued = false;
            }

            if (this.modeSetting.getText_2().equalsIgnoreCase("Hypixel")) {
               if (ticksSinceKnockback < kbDelayTicks) {
                  LongJump var26 = (LongJump)((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).getModule();
                  Scaffold var31 = (Scaffold)((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule();
                  if (var26.isEnabled() || var31.isEnabled()) {
                     return;
                  }

                  EntityLivingBase var35 = KillAura.getEntityLivingBase_2();
                  if (var35 == null) {
                     var35 = computeEntityLivingBase(true);
                  }

                  if (RotationUtil.getDoubleForEntity(var35) > (double)3.0F) {
                     var35 = computeEntityLivingBase(true);
                  }

                  if (var35 == null) {
                     return;
                  }

                  if (var35 == mc.thePlayer) {
                     return;
                  }

                  BedFucker var39 = (BedFucker)((BedFucker)Client.getModuleManager().getObjectForClass(BedFucker.class)).getModule();
                  if (var39.isEnabled() && (var39.isTargeting() || var39.isBreaking())) {
                     return;
                  }

                  var21.setAmount(1.0F);
                  hypixelAttackDone = true;
               }

               if (hypixelAttackDone) {
               }

               hypixelAttackDone = false;
            }
         }

         if (var1 instanceof WorldLoadEvent) {
            this.pendingExplosion = false;
            this.onDisable();
         }

      }
   }

   public void onDisable() {
      this.releaseQueueGate();
      this.jumpResetFromVelocity = false;
      this.pendingExplosion = false;
      kbDelayTicks = 0;
   }

   public boolean hasPendingQueueGate() {
      return this.packetQueueGate != null && !this.packetQueueGate.getIPacketCondition().isConditionMet();
   }

   public void releaseQueueGate() {
      if (this.packetQueueGate != null) {
         this.packetQueueGate.getIPacketCondition().force();
         this.packetQueueGate = null;
      }

   }

   public String getGroundBlockReason() {
      return mc.thePlayer.onGround ? "not in air" : null;
   }

   public static boolean isBlinkConflict() {
      Blink var0 = (Blink)Client.getModuleManager().getObjectForClass(Blink.class);
      return var0 != null && var0.isEnabled() ? (Boolean)var0.computeSetting("INBOUND").getValue() : false;
   }

   public boolean isInLiquidOrWeb() {
      return mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || mc.thePlayer.isInWeb;
   }

   public int computeVelocityTicks(int var1, int var2) {
      double var3 = Math.hypot((double)var1, (double)var2);
      if (!(Boolean)this.tickExact.getValue()) {
         double var5 = 6.43153527E-4 * var3 + 2.9419087136;
         int var7 = (int)Math.round(var5);
         if (var7 < 1) {
            var7 = 1;
         }

         if (var7 > 10) {
            var7 = 10;
         }

         return var7;
      } else if (var3 <= (double)500.0F) {
         return ((Number)this.tick500.getValue()).intValue();
      } else if (var3 <= (double)1000.0F) {
         return ((Number)this.tick1000.getValue()).intValue();
      } else if (var3 <= (double)2000.0F) {
         return ((Number)this.tick2000.getValue()).intValue();
      } else if (var3 <= (double)3000.0F) {
         return ((Number)this.tick3000.getValue()).intValue();
      } else if (var3 <= (double)4000.0F) {
         return ((Number)this.tick4000.getValue()).intValue();
      } else if (var3 <= (double)5000.0F) {
         return ((Number)this.tick5000.getValue()).intValue();
      } else if (var3 <= (double)6000.0F) {
         return ((Number)this.tick6000.getValue()).intValue();
      } else if (var3 <= (double)7000.0F) {
         return ((Number)this.tick7000.getValue()).intValue();
      } else if (var3 <= (double)8000.0F) {
         return ((Number)this.tick8000.getValue()).intValue();
      } else {
         return var3 <= (double)9000.0F ? ((Number)this.tick9000.getValue()).intValue() : ((Number)this.tick10000.getValue()).intValue();
      }
   }

   public static EntityLivingBase computeEntityLivingBase(boolean var0) {
      if (mc.theWorld != null && mc.thePlayer != null) {
         EntityLivingBase var2 = null;
         double var3 = (double)0.0F;

         for(Entity var6 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
            if (var6 instanceof EntityLivingBase) {
               EntityLivingBase var7 = (EntityLivingBase)var6;
               if (var7 != mc.thePlayer && !(var7 instanceof EntityArmorStand) && (!var0 || var7 instanceof EntityPlayer)) {
                  if (!var0 && !(var7 instanceof EntityPlayer) && !(var7 instanceof EntityMob) && !(var7 instanceof EntityVillager)) {
                  }

                  double var8 = RotationUtil.getDoubleForEntity(var7);
                  if (!(var8 < (double)11.0F)) {
                     if (var8 > var3) {
                        var2 = var7;
                     }
                     break;
                  }
               }
            }
         }

         return var2;
      } else {
         return null;
      }
   }
}
