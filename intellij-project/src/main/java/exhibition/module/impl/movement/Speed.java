package exhibition.module.impl.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.MoveEvent;
import client.event.MovementEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.RenderGuiEvent;
import client.event.StrafeEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.module.movement.Scaffold;
import client.module.player.BedFucker;
import client.util.ColorUtil;
import client.util.CombatUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.MoveHelperUtil;
import client.util.MovementUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.combat.AutoPot;
import exhibition.module.impl.combat.Criticals;
import exhibition.util.HypixelUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S45PacketTitle$Type;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StringUtils;
import org.lwjgl.input.Keyboard;

public class Speed extends Module {
   public String modeKey = "MODE";
   public boolean pendingDisable;
   public double moveSpeed;
   public double lastSpeed;
   public double velocityBonus;
   public static int speedState = 0;
   public Setting step = new Setting("STEP", false, "Disables speed while stepping up multiple stairs/slabs.");
   public Setting water = new Setting("WATER", false, "Disables Speed while in water.");
   public Setting firstSlow = new Setting("FIRST-SLOW", false, "Makes the first jump slightly slower.");
   public Setting scaffold = new Setting("SCAFFOLD", true, "Disables Scaffold when Speed is Enabled.");
   public Setting strafeFix = new Setting("STRAFE-FIX", true, "Strafing fix for Hypixel. Use low steps if disabled.");
   public Setting fastFall = new Setting("FAST-FALL", false, "Speeds up falling to make you jump sooner.");
   public Setting steps = new Setting("STEPS", 40.3, "Allows you to smooth strafing. (Higher values require Strafe Fix)", 0.1, (double)1.0F, (double)180.0F);
   public Setting velBoost = new Setting("VEL-BOOST", (double)0.5F, "Boosts your speed when you take KB.", 0.01, (double)0.0F, (double)1.0F);
   public Setting timerBoost = new Setting("TIMER-BOOST", 0, "Speeds up the game to move \"faster.\"", 0.1, (double)0.0F, (double)3.0F);
   public ModeSetting boostMode = new ModeSetting("Boost Mode", "Normal", new String[]{"Normal", "Dynamic"});
   public int strafeFixTicks = 0;
   public int firstJumpFlag = 0;
   public boolean slowPenalty = false;
   public float smoothYaw;
   public boolean timerBoostActive = false;
   public int timerPhase = 0;
   int stepTicks;
   public static final long MILLIS_PER_SECOND = 1000L;

   public Speed(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.step);
      this.isSetting(this.water);
      this.isSetting(this.scaffold);
      this.isSetting(this.steps);
      this.isSetting(this.velBoost);
      this.isSetting(this.strafeFix);
      this.isSetting(this.fastFall);
      this.isSetting(this.firstSlow);
      this.isSetting(this.timerBoost);
      this.isSetting(new Setting("BOOST MODE", this.boostMode, "Timer boost method."));
      this.isSetting(new Setting(this.modeKey, new ModeSetting("Speed Mode", "HypixelHop", new String[]{"HypixelHop", "HypixelLow", "HypixelSlow", "HypixelHopOld", "HypixelOld", "Mineplex", "Hop", "OnGround", "YPort", "OldHop", "OldSlow", "CollisionSpeed", "HypixelTimer"}), "Speed bypass method."));
   }

   public double getBaseMoveSpeed() {
      double var1 = 0.28730000691562896;
      if (mc.thePlayer.isPotionActive(Potion.moveSpeed) && (!((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2().startsWith("HypixelHop") || mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() > 10)) {
         int var3 = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
         var1 *= (double)1.0F + 0.15 * (double)(var3 + 1);
      }

      return var1;
   }

   public void onEnable() {
      this.slowPenalty = false;
      if (mc.thePlayer != null) {
         this.moveSpeed = this.getBaseMoveSpeed();
      }

      this.velocityBonus = (double)0.0F;
      this.lastSpeed = (double)0.0F;
      speedState = 2;
      this.strafeFixTicks = 0;
      Module[] var2 = new Module[]{(Module)Client.getModuleManager().getObjectForClass(Phase.class), (Module)Client.getModuleManager().getObjectForClass(Fly.class), (Module)Client.getModuleManager().getObjectForClass(LongJump.class), (Module)Client.getModuleManager().getObjectForClass(Scaffold.class), (Module)Client.getModuleManager().getObjectForClass(Phase.class)};
      boolean var3 = false;

      for(Module var7 : var2) {
         if (var7.isEnabled() && (var7 != Client.getModuleManager().getObjectForClass(Scaffold.class) || (Boolean)this.scaffold.getValue())) {
            var7.toggle();
            var3 = true;
         }
      }

      if (var3) {
         NotificationManager.getInstance().postNotification("Movement Check", "Disabled extra modules.", MILLIS_PER_SECOND, NotificationType.notificationType);
      }

      if (KillAura.getEntityLivingBase_2() != null && mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically && Client.getModuleManager().isClass(Criticals.class)) {
         speedState = -1;
      }

      String var8 = ((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2();
      if (var8.contains("Hypixel")) {
         speedState = 1;
      }

      if (mc.thePlayer != null) {
         this.smoothYaw = mc.thePlayer.rotationYaw;
      }

      this.pendingDisable = false;
   }

   public void onDisable() {
      mc.timer.timerSpeed = 1.0F;
      this.pendingDisable = false;
      this.timerPhase = 0;
   }

   @EventSubscribe(
      x = {MoveEvent.class, PacketEvent.class, PlayerMotionEvent.class, MovementEvent.class, RenderGuiEvent.class, StrafeEvent.class, MotionUpdateEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         String var3 = ((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2();
         this.setText(var3);
         if (!mc.thePlayer.isDead) {
            if (speedState > 3) {
               this.slowPenalty = false;
            }

            if (speedState < 0 && var1 instanceof RenderGuiEvent && !var3.equalsIgnoreCase("onground")) {
               ScaledResolution var4 = new ScaledResolution(mc);
               int var5 = ColorUtil.toArgb(255, 0, 0, 255);
               String var6 = "Speed disabled " + MathUtil.round((double)((float)Math.abs(speedState) / 20.0F), 1) + "s";
               this.slowPenalty = true;
               GlStateManager.enableBlend();
               ScissorUtil.clearDepthIfEmpty();
               ScissorUtil.beginScissor();
               mc.fontRendererObj.drawStringWithShadow(var6, (float)var4.getScaledWidth() / 2.0F - (float)mc.fontRendererObj.getStringWidthCached(var6) / 2.0F, (float)var4.getScaledHeight() / 2.0F - 37.0F, var5);
               ScissorUtil.applyDepthFunc(513);
               mc.fontRendererObj.drawStringWithShadow(var6, (float)var4.getScaledWidth() / 2.0F - (float)mc.fontRendererObj.getStringWidthCached(var6) / 2.0F + 1.0F, (float)var4.getScaledHeight() / 2.0F - 37.0F, ColorUtil.grayscale(0, 230));
               mc.fontRendererObj.drawStringWithShadow(var6, (float)var4.getScaledWidth() / 2.0F - (float)mc.fontRendererObj.getStringWidthCached(var6) / 2.0F, (float)var4.getScaledHeight() / 2.0F - 37.0F + 1.0F, ColorUtil.grayscale(0, 230));
               mc.fontRendererObj.drawStringWithShadow(var6, (float)var4.getScaledWidth() / 2.0F - (float)mc.fontRendererObj.getStringWidthCached(var6) / 2.0F - 1.0F, (float)var4.getScaledHeight() / 2.0F - 37.0F, ColorUtil.grayscale(0, 230));
               mc.fontRendererObj.drawStringWithShadow(var6, (float)var4.getScaledWidth() / 2.0F - (float)mc.fontRendererObj.getStringWidthCached(var6) / 2.0F, (float)var4.getScaledHeight() / 2.0F - 37.0F - 1.0F, ColorUtil.grayscale(0, 230));
               ScissorUtil.endScissor();
               mc.fontRendererObj.drawStringWithShadow(var6, (float)var4.getScaledWidth() / 2.0F - (float)mc.fontRendererObj.getStringWidthCached(var6) / 2.0F, (float)var4.getScaledHeight() / 2.0F - 37.0F, var5);
               GlStateManager.disableBlend();
            }

            if (var1 instanceof StrafeEvent) {
               StrafeEvent var38 = (StrafeEvent)var1;
               if (((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2().startsWith("HypixelTimer")) {
                  if (speedState < 0) {
                     ++speedState;
                  } else if (mc.thePlayer.onGround && !Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode()) && CombatUtil.isMoving()) {
                     mc.thePlayer.jump();
                  }
               }
            }

            if (var1 instanceof MotionUpdateEvent) {
               MotionUpdateEvent var39 = (MotionUpdateEvent)var1;
               if (var39.isPre() && ((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2().startsWith("HypixelTimer")) {
                  BedFucker var43 = (BedFucker)((BedFucker)Client.getModuleManager().getObjectForClass(BedFucker.class)).getModule();
                  Scaffold var46 = (Scaffold)((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule();
                  if (var43.isBreaking() || var43.isTargeting() || var46.isEnabled()) {
                     mc.timer.timerSpeed = 1.0F;
                     return;
                  }

                  ++this.timerPhase;
                  switch (this.timerPhase) {
                     case 1 -> mc.timer.timerSpeed = 0.8F;
                     case 6 -> mc.timer.timerSpeed = 1.2345679F;
                     case 12 -> this.timerPhase = 0;
                  }

                  if (KillAura.getEntityLivingBase_2() != null) {
                     return;
                  }

                  double var7 = MoveHelperUtil.getMovementYaw();
                  if (!mc.thePlayer.onGround) {
                     var7 += (double)45.0F;
                  }

                  Client.silentRotationHandler.setRotation(new float[]{(float)var7, mc.thePlayer.rotationPitch});
               }
            }

            if (var1 instanceof PacketEvent) {
               PacketEvent var42 = (PacketEvent)var1.getEvent();
               Packet var45 = var42.getPacket();
               if (var45 instanceof S08PacketPlayerPosLook) {
                  speedState = -15;
                  this.moveSpeed = (double)0.0F;
                  this.velocityBonus = (double)0.0F;
                  this.lastSpeed = (double)0.0F;
               }

               if (var45 instanceof S45PacketTitle) {
                  S45PacketTitle var49 = (S45PacketTitle)var45;
                  if (var49.getType().equals(S45PacketTitle$Type.TITLE)) {
                     String var73 = StringUtils.stripControlCodes(var49.getMessage().getFormattedText());
                     if ((var73.toLowerCase().contains("died") || var73.toLowerCase().contains("game over")) && this.isEnabled()) {
                        this.pendingDisable = true;
                        NotificationManager.getInstance().post("Speed Death", "Speed disabled due to death.");
                     }
                  }
               }

               if (var45 instanceof S12PacketEntityVelocity) {
                  S12PacketEntityVelocity var50 = (S12PacketEntityVelocity)var45;
                  if (var50.getEntityID() == mc.thePlayer.getEntityId()) {
                     double var74 = (double)var50.getMotionX() / (double)8000.0F;
                     double var104 = (double)var50.getMotionY() / (double)8000.0F;
                     double var124 = (double)var50.getMotionZ() / (double)8000.0F;
                     if (var74 != (double)0.0F && var104 != (double)0.0F && var124 != (double)0.0F && this.velocityBonus == (double)0.0F) {
                        this.velocityBonus = (double)MathHelper.sqrt_double(var74 * var74 + var124 * var124) * ((Number)this.velBoost.getValue()).doubleValue();
                     }
                  }
               }

               if (var45 instanceof S27PacketExplosion) {
                  S27PacketExplosion var51 = (S27PacketExplosion)var45;
                  if (var51.a != 0.0F && var51.N != 0.0F && var51.M != 0.0F && this.velocityBonus == (double)0.0F) {
                     this.velocityBonus = (double)MathHelper.sqrt_double((double)(var51.a * var51.a + var51.M * var51.M)) * ((Number)this.velBoost.getValue()).doubleValue();
                  }
               }

            } else if (this.pendingDisable) {
               this.toggle();
            } else if (var1 instanceof MovementEvent && (Boolean)this.step.getValue()) {
               MovementEvent var41 = (MovementEvent)var1.getEvent();
               if (var41.isPreMove()) {
                  ++this.stepTicks;
                  if (this.stepTicks > 4) {
                     speedState = -1;
                  }
               }

            } else if (!(Boolean)this.water.getValue() || !CombatUtil.isFeetInLiquid()) {
               float var40 = ((Number)this.timerBoost.getValue()).floatValue();
               if (var40 > 0.0F && speedState > 0) {
                  this.timerBoostActive = true;
                  if (var1 instanceof PlayerMotionEvent) {
                     PlayerMotionEvent var44 = (PlayerMotionEvent)var1.getEvent();
                     if (var44.isPre()) {
                        float var47 = var40 + var40 / 10.0F * (float)Math.random();
                        if (this.boostMode.getText_2().equals("Dynamic")) {
                           if (this.strafeFixTicks > 1 && mc.thePlayer.onGround) {
                              mc.timer.timerSpeed = 1.0F - var40 / 7.0F + 0.05F * (float)Math.random();
                           } else {
                              mc.timer.timerSpeed = 1.0F + var47 / (float)speedState;
                           }
                        } else if (this.boostMode.getText_2().equals("Normal")) {
                           mc.timer.timerSpeed = 1.0F + var47;
                        }
                     }
                  }
               } else if (this.timerBoostActive) {
                  this.timerBoostActive = false;
                  mc.timer.timerSpeed = 1.0F;
               }

               switch (var3) {
                  case "HypixelHop":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var71 = (MoveEvent)var1;
                        if (speedState < 0) {
                           ++speedState;
                           this.lastSpeed = (double)0.0F;
                           this.velocityBonus = (double)0.0F;
                           this.strafeFixTicks = 0;
                           break;
                        }

                        if (this.stepTicks > 2) {
                           this.stepTicks = 0;
                        }

                        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           this.moveSpeed = this.getBaseMoveSpeed();
                           this.velocityBonus = (double)0.0F;
                        }

                        if (AutoPot.jumping) {
                           speedState = 0;
                           this.strafeFixTicks = 0;
                           return;
                        }

                        boolean var99 = mc.thePlayer.getFoodStats().getFoodLevel() >= 6;
                        double var103 = this.moveSpeed = this.getBaseMoveSpeed() * (mc.thePlayer.isInsideOfMaterial(Material.vine) ? (double)0.5F : (mc.thePlayer.isSneaking() ? 0.8 : (CombatUtil.isFeetInLiquid() ? 0.54 : (this.slowPenalty ? 0.45 : (mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 0.1, mc.thePlayer.posZ)).getBlock().slipperiness == 0.98F ? 2.4 : (var99 ? (this.firstJumpFlag == 1 && (Boolean)this.firstSlow.getValue() ? 0.793 : (double)1.0F) : 0.765))))));
                        int var123 = speedState;
                        if (speedState != 1 || !mc.thePlayer.isCollidedVertically || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           if (speedState != 2 || !mc.thePlayer.isCollidedVertically || !mc.thePlayer.onGround || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                              if (speedState == 3) {
                                 double var137 = 0.3303950079529733;
                                 if (mc.thePlayer.isPotionActive(Potion.moveSpeed) && (!((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2().startsWith("HypixelHop") || mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() > 10)) {
                                    int var152 = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
                                    var137 *= (double)1.0F + 0.15 * (double)(var152 + 1);
                                 }

                                 this.moveSpeed = this.lastSpeed - (0.666 * (this.lastSpeed - (this.firstJumpFlag == 1 ? this.getBaseMoveSpeed() : var137)) - (double)(1.25E-6F / (float)Math.max(this.strafeFixTicks, 1)));
                              } else {
                                 if (speedState == 7 && (Boolean)this.fastFall.getValue()) {
                                    EntityPlayerSP var232 = mc.thePlayer;
                                    var71.computeMoveEvent_2(var232.motionY += -((double)0.18999F + (double)4.0E-8F * Math.random()));
                                 }

                                 List var136 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                                 if ((var136.size() > 0 || mc.thePlayer.isCollidedVertically) && speedState > 0) {
                                    speedState = mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F ? 0 : 1;
                                    if (speedState == 0) {
                                       this.firstJumpFlag = 1;
                                    } else {
                                       this.firstJumpFlag = 0;
                                    }
                                 }

                                 this.moveSpeed = var103 * 1.255 * Math.pow(0.99, (double)(var123 - 1)) - (double)(1.125E-4F / (float)Math.max(1, this.strafeFixTicks));
                              }
                           } else {
                              double var135 = (double)0.0F;
                              MovementUtil.setJumpMotion(var71, this);
                              if (mc.thePlayer.isPotionActive(Potion.jump)) {
                                 var135 += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
                              }

                              var71.computeMoveEvent_2(mc.thePlayer.motionY = var71.getVal_2() + var135);
                              this.velocityBonus /= (double)5.0F;
                              this.moveSpeed = var103 * 2.13050398;
                              double var151 = (double)mc.thePlayer.movementInput.moveForward;
                              double var168 = (double)mc.thePlayer.movementInput.moveStrafe;
                              TargetStrafe var184 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                              float var193 = var168 == (double)0.0F && var151 > (double)0.0F ? var184.getStrafeYaw(mc.thePlayer.rotationYaw, var71.getVal_2()) : mc.thePlayer.rotationYaw;
                              boolean var201 = mc.thePlayer.rotationYaw != var193;
                              if (var151 == (double)0.0F && var168 == (double)0.0F) {
                                 mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                                 mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                                 var71.computeMoveEvent((double)0.0F);
                                 var71.computeMoveEvent_3((double)0.0F);
                                 if (mc.thePlayer.onGround) {
                                    this.smoothYaw = mc.thePlayer.rotationYaw;
                                 }
                              } else if (!var201) {
                                 if (var151 != (double)0.0F) {
                                    if (var151 < (double)0.0F) {
                                       var193 -= 180.0F;
                                    }

                                    if (var168 > (double)0.0F) {
                                       var193 += var151 > (double)0.0F ? -43.51F : 43.51F;
                                    } else if (var168 < (double)0.0F) {
                                       var193 += var151 > (double)0.0F ? 43.51F : -43.51F;
                                    }
                                 } else if (var168 > (double)0.0F) {
                                    var193 += -88.58F;
                                 } else if (var168 < (double)0.0F) {
                                    var193 += 88.58F;
                                 }
                              }

                              float var211 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var193));
                              float var219 = var201 ? ((Number)var184.computeSetting("STEPS").getValue()).floatValue() : 180.0F;
                              if (Math.abs(var211) >= var219) {
                                 var211 = MathHelper.clamp_float(var211, -var219, var219);
                              }

                              this.smoothYaw += var211;
                           }
                        } else {
                           this.moveSpeed = this.lastSpeed;
                           this.firstJumpFlag = 1;
                           this.strafeFixTicks = 0;
                        }

                        this.moveSpeed = Math.max(this.moveSpeed, var103);
                        if (this.velocityBonus != (double)0.0F && this.velocityBonus <= 0.05) {
                           this.velocityBonus = (double)0.0F;
                        }

                        if (this.velocityBonus != (double)0.0F && speedState > 2) {
                           this.moveSpeed += this.velocityBonus;
                        }

                        if (speedState > 2) {
                           this.velocityBonus *= 0.66;
                        }

                        if (var123 > 1 && speedState > 0) {
                           double var138 = (double)mc.thePlayer.movementInput.moveForward;
                           double var153 = (double)mc.thePlayer.movementInput.moveStrafe;
                           TargetStrafe var169 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                           float var177 = var153 == (double)0.0F && var138 > (double)0.0F ? var169.getStrafeYaw(mc.thePlayer.rotationYaw, var71.getVal_2()) : mc.thePlayer.rotationYaw;
                           boolean var185 = mc.thePlayer.rotationYaw != var177;
                           if (var138 == (double)0.0F && var153 == (double)0.0F) {
                              mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                              mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                              var71.computeMoveEvent((double)0.0F);
                              var71.computeMoveEvent_3((double)0.0F);
                              if (mc.thePlayer.onGround) {
                                 this.smoothYaw = mc.thePlayer.rotationYaw;
                              }
                           } else if (!var185) {
                              if (var138 != (double)0.0F) {
                                 double var194 = var138;
                                 if (var138 > (double)0.0F) {
                                    var138 = (double)1.0F;
                                 } else if (var138 < (double)0.0F) {
                                    var138 = (double)0.85F;
                                    var177 = (float)((double)var177 - 179.83);
                                 }

                                 if (var153 != (double)0.0F) {
                                    var138 = (double)0.985F;
                                    if (var153 > (double)0.0F) {
                                       var177 = (float)((double)var177 + (var194 > (double)0.0F ? -44.5933 : 44.5933));
                                    } else if (var153 < (double)0.0F) {
                                       var177 = (float)((double)var177 + (var194 > (double)0.0F ? 44.5933 : -44.5933));
                                    }
                                 }
                              } else {
                                 if (var153 > (double)0.0F) {
                                    var177 = (float)((double)var177 + -89.453);
                                 } else if (var153 < (double)0.0F) {
                                    var177 = (float)((double)var177 + 89.453);
                                 }

                                 var138 = (double)0.75F;
                              }
                           }

                           float var195 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var177));
                           float var202 = var185 ? Math.min(((Number)this.steps.getValue()).floatValue(), ((Number)var169.computeSetting("STEPS").getValue()).floatValue()) : ((Number)this.steps.getValue()).floatValue();
                           if (var185) {
                              var138 = (double)0.985F;
                           }

                           if (Math.abs(var195) >= var202) {
                              var195 = MathHelper.clamp_float(var195, -var202, var202);
                           }

                           this.smoothYaw += var195;
                           double var212 = Math.cos(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           double var225 = Math.sin(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           var71.computeMoveEvent(var138 * this.moveSpeed * var212);
                           var71.computeMoveEvent_3(var138 * this.moveSpeed * var225);
                        }

                        if (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F) {
                           ++speedState;
                        }
                     }

                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var72 = (PlayerMotionEvent)var1;
                        if (var72.isPre()) {
                           double var100 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                           double var118 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                           this.lastSpeed = Math.sqrt(var100 * var100 + var118 * var118);
                           if ((Boolean)this.strafeFix.getValue() && HypixelUtil.isOnHypixel() && speedState > 1 && this.lastSpeed > (double)0.0F && !CombatUtil.isStandingInLiquid() && var72.isOnGround()) {
                              ++this.strafeFixTicks;
                              if (this.strafeFixTicks > 1) {
                                 MovementUtil.applyHypixelMotion(var72, mc.thePlayer);
                              }
                           }
                        }
                     }
                     break;
                  case "HypixelLow":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var69 = (MoveEvent)var1;
                        if (speedState < 0) {
                           ++speedState;
                           this.lastSpeed = (double)0.0F;
                           this.velocityBonus = (double)0.0F;
                           this.strafeFixTicks = 0;
                           break;
                        }

                        if (this.stepTicks > 2) {
                           this.stepTicks = 0;
                        }

                        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           this.moveSpeed = this.getBaseMoveSpeed();
                           this.velocityBonus = (double)0.0F;
                        }

                        if (AutoPot.jumping) {
                           speedState = 0;
                           this.strafeFixTicks = 0;
                           return;
                        }

                        boolean var97 = mc.thePlayer.getFoodStats().getFoodLevel() >= 6;
                        double var102 = this.moveSpeed = this.getBaseMoveSpeed() * (mc.thePlayer.isInsideOfMaterial(Material.vine) ? (double)0.5F : (mc.thePlayer.isSneaking() ? 0.8 : (CombatUtil.isFeetInLiquid() ? 0.54 : (this.slowPenalty ? 0.45 : (mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 0.1, mc.thePlayer.posZ)).getBlock().slipperiness == 0.98F ? 2.4 : (var97 ? (this.firstJumpFlag == 1 && (Boolean)this.firstSlow.getValue() ? 0.793 : (Client.getModuleManager().isClass(Scaffold.class) ? 0.8 : (double)1.0F)) : 0.765))))));
                        int var122 = speedState;
                        if (speedState != 1 || !mc.thePlayer.isCollidedVertically || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           if (speedState != 2 || !mc.thePlayer.isCollidedVertically || !mc.thePlayer.onGround || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                              if (speedState == 3) {
                                 double var132 = 0.3303950079529733;
                                 if (mc.thePlayer.isPotionActive(Potion.moveSpeed) && (!((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2().startsWith("HypixelHop") || mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() > 10)) {
                                    int var149 = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
                                    double var10000 = var132 * ((double)1.0F + 0.15 * (double)(var149 + 1));
                                 }

                                 this.moveSpeed = this.lastSpeed - 0.819999 * (this.lastSpeed - var102);
                              } else {
                                 if (speedState == 7 && (Boolean)this.fastFall.getValue()) {
                                    EntityPlayerSP var231 = mc.thePlayer;
                                    var69.computeMoveEvent_2(var231.motionY += -((double)0.18999F + (double)4.0E-8F * Math.random()));
                                 }

                                 List var131 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                                 if ((var131.size() > 0 || mc.thePlayer.isCollidedVertically) && speedState > 0) {
                                    speedState = mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F ? 0 : 1;
                                    if (speedState == 0) {
                                       this.firstJumpFlag = 1;
                                    } else {
                                       this.firstJumpFlag = 0;
                                    }
                                 }

                                 double var141 = this.lastSpeed - this.lastSpeed / (double)50.0F;
                                 this.moveSpeed = var141;
                              }
                           } else {
                              double var130 = (double)0.0F;
                              MovementUtil.setStrafeFixJumpMotion(var69, this);
                              if (mc.thePlayer.isPotionActive(Potion.jump)) {
                                 var130 += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
                              }

                              var69.computeMoveEvent_2(mc.thePlayer.motionY = var69.getVal_2() + var130);
                              this.velocityBonus /= (double)5.0F;
                              this.moveSpeed = this.lastSpeed * 2.13050398;
                              double var148 = (double)mc.thePlayer.movementInput.moveForward;
                              double var166 = (double)mc.thePlayer.movementInput.moveStrafe;
                              TargetStrafe var182 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                              float var190 = var166 == (double)0.0F && var148 > (double)0.0F ? var182.getStrafeYaw(mc.thePlayer.rotationYaw, var69.getVal_2()) : mc.thePlayer.rotationYaw;
                              boolean var199 = mc.thePlayer.rotationYaw != var190;
                              if (var148 == (double)0.0F && var166 == (double)0.0F) {
                                 mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                                 mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                                 var69.computeMoveEvent((double)0.0F);
                                 var69.computeMoveEvent_3((double)0.0F);
                                 if (mc.thePlayer.onGround) {
                                    this.smoothYaw = mc.thePlayer.rotationYaw;
                                 }
                              } else if (!var199) {
                                 if (var148 != (double)0.0F) {
                                    if (var148 < (double)0.0F) {
                                       var190 -= 180.0F;
                                    }

                                    if (var166 > (double)0.0F) {
                                       var190 += var148 > (double)0.0F ? -43.51F : 43.51F;
                                    } else if (var166 < (double)0.0F) {
                                       var190 += var148 > (double)0.0F ? 43.51F : -43.51F;
                                    }
                                 } else if (var166 > (double)0.0F) {
                                    var190 += -88.58F;
                                 } else if (var166 < (double)0.0F) {
                                    var190 += 88.58F;
                                 }
                              }

                              float var209 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var190));
                              float var218 = var199 ? ((Number)var182.computeSetting("STEPS").getValue()).floatValue() : 180.0F;
                              if (Math.abs(var209) >= var218) {
                                 var209 = MathHelper.clamp_float(var209, -var218, var218);
                              }

                              this.smoothYaw += var209;
                           }
                        } else {
                           this.moveSpeed = this.lastSpeed;
                           this.firstJumpFlag = 1;
                           this.strafeFixTicks = 0;
                        }

                        if (speedState == 7) {
                           var69.computeMoveEvent_2(mc.thePlayer.motionY = -0.18517061160392762);
                        }

                        this.moveSpeed = Math.max(this.moveSpeed, var102);
                        if (this.velocityBonus != (double)0.0F && this.velocityBonus <= 0.05) {
                           this.velocityBonus = (double)0.0F;
                        }

                        if (this.velocityBonus != (double)0.0F && speedState > 2) {
                           this.moveSpeed += this.velocityBonus;
                        }

                        if (speedState > 2) {
                           this.velocityBonus *= 0.66;
                        }

                        if (var122 > 1 && speedState > 0) {
                           double var133 = (double)mc.thePlayer.movementInput.moveForward;
                           double var150 = (double)mc.thePlayer.movementInput.moveStrafe;
                           TargetStrafe var167 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                           float var176 = var150 == (double)0.0F && var133 > (double)0.0F ? var167.getStrafeYaw(mc.thePlayer.rotationYaw, var69.getVal_2()) : mc.thePlayer.rotationYaw;
                           boolean var183 = mc.thePlayer.rotationYaw != var176;
                           if (var133 == (double)0.0F && var150 == (double)0.0F) {
                              mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                              mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                              var69.computeMoveEvent((double)0.0F);
                              var69.computeMoveEvent_3((double)0.0F);
                              if (mc.thePlayer.onGround) {
                                 this.smoothYaw = mc.thePlayer.rotationYaw;
                              }
                           } else if (!var183) {
                              if (var133 != (double)0.0F) {
                                 double var191 = var133;
                                 if (var133 > (double)0.0F) {
                                    var133 = (double)1.0F;
                                 } else if (var133 < (double)0.0F) {
                                    var133 = (double)0.85F;
                                    var176 = (float)((double)var176 - 179.83);
                                 }

                                 if (var150 != (double)0.0F) {
                                    var133 = (double)0.985F;
                                    if (var150 > (double)0.0F) {
                                       var176 = (float)((double)var176 + (var191 > (double)0.0F ? -44.5933 : 44.5933));
                                    } else if (var150 < (double)0.0F) {
                                       var176 = (float)((double)var176 + (var191 > (double)0.0F ? 44.5933 : -44.5933));
                                    }
                                 }
                              } else {
                                 if (var150 > (double)0.0F) {
                                    var176 = (float)((double)var176 + -89.453);
                                 } else if (var150 < (double)0.0F) {
                                    var176 = (float)((double)var176 + 89.453);
                                 }

                                 var133 = (double)0.75F;
                              }
                           }

                           float var192 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var176));
                           float var200 = var183 ? Math.min(((Number)this.steps.getValue()).floatValue(), ((Number)var167.computeSetting("STEPS").getValue()).floatValue()) : ((Number)this.steps.getValue()).floatValue();
                           if (var183) {
                              var133 = (double)0.985F;
                           }

                           if (Math.abs(var192) >= var200) {
                              var192 = MathHelper.clamp_float(var192, -var200, var200);
                           }

                           this.smoothYaw += var192;
                           double var210 = Math.cos(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           double var224 = Math.sin(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           var69.computeMoveEvent(var133 * this.moveSpeed * var210);
                           var69.computeMoveEvent_3(var133 * this.moveSpeed * var224);
                        }

                        if (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F) {
                           ++speedState;
                        }
                     }

                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var70 = (PlayerMotionEvent)var1;
                        if (var70.isPre()) {
                           double var98 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                           double var117 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                           this.lastSpeed = Math.sqrt(var98 * var98 + var117 * var117);
                           if ((Boolean)this.strafeFix.getValue() && HypixelUtil.isOnHypixel() && this.lastSpeed > (double)0.0F) {
                              boolean var134 = var70.isOnGround();
                              if (this.strafeFixTicks > 0) {
                                 MovementUtil.correctMotionY(var70, mc.thePlayer);
                              }

                              if (var134) {
                                 ++this.strafeFixTicks;
                              }
                           }
                        }
                     }
                     break;
                  case "HypixelHopOld":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var67 = (MoveEvent)var1;
                        if (speedState < 0) {
                           ++speedState;
                           this.lastSpeed = (double)0.0F;
                           this.velocityBonus = (double)0.0F;
                           break;
                        }

                        if (this.stepTicks > 2) {
                           this.stepTicks = 0;
                        }

                        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           this.moveSpeed = this.getBaseMoveSpeed();
                           this.velocityBonus = (double)0.0F;
                        }

                        if (AutoPot.jumping) {
                           speedState = 0;
                           return;
                        }

                        boolean var95 = mc.thePlayer.getFoodStats().getFoodLevel() >= 6;
                        double var101 = 0.27999999999999997;
                        if (mc.thePlayer.isPotionActive(Potion.moveSpeed) && mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() > 10) {
                           int var120 = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
                           var101 *= (double)1.0F + 0.135 * (double)(var120 + 1);
                        }

                        double var121 = this.moveSpeed = var101 * (mc.thePlayer.isInsideOfMaterial(Material.vine) ? (double)0.5F : (mc.thePlayer.isSneaking() ? 0.8 : (CombatUtil.isFeetInLiquid() ? 0.54 : (this.slowPenalty ? 0.45 : (mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 0.1, mc.thePlayer.posZ)).getBlock().slipperiness == 0.98F ? 2.4 : (var95 ? (this.firstJumpFlag == 1 && (Boolean)this.firstSlow.getValue() ? 0.793 : (double)1.0F) : 0.765))))));
                        int var140 = speedState;
                        if (speedState != 1 || !mc.thePlayer.isCollidedVertically || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           if (speedState != 2 || !mc.thePlayer.isCollidedVertically || !mc.thePlayer.onGround || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                              if (speedState == 3) {
                                 double var146 = 0.25999999999999995;
                                 if (mc.thePlayer.isPotionActive(Potion.moveSpeed) && mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() > 10) {
                                    int var163 = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
                                    var146 *= (double)1.0F + 0.135 * (double)(var163 + 1);
                                 }

                                 double var164 = 0.7666;
                                 if (mc.thePlayer.isPotionActive(Potion.moveSpeed) && mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() > 10) {
                                    if (mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() == 0) {
                                       var164 = 0.71193;
                                    } else {
                                       var164 = 0.678;
                                    }
                                 }

                                 if ((Boolean)this.strafeFix.getValue() && HypixelUtil.isOnHypixel()) {
                                    EntityPlayerSP var230 = mc.thePlayer;
                                    var67.computeMoveEvent_2(var230.motionY -= (double)0.0088425F + 3.25E-8 * Math.random());
                                 }

                                 double var180 = ((Boolean)this.firstSlow.getValue() && this.firstJumpFlag == 1 ? 1.02089224 : (double)1.0F) * var164 * (this.lastSpeed - var146);
                                 this.moveSpeed = this.lastSpeed - var180;
                              } else {
                                 List var145 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                                 if ((var145.size() > 0 || mc.thePlayer.isCollidedVertically) && speedState > 0) {
                                    speedState = mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F ? 0 : 1;
                                    if (speedState == 0) {
                                       this.firstJumpFlag = 1;
                                    } else {
                                       this.firstJumpFlag = 0;
                                    }
                                 }

                                 double var159 = 0.25999999999999995;
                                 if (mc.thePlayer.isPotionActive(Potion.moveSpeed) && mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() > 10) {
                                    int var174 = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
                                    var159 *= (double)1.0F + 0.135 * (double)(var174 + 1);
                                 }

                                 ArrayList var175 = new ArrayList();
                                 double var179 = this.lastSpeed - this.lastSpeed / (double)160.0F;
                                 double var197 = this.lastSpeed - (this.lastSpeed - var159) / 33.3;
                                 double var216 = this.lastSpeed - (this.lastSpeed - var159) * 0.020000000000000018;
                                 var175.add(var179);
                                 var175.add(var197);
                                 var175.add(var216);
                                 var175.sort((java.lang.Object p0, java.lang.Object p1) -> Double.compare(((Double) p0), ((Double) p1)));
                                 this.moveSpeed = (Double)var175.get(2) - (double)1.25E-5F;
                              }
                           } else {
                              double var144 = (double)0.0F;
                              MovementUtil.setJumpMotion(var67, this);
                              if (mc.thePlayer.isPotionActive(Potion.jump)) {
                                 var144 += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
                              }

                              var67.computeMoveEvent_2(mc.thePlayer.motionY = var67.getVal_2() + var144);
                              this.velocityBonus /= (double)5.0F;
                              this.moveSpeed = var121 * 2.19959724;
                              double var162 = (double)mc.thePlayer.movementInput.moveForward;
                              double var178 = (double)mc.thePlayer.movementInput.moveStrafe;
                              TargetStrafe var196 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                              float var206 = var178 == (double)0.0F && var162 > (double)0.0F ? var196.getStrafeYaw(mc.thePlayer.rotationYaw, var67.getVal_2()) : mc.thePlayer.rotationYaw;
                              boolean var215 = mc.thePlayer.rotationYaw != var206;
                              if (var162 == (double)0.0F && var178 == (double)0.0F) {
                                 mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                                 mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                                 var67.computeMoveEvent((double)0.0F);
                                 var67.computeMoveEvent_3((double)0.0F);
                                 if (mc.thePlayer.onGround) {
                                    this.smoothYaw = mc.thePlayer.rotationYaw;
                                 }
                              } else if (!var215) {
                                 if (var162 != (double)0.0F) {
                                    if (var162 < (double)0.0F) {
                                       var206 -= 180.0F;
                                    }

                                    if (var178 > (double)0.0F) {
                                       var206 += var162 > (double)0.0F ? -43.51F : 43.51F;
                                    } else if (var178 < (double)0.0F) {
                                       var206 += var162 > (double)0.0F ? 43.51F : -43.51F;
                                    }
                                 } else if (var178 > (double)0.0F) {
                                    var206 += -88.58F;
                                 } else if (var178 < (double)0.0F) {
                                    var206 += 88.58F;
                                 }
                              }

                              float var222 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var206));
                              float var227 = var215 ? ((Number)var196.computeSetting("STEPS").getValue()).floatValue() : 180.0F;
                              if (Math.abs(var222) >= var227) {
                                 var222 = MathHelper.clamp_float(var222, -var227, var227);
                              }

                              this.smoothYaw += var222;
                           }
                        } else {
                           this.moveSpeed = this.lastSpeed;
                           this.firstJumpFlag = 1;
                        }

                        this.moveSpeed = Math.max(this.moveSpeed, var121);
                        if (this.velocityBonus != (double)0.0F && this.velocityBonus <= 0.05) {
                           this.velocityBonus = (double)0.0F;
                        }

                        if (this.velocityBonus != (double)0.0F && speedState > 2) {
                           this.moveSpeed += this.velocityBonus;
                        }

                        if (speedState > 2) {
                           this.velocityBonus *= 0.66;
                        }

                        if (var140 > 1 && speedState > 0) {
                           double var147 = (double)mc.thePlayer.movementInput.moveForward;
                           double var165 = (double)mc.thePlayer.movementInput.moveStrafe;
                           TargetStrafe var181 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                           float var189 = var165 == (double)0.0F && var147 > (double)0.0F ? var181.getStrafeYaw(mc.thePlayer.rotationYaw, var67.getVal_2()) : mc.thePlayer.rotationYaw;
                           boolean var198 = mc.thePlayer.rotationYaw != var189;
                           if (var147 == (double)0.0F && var165 == (double)0.0F) {
                              mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                              mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                              var67.computeMoveEvent((double)0.0F);
                              var67.computeMoveEvent_3((double)0.0F);
                              if (mc.thePlayer.onGround) {
                                 this.smoothYaw = mc.thePlayer.rotationYaw;
                              }
                           } else if (!var198) {
                              if (var147 != (double)0.0F) {
                                 double var207 = var147;
                                 if (var147 > (double)0.0F) {
                                    var147 = (double)1.0F;
                                 } else if (var147 < (double)0.0F) {
                                    var147 = (double)1.0F;
                                    var189 = (float)((double)var189 - 179.83);
                                 }

                                 if (var165 != (double)0.0F) {
                                    var147 = (double)0.985F;
                                    if (var165 > (double)0.0F) {
                                       var189 = (float)((double)var189 + (var207 > (double)0.0F ? -44.5933 : 44.5933));
                                    } else if (var165 < (double)0.0F) {
                                       var189 = (float)((double)var189 + (var207 > (double)0.0F ? 44.5933 : -44.5933));
                                    }
                                 }
                              } else {
                                 if (var165 > (double)0.0F) {
                                    var189 = (float)((double)var189 + -89.453);
                                 } else if (var165 < (double)0.0F) {
                                    var189 = (float)((double)var189 + 89.453);
                                 }

                                 var147 = (double)0.985F;
                              }
                           }

                           float var208 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var189));
                           float var217 = var198 ? Math.min(((Number)this.steps.getValue()).floatValue(), ((Number)var181.computeSetting("STEPS").getValue()).floatValue()) : ((Number)this.steps.getValue()).floatValue();
                           if (Math.abs(var208) >= var217) {
                              var208 = MathHelper.clamp_float(var208, -var217, var217);
                           }

                           this.smoothYaw += var208;
                           double var223 = Math.cos(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           double var229 = Math.sin(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           var67.computeMoveEvent(var147 * this.moveSpeed * var223);
                           var67.computeMoveEvent_3(var147 * this.moveSpeed * var229);
                        }

                        if (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F) {
                           ++speedState;
                        }
                     }

                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var68 = (PlayerMotionEvent)var1;
                        if (var68.isPre()) {
                           double var96 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                           double var116 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                           this.lastSpeed = Math.sqrt(var96 * var96 + var116 * var116);
                           if ((Boolean)this.strafeFix.getValue() && HypixelUtil.isOnHypixel() && speedState > 0 && this.lastSpeed > (double)0.0F && !CombatUtil.isStandingInLiquid() && var68.isOnGround()) {
                              ++this.strafeFixTicks;
                              MovementUtil.applyHypixelMotion(var68, mc.thePlayer);
                           }
                        }
                     }
                     break;
                  case "HypixelSlow":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var65 = (MoveEvent)var1;
                        if (speedState < 0) {
                           ++speedState;
                           this.lastSpeed = (double)0.0F;
                           this.velocityBonus = (double)0.0F;
                           break;
                        }

                        double var93 = var65.getVal_2();
                        if (KillAura.jumpRequested && Client.getModuleManager().isClass(KillAura.class)) {
                           return;
                        }

                        if (this.stepTicks > 2) {
                           this.stepTicks = 0;
                        }

                        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           this.moveSpeed = this.getBaseMoveSpeed();
                        }

                        double var114 = MathUtil.round(mc.thePlayer.posY - (double)((int)mc.thePlayer.posY), 3);
                        boolean var129 = false;
                        if (!CombatUtil.isFeetInLiquid() && !mc.gameSettings.keyBindJump.L() && KillAura.getEntityLivingBase_2() == null && !mc.thePlayer.isPotionActive(Potion.jump) && var65.getVal_2() > (double)0.0F && !mc.thePlayer.isCollidedHorizontally && (var114 == MathUtil.round(0.42, 3) || var114 == MathUtil.round(0.92, 3) || var114 == MathUtil.round(0.545, 3) || var114 == MathUtil.round(0.482, 3))) {
                           EntityPlayerSP var10001 = mc.thePlayer;
                           var65.computeMoveEvent_2(var10001.motionY -= (double)0.5F);
                           var129 = true;
                        }

                        if (AutoPot.jumping) {
                           speedState = 0;
                           return;
                        }

                        double var139 = this.moveSpeed = this.getBaseMoveSpeed() * (mc.thePlayer.isInsideOfMaterial(Material.vine) ? (double)0.5F : (mc.thePlayer.isSneaking() ? 0.8 : (CombatUtil.isFeetInLiquid() ? 0.6 : (this.slowPenalty ? 0.53 : (mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 0.1, mc.thePlayer.posZ)).getBlock().slipperiness == 0.98F ? 2.4 : (double)1.0F)))));
                        if (speedState == 1 && mc.thePlayer.isCollidedVertically && (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F)) {
                           speedState = 2;
                        }

                        if (speedState != 2 || !mc.thePlayer.isCollidedVertically || !mc.thePlayer.onGround || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           if (speedState == 3) {
                              double var157 = 0.6375 * (this.lastSpeed - var139);
                              this.moveSpeed = this.lastSpeed - var157;
                           } else {
                              List var156 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                              if ((var156.size() > 0 || mc.thePlayer.isCollidedVertically) && speedState > 0) {
                                 speedState = mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F ? 0 : 1;
                              }

                              ArrayList var161 = new ArrayList();
                              double var172 = this.lastSpeed - this.lastSpeed / (double)160.0F;
                              double var187 = this.lastSpeed - (this.lastSpeed - var139) / 33.3;
                              double var204 = this.lastSpeed - (this.lastSpeed - var139) / (double)50.0F;
                              var161.add(var172);
                              var161.add(var187);
                              var161.add(var204);
                              var161.sort((java.lang.Object p0, java.lang.Object p1) -> Double.compare(((Double) p0), ((Double) p1)));
                              this.moveSpeed = (Double)var161.get(2) - (double)1.25E-5F;
                           }
                        } else {
                           double var155 = (double)0.42F;
                           if (mc.thePlayer.isPotionActive(Potion.jump)) {
                              var155 += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
                           }

                           var65.computeMoveEvent_2(mc.thePlayer.motionY = var155);
                           this.velocityBonus /= (double)2.0F;
                           mc.thePlayer.isAirBorne = true;
                           this.moveSpeed = var139 * 1.84445949644;
                           double var171 = (double)mc.thePlayer.movementInput.moveForward;
                           double var186 = (double)mc.thePlayer.movementInput.moveStrafe;
                           TargetStrafe var203 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                           float var22 = var186 == (double)0.0F && var171 > (double)0.0F ? var203.getStrafeYaw(mc.thePlayer.rotationYaw, var65.getVal_2()) : mc.thePlayer.rotationYaw;
                           boolean var220 = mc.thePlayer.rotationYaw != var22;
                           if (var171 == (double)0.0F && var186 == (double)0.0F) {
                              mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                              mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                              var65.computeMoveEvent((double)0.0F);
                              var65.computeMoveEvent_3((double)0.0F);
                              if (mc.thePlayer.onGround) {
                                 this.smoothYaw = mc.thePlayer.rotationYaw;
                              }
                           } else if (!var220) {
                              if (var171 != (double)0.0F) {
                                 if (var171 < (double)0.0F) {
                                    var22 -= 180.0F;
                                 }

                                 if (var186 > (double)0.0F) {
                                    var22 += var171 > (double)0.0F ? -43.51F : 43.51F;
                                 } else if (var186 < (double)0.0F) {
                                    var22 += var171 > (double)0.0F ? 43.51F : -43.51F;
                                 }
                              } else if (var186 > (double)0.0F) {
                                 var22 += -88.58F;
                              } else if (var186 < (double)0.0F) {
                                 var22 += 88.58F;
                              }
                           }

                           float var24 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var22));
                           float var228 = var220 ? ((Number)var203.computeSetting("STEPS").getValue()).floatValue() : 180.0F;
                           if (Math.abs(var24) >= var228) {
                              var24 = MathHelper.clamp_float(var24, -var228, var228);
                           }

                           this.smoothYaw += var24;
                        }

                        this.moveSpeed = Math.max(this.moveSpeed, var139);
                        if (this.velocityBonus != (double)0.0F && speedState >= 3) {
                           this.moveSpeed += this.velocityBonus;
                        }

                        this.velocityBonus *= 0.66;
                        if (speedState > 0) {
                           double var158 = (double)mc.thePlayer.movementInput.moveForward;
                           double var173 = (double)mc.thePlayer.movementInput.moveStrafe;
                           TargetStrafe var188 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                           float var20 = var173 == (double)0.0F && var158 > (double)0.0F ? var188.getStrafeYaw(mc.thePlayer.rotationYaw, var65.getVal_2()) : mc.thePlayer.rotationYaw;
                           boolean var205 = mc.thePlayer.rotationYaw != var20;
                           if (var158 == (double)0.0F && var173 == (double)0.0F) {
                              mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                              mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                              var65.computeMoveEvent((double)0.0F);
                              var65.computeMoveEvent_3((double)0.0F);
                              if (mc.thePlayer.onGround) {
                                 this.smoothYaw = mc.thePlayer.rotationYaw;
                              }
                           } else if (!var205) {
                              if (var158 != (double)0.0F) {
                                 double var213 = var158;
                                 if (var158 > (double)0.0F) {
                                    var158 = (double)1.0F;
                                 } else if (var158 < (double)0.0F) {
                                    var158 = (double)1.0F;
                                    var20 -= 180.0F;
                                 }

                                 if (var173 > (double)0.0F) {
                                    var20 += var213 > (double)0.0F ? -43.51F : 43.51F;
                                 } else if (var173 < (double)0.0F) {
                                    var20 += var213 > (double)0.0F ? 43.51F : -43.51F;
                                 }
                              } else {
                                 if (var173 > (double)0.0F) {
                                    var20 += -88.58F;
                                 } else if (var173 < (double)0.0F) {
                                    var20 += 88.58F;
                                 }

                                 var158 = (double)0.985F;
                              }
                           }

                           float var214 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var20));
                           float var221 = var205 ? ((Number)var188.computeSetting("STEPS").getValue()).floatValue() : (mc.thePlayer.hurtTime > 7 ? Math.max(((Number)this.steps.getValue()).floatValue(), 90.0F) : ((Number)this.steps.getValue()).floatValue());
                           if (Math.abs(var214) >= var221) {
                              var214 = MathHelper.clamp_float(var214, -var221, var221);
                           }

                           this.smoothYaw += var214;
                           double var226 = Math.cos(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           double var26 = Math.sin(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           double var28 = var65.getVal();
                           double var30 = var65.getVal_3();
                           var65.computeMoveEvent(var158 * this.moveSpeed * var226);
                           var65.computeMoveEvent_3(var158 * this.moveSpeed * var26);
                           double var32 = (double)0.0625F;
                           if (var129) {
                              List var34 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset(var65.getVal() * 1.513 * (double)3.25F, var65.getVal_2(), var65.getVal_3() * 1.513 * (double)3.25F).D(var32, var32, var32));
                              List var35 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset(var65.getVal() * 1.513 * (double)2.25F, var65.getVal_2(), var65.getVal_3() * 1.513 * (double)2.25F).D(var32, var32, var32));
                              List var36 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset(var65.getVal() * 1.513, var65.getVal_2(), var65.getVal_3() * 1.513).D(var32, var32, var32));
                              List var37 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset(var65.getVal() + (var65.getVal() - var65.getVal() / (double)159.0F), var65.getVal_2() - (double)0.42F, var65.getVal_3() + (var65.getVal_3() - var65.getVal_3() / (double)159.0F)).D(var32, var32, var32));
                              if (!var34.isEmpty() || !var35.isEmpty() || !var36.isEmpty() || var37.isEmpty() && !Client.getModuleManager().isClass(Scaffold.class)) {
                                 var65.computeMoveEvent_2(mc.thePlayer.motionY = var93);
                              }
                           }
                        }

                        if (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F) {
                           ++speedState;
                        }
                     }

                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var66 = (PlayerMotionEvent)var1;
                        if (var66.isPre()) {
                           double var94 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                           double var115 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                           this.lastSpeed = Math.sqrt(var94 * var94 + var115 * var115);
                           if (CombatUtil.isMoving() && speedState > 0) {
                              if (var66.getVal() % (double)0.015625F == (double)0.0F) {
                                 var66.computePlayerMotionEvent(var66.getVal() + 5.3424E-4);
                                 var66.computePlayerMotionEvent_3(false);
                              }

                              if (mc.thePlayer.motionY > 0.3) {
                                 var66.computePlayerMotionEvent_3(true);
                              }
                           }
                        }
                     }
                     break;
                  case "HypixelOld":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var63 = (MoveEvent)var1;
                        if (speedState < 0) {
                           ++speedState;
                           this.lastSpeed = (double)0.0F;
                           this.velocityBonus = (double)0.0F;
                           break;
                        }

                        if (this.stepTicks > 2) {
                           this.stepTicks = 0;
                        }

                        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           this.moveSpeed = this.getBaseMoveSpeed();
                        }

                        if (AutoPot.jumping) {
                           speedState = 0;
                           return;
                        }

                        double var91 = this.moveSpeed = this.getBaseMoveSpeed() * (mc.thePlayer.isInsideOfMaterial(Material.vine) ? (double)0.5F : (mc.thePlayer.isSneaking() ? 0.8 : (CombatUtil.isFeetInLiquid() ? 0.54 : (this.slowPenalty ? 0.53 : (mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 0.1, mc.thePlayer.posZ)).getBlock().slipperiness == 0.98F ? 2.4 : (double)1.0F)))));
                        if (speedState == 1 && mc.thePlayer.isCollidedVertically && (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F)) {
                           speedState = 2;
                        }

                        if (speedState != 2 || !mc.thePlayer.isCollidedVertically || !mc.thePlayer.onGround || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           if (speedState == 3) {
                              double var111 = 0.655;
                              if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
                                 if (mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() == 0) {
                                    var111 = 0.63;
                                 } else {
                                    var111 = 0.58;
                                 }
                              }

                              double var127 = var111 * (this.lastSpeed - var91);
                              this.moveSpeed = this.lastSpeed - var127;
                           } else {
                              List var110 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                              if ((var110.size() > 0 || mc.thePlayer.isCollidedVertically) && speedState > 0) {
                                 speedState = mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F ? 0 : 1;
                              }

                              ArrayList var119 = new ArrayList();
                              double var126 = this.lastSpeed - this.lastSpeed / (double)160.0F;
                              double var142 = this.lastSpeed - (this.lastSpeed - var91) / 33.3;
                              double var16 = this.lastSpeed - (this.lastSpeed - var91) / (double)50.0F;
                              var119.add(var126);
                              var119.add(var142);
                              var119.add(var16);
                              var119.sort((java.lang.Object p0, java.lang.Object p1) -> Double.compare(((Double) p0), ((Double) p1)));
                              this.moveSpeed = (Double)var119.get(2) - (double)1.25E-5F;
                           }
                        } else {
                           double var109 = (double)0.42F;
                           if (mc.thePlayer.isPotionActive(Potion.jump)) {
                              var109 += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
                           }

                           var63.computeMoveEvent_2(mc.thePlayer.motionY = var109);
                           mc.thePlayer.isAirBorne = true;
                           this.velocityBonus /= (double)2.0F;
                           this.moveSpeed = var91 * 2.2554453949644;
                        }

                        this.moveSpeed = Math.max(this.moveSpeed, var91);
                        if (this.velocityBonus != (double)0.0F && speedState >= 3) {
                           this.moveSpeed += this.velocityBonus;
                        }

                        this.velocityBonus *= 0.66;
                        if (speedState > 0) {
                           double var112 = (double)mc.thePlayer.movementInput.moveForward;
                           double var128 = (double)mc.thePlayer.movementInput.moveStrafe;
                           TargetStrafe var143 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
                           float var154 = var128 == (double)0.0F && var112 > (double)0.0F ? var143.getStrafeYaw(mc.thePlayer.rotationYaw, var63.getVal_2()) : mc.thePlayer.rotationYaw;
                           boolean var160 = mc.thePlayer.rotationYaw != var154;
                           if (var112 == (double)0.0F && var128 == (double)0.0F) {
                              mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
                              mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
                              var63.computeMoveEvent((double)0.0F);
                              var63.computeMoveEvent_3((double)0.0F);
                              if (mc.thePlayer.onGround) {
                                 this.smoothYaw = mc.thePlayer.rotationYaw;
                              }
                           } else if (!var160) {
                              if (var112 != (double)0.0F) {
                                 double var17 = var112;
                                 if (var112 > (double)0.0F) {
                                    var112 = (double)1.0F;
                                 } else if (var112 < (double)0.0F) {
                                    var112 = (double)1.0F;
                                    var154 -= 180.0F;
                                 }

                                 if (var128 > (double)0.0F) {
                                    var154 += (float)(var17 > (double)0.0F ? -45 : 45);
                                 } else if (var128 < (double)0.0F) {
                                    var154 += (float)(var17 > (double)0.0F ? 45 : -45);
                                 }
                              } else {
                                 if (var128 > (double)0.0F) {
                                    var154 += -90.0F;
                                 } else if (var128 < (double)0.0F) {
                                    var154 += 90.0F;
                                 }

                                 var112 = (double)0.985F;
                              }
                           }

                           float var170 = MathHelper.wrapAngleTo180_float(-(this.smoothYaw - var154));
                           float var18 = var160 ? ((Number)var143.computeSetting("STEPS").getValue()).floatValue() : (mc.thePlayer.hurtTime > 7 ? Math.max(((Number)this.steps.getValue()).floatValue(), 90.0F) : ((Number)this.steps.getValue()).floatValue());
                           if (Math.abs(var170) >= var18) {
                              var170 = MathHelper.clamp_float(var170, -var18, var18);
                           }

                           this.smoothYaw += var170;
                           double var19 = Math.cos(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           double var21 = Math.sin(Math.toRadians((double)(this.smoothYaw + 90.0F)));
                           double var23 = var63.getVal();
                           double var25 = var63.getVal_3();
                           var63.computeMoveEvent(var112 * this.moveSpeed * var19);
                           var63.computeMoveEvent_3(var112 * this.moveSpeed * var21);
                        }

                        if (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F) {
                           ++speedState;
                        }
                     }

                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var64 = (PlayerMotionEvent)var1;
                        if (var64.isPre()) {
                           double var92 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                           double var113 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                           this.lastSpeed = Math.sqrt(var92 * var92 + var113 * var113);
                           if (CombatUtil.isMoving() && speedState > 0 && (Boolean)this.strafeFix.getValue() && HypixelUtil.isOnHypixel()) {
                              if (var64.getVal() % (double)0.015625F == (double)0.0F) {
                                 var64.computePlayerMotionEvent(var64.getVal() + 5.3424E-4);
                                 var64.computePlayerMotionEvent_3(false);
                              }

                              if (mc.thePlayer.motionY > 0.3) {
                                 var64.computePlayerMotionEvent_3(true);
                              }
                           }
                        }
                     }
                     break;
                  case "Mineplex":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var62 = (MoveEvent)var1;
                        if (mc.thePlayer.isInWater()) {
                           return;
                        }

                        if ((mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F) && mc.thePlayer.isCollidedVertically && mc.thePlayer.onGround) {
                           double var90 = (double)0.42F;
                           if (mc.thePlayer.isPotionActive(Potion.jump)) {
                              var90 += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
                           }

                           var62.computeMoveEvent_2(mc.thePlayer.motionY = var90);
                        }

                        this.applyStrafeMovement(var62, (double)0.44F);
                     }
                     break;
                  case "OldSlow":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var60 = (MoveEvent)var1;
                        if (speedState < 0) {
                           this.lastSpeed = (double)0.0F;
                           this.velocityBonus = (double)0.0F;
                           break;
                        }

                        if (this.stepTicks > 2) {
                           this.stepTicks = 0;
                        }

                        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           this.moveSpeed = this.getBaseMoveSpeed();
                        }

                        if (speedState != 1 || !mc.thePlayer.isCollidedVertically || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           if (speedState != 2 || !mc.thePlayer.isCollidedVertically || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                              if (speedState == 3) {
                                 double var88 = 0.66 * (this.lastSpeed - this.getBaseMoveSpeed());
                                 this.moveSpeed = this.lastSpeed - var88;
                              } else {
                                 List var87 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                                 if ((!var87.isEmpty() || mc.thePlayer.isCollidedVertically) && speedState > 0) {
                                    if (1.35 * this.getBaseMoveSpeed() - 0.01 > this.moveSpeed) {
                                       speedState = 0;
                                    } else {
                                       speedState = mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F ? 0 : 1;
                                    }
                                 }

                                 this.moveSpeed = this.lastSpeed - this.lastSpeed / (double)159.0F;
                              }
                           } else {
                              var60.computeMoveEvent_2(mc.thePlayer.motionY = (double)0.42F);
                              this.moveSpeed *= 1.749;
                           }
                        } else {
                           this.moveSpeed = (double)0.25F + this.getBaseMoveSpeed() - 0.01;
                        }

                        this.moveSpeed = Math.max(this.moveSpeed, this.getBaseMoveSpeed());
                        if (speedState > 0) {
                           this.applyStrafeMovement(var60, this.moveSpeed);
                        }

                        if (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F || speedState < 1) {
                           ++speedState;
                        }
                     }

                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var61 = (PlayerMotionEvent)var1;
                        if (var61.isPre()) {
                           double var89 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                           double var108 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                           this.lastSpeed = Math.sqrt(var89 * var89 + var108 * var108);
                        }
                     }
                     break;
                  case "YPort":
                     if (speedState <= 1) {
                        ++speedState;
                        this.lastSpeed = (double)0.0F;
                        this.velocityBonus = (double)0.0F;
                     } else {
                        if (var1 instanceof MoveEvent) {
                           MoveEvent var58 = (MoveEvent)var1;
                           if (mc.thePlayer.onGround || speedState == 3) {
                              if (!mc.thePlayer.isCollidedHorizontally && (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F)) {
                                 if (speedState == 2) {
                                    this.moveSpeed = this.getBaseMoveSpeed();
                                    this.moveSpeed *= 1.633;
                                    speedState = 3;
                                 } else if (speedState == 3) {
                                    speedState = 2;
                                    double var83 = (double)0.75F * (this.lastSpeed - this.getBaseMoveSpeed());
                                    this.moveSpeed = this.lastSpeed - var83;
                                 } else {
                                    List var84 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                                    if (!var84.isEmpty() || mc.thePlayer.isCollidedVertically) {
                                       speedState = 1;
                                    }

                                    this.moveSpeed = this.lastSpeed - this.lastSpeed / (double)159.0F;
                                 }
                              } else {
                                 this.moveSpeed = this.getBaseMoveSpeed();
                                 this.lastSpeed = (double)0.0F;
                                 this.velocityBonus = (double)0.0F;
                              }

                              this.moveSpeed = Math.max(this.moveSpeed, this.getBaseMoveSpeed());
                              this.applyStrafeMovement(var58, this.moveSpeed);
                           }
                        }

                        if (var1 instanceof PlayerMotionEvent) {
                           PlayerMotionEvent var59 = (PlayerMotionEvent)var1;
                           if (var59.isPre()) {
                              if (speedState == 3) {
                                 double var85 = (double)0.42F;
                                 if (mc.thePlayer.isPotionActive(Potion.jump)) {
                                    var85 += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
                                 }

                                 var59.computePlayerMotionEvent_3(false);
                                 var59.computePlayerMotionEvent(var59.getVal() + var85);
                              }

                              double var86 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                              double var107 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                              this.lastSpeed = Math.sqrt(var86 * var86 + var107 * var107);
                           }
                        }
                     }
                     break;
                  case "Hop":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var56 = (MoveEvent)var1;
                        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           this.moveSpeed = this.getBaseMoveSpeed();
                        }

                        if (speedState == 1 && mc.thePlayer.isCollidedVertically && (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F)) {
                           this.moveSpeed = 1.35 + this.getBaseMoveSpeed() - 0.01;
                        }

                        if (speedState != 2 || !mc.thePlayer.isCollidedVertically || !mc.thePlayer.onGround || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           if (speedState == 3) {
                              double var80 = 0.66 * (this.lastSpeed - this.getBaseMoveSpeed());
                              this.moveSpeed = this.lastSpeed - var80;
                           } else {
                              List var81 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                              if ((!var81.isEmpty() || mc.thePlayer.isCollidedVertically) && speedState > 0) {
                                 speedState = mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F ? 0 : 1;
                              }

                              this.moveSpeed = this.lastSpeed - this.lastSpeed / (double)159.0F;
                           }
                        } else {
                           var56.computeMoveEvent_2(mc.thePlayer.motionY = (double)0.42F);
                           mc.thePlayer.isAirBorne = true;
                           this.moveSpeed *= 1.533;
                        }

                        this.moveSpeed = Math.max(this.moveSpeed, this.getBaseMoveSpeed());
                        if (speedState > 0) {
                           this.applyStrafeMovement(var56, this.moveSpeed);
                        }

                        if (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F) {
                           ++speedState;
                        }
                     }

                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var57 = (PlayerMotionEvent)var1;
                        if (var57.isPre()) {
                           double var82 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                           double var106 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                           this.lastSpeed = Math.sqrt(var82 * var82 + var106 * var106);
                        }
                     }
                     break;
                  case "OnGround":
                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var55 = (PlayerMotionEvent)var1;
                        if (var55.isPre()) {
                           mc.timer.timerSpeed = 1.065F + (float)Math.random() * 0.2F;
                           double var79 = (double)mc.thePlayer.movementInput.moveForward;
                           double var105 = (double)mc.thePlayer.movementInput.moveStrafe;
                           if ((var79 != (double)0.0F || var105 != (double)0.0F) && !mc.thePlayer.isJumping && !mc.thePlayer.isInWater() && !mc.thePlayer.isOnLadder() && !mc.thePlayer.isCollidedHorizontally) {
                              var55.computePlayerMotionEvent(mc.thePlayer.posY + (double)(mc.thePlayer.ticksExisted % 2 != 0 ? 0.42F : 0.0F));
                           }

                           this.moveSpeed = Math.max(mc.thePlayer.ticksExisted % 2 == 0 ? (double)2.0F + 0.084541487 + (double)((int)(Math.random() * 0.09878956)) : (double)1.0F + 0.3291651713 + (double)((int)(Math.random() * 0.396541521)), this.getBaseMoveSpeed());
                           float var125 = mc.thePlayer.rotationYaw;
                           if (mc.thePlayer.fallDistance > 0.0F) {
                              this.moveSpeed = this.getBaseMoveSpeed();
                              mc.timer.timerSpeed = 0.7F;
                           }

                           if (var79 == (double)0.0F && var105 == (double)0.0F) {
                              mc.thePlayer.motionX = (double)0.0F;
                              mc.thePlayer.motionZ = (double)0.0F;
                           } else {
                              if (var79 != (double)0.0F) {
                                 if (var105 > (double)0.0F) {
                                    var125 += (float)(var79 > (double)0.0F ? -45 : 45);
                                 } else if (var105 < (double)0.0F) {
                                    var125 += (float)(var79 > (double)0.0F ? 45 : -45);
                                 }

                                 var105 = (double)0.0F;
                                 if (var79 > (double)0.0F) {
                                    var79 = 0.15;
                                 } else if (var79 < (double)0.0F) {
                                    var79 = -0.15;
                                 }
                              }

                              if (var105 > (double)0.0F) {
                                 var105 = 0.15;
                              } else if (var105 < (double)0.0F) {
                                 var105 = -0.15;
                              }

                              double var13 = Math.cos(Math.toRadians((double)(var125 + 90.0F)));
                              double var15 = Math.sin(Math.toRadians((double)(var125 + 90.0F)));
                              mc.thePlayer.motionX = var79 * this.moveSpeed * var13 + var105 * this.moveSpeed * var15;
                              mc.thePlayer.motionZ = var79 * this.moveSpeed * var15 - var105 * this.moveSpeed * var13;
                           }
                        }
                     }
                     break;
                  case "OldHop":
                     if (var1 instanceof MoveEvent) {
                        MoveEvent var53 = (MoveEvent)var1;
                        if (mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           this.moveSpeed = this.getBaseMoveSpeed();
                        }

                        if (speedState != 1 || !mc.thePlayer.isCollidedVertically || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                           if (speedState != 2 || !mc.thePlayer.isCollidedVertically || mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F) {
                              if (speedState == 3) {
                                 double var76 = 0.66 * (this.lastSpeed - this.getBaseMoveSpeed());
                                 this.moveSpeed = this.lastSpeed - var76;
                              } else {
                                 List var77 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, mc.thePlayer.motionY, (double)0.0F));
                                 if ((!var77.isEmpty() || mc.thePlayer.isCollidedVertically) && speedState > 0) {
                                    if (1.35 * this.getBaseMoveSpeed() - 0.01 > this.moveSpeed) {
                                       speedState = 0;
                                    } else {
                                       speedState = mc.thePlayer.moveForward == 0.0F && mc.thePlayer.moveStrafing == 0.0F ? 0 : 1;
                                    }
                                 }

                                 this.moveSpeed = this.lastSpeed - this.lastSpeed / (double)159.0F;
                              }
                           } else {
                              double var75 = (double)0.42F;
                              if (mc.thePlayer.isPotionActive(Potion.jump)) {
                                 var75 += (double)((float)(mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F);
                              }

                              var53.computeMoveEvent_2(mc.thePlayer.motionY = var75);
                              this.moveSpeed *= 2.149;
                           }
                        } else {
                           this.moveSpeed = (double)0.25F + this.getBaseMoveSpeed() - 0.01;
                        }

                        this.moveSpeed = Math.max(this.moveSpeed, this.getBaseMoveSpeed());
                        if (speedState > 0) {
                           this.applyStrafeMovement(var53, this.moveSpeed);
                        }

                        if (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F) {
                           ++speedState;
                        }
                     }

                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var54 = (PlayerMotionEvent)var1;
                        if (var54.isPre()) {
                           double var78 = mc.thePlayer.posX - mc.thePlayer.prevPosX;
                           double var10 = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
                           this.lastSpeed = Math.sqrt(var78 * var78 + var10 * var10);
                        }
                     }
                     break;
                  case "CollisionSpeed":
                     if (var1 instanceof PlayerMotionEvent) {
                        PlayerMotionEvent var52 = (PlayerMotionEvent)var1;
                        if (var52.isPre() && CombatUtil.isMoving()) {
                           AxisAlignedBB var8 = mc.thePlayer.getEntityBoundingBox().p((double)1.0F, (double)1.0F, (double)1.0F);
                           long var9 = mc.theWorld.loadedEntityList.stream().filter((java.lang.Object p0) -> Speed.lambda$onEvent$0(((net.minecraft.entity.Entity) p0))).filter((java.lang.Object p0) -> Speed.lambda$onEvent$1(((net.minecraft.entity.Entity) p0))).filter((java.lang.Object p0) -> Speed.lambda$onEvent$2(((net.minecraft.entity.Entity) p0))).filter((java.lang.Object p0) -> Speed.lambda$onEvent$3(((net.minecraft.entity.Entity) p0))).filter((java.lang.Object p0) -> Speed.lambda$onEvent$4(((net.minecraft.entity.Entity) p0))).filter((java.lang.Object p0) -> Speed.lambda$onEvent$5((net.minecraft.util.AxisAlignedBB)null, ((net.minecraft.entity.Entity) p0))).count();
                           float var11 = mc.thePlayer.rotationYaw;
                           if (mc.gameSettings.keyBindBack.isPressed()) {
                              var11 += 180.0F;
                              if (mc.gameSettings.keyBindLeft.isPressed()) {
                                 var11 += 45.0F;
                              } else if (mc.gameSettings.keyBindRight.isPressed()) {
                                 var11 -= 45.0F;
                              }
                           } else if (mc.gameSettings.keyBindForward.isPressed()) {
                              if (mc.gameSettings.keyBindLeft.isPressed()) {
                                 var11 -= 45.0F;
                              } else if (mc.gameSettings.keyBindRight.isPressed()) {
                                 var11 += 45.0F;
                              }
                           } else if (mc.gameSettings.keyBindRight.isPressed()) {
                              var11 += 90.0F;
                           } else if (mc.gameSettings.keyBindLeft.isPressed()) {
                              var11 -= 90.0F;
                           }

                           double var12 = Math.toRadians((double)var11);
                           double var14 = 0.1 * (double)var9;
                           mc.thePlayer.addVelocity(-Math.sin(var12) * var14, (double)0.0F, Math.cos(var12) * var14);
                        }
                     }
               }

            }
         }
      }
   }

   public void applyStrafeMovement(MoveEvent var1, double var2) {
      double var5 = (double)mc.thePlayer.movementInput.moveForward;
      double var7 = (double)mc.thePlayer.movementInput.moveStrafe;
      TargetStrafe var9 = (TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class);
      float var10 = var7 == (double)0.0F && var5 > (double)0.0F ? var9.getStrafeYaw(mc.thePlayer.rotationYaw, var1.getVal_2()) : mc.thePlayer.rotationYaw;
      boolean var11 = mc.thePlayer.rotationYaw != var10;
      if (var5 == (double)0.0F && var7 == (double)0.0F) {
         mc.thePlayer.setPosition(mc.thePlayer.posX + (double)1.0F, mc.thePlayer.posY, mc.thePlayer.posZ + (double)1.0F);
         mc.thePlayer.setPosition(mc.thePlayer.prevPosX, mc.thePlayer.posY, mc.thePlayer.prevPosZ);
         var1.computeMoveEvent((double)0.0F);
         var1.computeMoveEvent_3((double)0.0F);
      } else if (var5 != (double)0.0F && !var11) {
         if (var7 > (double)0.0F) {
            var10 += (float)(var5 > (double)0.0F ? -45 : 45);
         } else if (var7 < (double)0.0F) {
            var10 += (float)(var5 > (double)0.0F ? 45 : -45);
         }

         var7 = (double)0.0F;
         if (var5 > (double)0.0F) {
            var5 = (double)1.0F;
         } else if (var5 < (double)0.0F) {
            var5 = (double)-1.0F;
         }
      }

      var1.computeMoveEvent(var5 * var2 * Math.cos(Math.toRadians((double)(var10 + 90.0F))) + var7 * var2 * Math.sin(Math.toRadians((double)(var10 + 90.0F))));
      var1.computeMoveEvent_3(var5 * var2 * Math.sin(Math.toRadians((double)(var10 + 90.0F))) - var7 * var2 * Math.cos(Math.toRadians((double)(var10 + 90.0F))));
   }

   public static boolean lambda$onEvent$5(AxisAlignedBB var0, Entity var1) {
      return var1.getEntityBoundingBox().intersectsWith(var0);
   }

   public static boolean lambda$onEvent$4(Entity var0) {
      return !(var0 instanceof EntityArmorStand);
   }

   public static boolean lambda$onEvent$3(Entity var0) {
      return var0 instanceof EntityLivingBase;
   }

   public static boolean lambda$onEvent$2(Entity var0) {
      return !var0.isDead;
   }

   public static boolean lambda$onEvent$1(Entity var0) {
      return var0.getEntityId() > 0;
   }

   public static boolean lambda$onEvent$0(Entity var0) {
      return var0 != mc.thePlayer;
   }
}
