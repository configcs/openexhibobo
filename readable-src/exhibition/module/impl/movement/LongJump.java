package exhibition.module.impl.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.event.RenderGuiEvent;
import client.event.StrafeEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.movement.Scaffold;
import client.network.PacketUtil;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.CombatUtil;
import client.util.ModeSetting;
import client.util.MoveHelperUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.combat.AutoPot;
import exhibition.util.Timer;
import java.util.Objects;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.MathHelper;

public class LongJump extends Module {
   public final Setting toggle = new Setting("TOGGLE", true, "Toggles off on landing. (Not for Autism)");
   public final Setting progress = new Setting("PROGRESS", true, "Show a progress bar on screen.");
   public ModeSetting jumpMode = new ModeSetting("Mode", "Vanilla", new String[]{"Vanilla", "FireBall"});
   public int jumpTicks = 0;
   public boolean awaitingLanding = false;
   public int previousSlot = -1;
   public Timer timer = new Timer();

   public LongJump(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.toggle, this.progress});
      this.isSetting(new Setting("MODE", this.jumpMode, "which methods will you use to longjump"));
   }

   public void onDisable() {
      if (mc.thePlayer != null) {
         this.jumpTicks = 0;
         this.awaitingLanding = false;
         this.previousSlot = -1;
      }
   }

   public boolean isFastMovementActive() {
      return false;
   }

   public int findFireballSlot() {
      if (mc.thePlayer == null) {
         return -1;
      } else {
         for(int var2 = 0; var2 < 9; ++var2) {
            ItemStack var3 = mc.thePlayer.inventory.getStackInSlot(var2);
            if (var3 != null && var3.getItem() instanceof ItemFireball) {
               return var2;
            }
         }

         return -1;
      }
   }

   public void onEnable() {
      if (mc.thePlayer != null) {
         AutoPot var2 = (AutoPot)Client.getModuleManager().getObjectForClass(AutoPot.class);
         if (var2.isEnabled()) {
            var2.resetJumpTimer();
         }

         if (AutoPot.jumpTicks > 0) {
            this.toggle();
            NotificationManager.getInstance().postNotification("LongJump Disabled", "Blocked due to jump pot.", 1000L, NotificationType.notificationType);
         } else if (this.jumpMode.getText_2().equalsIgnoreCase("FireBall") && this.findFireballSlot() == -1) {
            this.toggle();
            NotificationManager.getInstance().postNotification("LongJump Disabled", "You dont have fireball in your hotbar.", 1000L, NotificationType.notificationType);
         } else if (!mc.thePlayer.onGround) {
            this.toggle();
            NotificationManager.getInstance().postNotification("LongJump Disabled", "You can only toggle LongJump when you are on ground.", 1000L, NotificationType.notificationType);
         } else {
            if (this.jumpMode.getText_2().equalsIgnoreCase("Vanilla") && mc.thePlayer.onGround && CombatUtil.isMoving()) {
               mc.thePlayer.jump();
               MoveHelperUtil.setMotion((double)1.0F, mc.thePlayer.rotationYaw);
            }

            Module[] var3 = new Module[]{(Module)Client.getModuleManager().getObjectForClass(Phase.class), (Module)Client.getModuleManager().getObjectForClass(Fly.class), (Module)Client.getModuleManager().getObjectForClass(Speed.class), (Module)Client.getModuleManager().getObjectForClass(Scaffold.class)};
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

            this.timer.reset();
         }
      }
   }

   public boolean isActive() {
      return this.isEnabled();
   }

   @EventSubscribe(
      x = {PacketEvent.class, GameTickEvent.class, StrafeEvent.class, RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1.getEvent();
            Packet var4 = var3.getPacket();
            if (var4 instanceof S08PacketPlayerPosLook) {
               NotificationManager.getInstance().postNotification("LagBack check!", "Disabled LongJump.", 750L, NotificationType.notificationType_3);
               this.toggle();
               this.onDisable();
            }
         }

         if (var1 instanceof GameTickEvent) {
            GameTickEvent var16 = (GameTickEvent)var1.getEvent();
            if (var16.isPreTick()) {
               if (!mc.thePlayer.onGround || this.jumpTicks > 11 || this.findFireballSlot() == -1) {
                  this.awaitingLanding = true;
               }

               if (mc.thePlayer.onGround && this.awaitingLanding) {
                  if ((Boolean)this.toggle.getValue()) {
                     NotificationManager.getInstance().postNotification("Movement Check", "Disabled due to auto toggle.", 1000L, NotificationType.notificationType);
                     this.toggle();
                     this.onDisable();
                  }

                  if (!this.jumpMode.getText_2().equalsIgnoreCase("Vanilla") && this.findFireballSlot() == -1) {
                     NotificationManager.getInstance().postNotification("Movement Check", "Disabled due to ran out off fireball.", 1000L, NotificationType.notificationType);
                     this.toggle();
                     this.onDisable();
                  }

                  this.jumpTicks = 0;
                  this.timer.reset();
               }

               ++this.jumpTicks;
               switch (this.jumpMode.getText_2()) {
                  case "Vanilla":
                     if (mc.thePlayer.onGround && CombatUtil.isMoving() && this.jumpTicks >= 20) {
                        mc.thePlayer.jump();
                        MoveHelperUtil.setMotion((double)1.0F, getMovementYaw(mc.thePlayer.rotationYaw, (float)getForwardInput(), (float)getStrafeInput()));
                        this.jumpTicks = 0;
                     }

                     MoveHelperUtil.setMotion(MoveHelperUtil.getHorizontalSpeed(), getMovementYaw(mc.thePlayer.rotationYaw, (float)getForwardInput(), (float)getStrafeInput()));
                     break;
                  case "FireBall":
                     if (this.jumpTicks < 4 && !this.awaitingLanding) {
                        Client.silentRotationHandler.setRotation(new float[]{mc.thePlayer.rotationYaw - 180.0F, 89.4F});
                        if (this.jumpTicks == 1) {
                           int var6 = this.findFireballSlot();
                           if (var6 != -1) {
                              this.previousSlot = mc.thePlayer.inventory.currentItem;
                              mc.thePlayer.inventory.currentItem = var6;
                           }
                        }

                        if (this.jumpTicks == 2) {
                           PacketUtil.processPacket_2(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
                        }

                        if (this.jumpTicks == 3 && this.previousSlot != -1) {
                           mc.thePlayer.inventory.currentItem = this.previousSlot;
                           this.previousSlot = -1;
                        }
                     }

                     if ((Boolean)this.toggle.getValue() && this.jumpTicks >= 15) {
                        NotificationManager.getInstance().postNotification("Movement Check", "Disabled due to auto toggle.", 1000L, NotificationType.notificationType);
                        this.toggle();
                        this.onDisable();
                     }
               }
            }
         }

         if (var1 instanceof StrafeEvent && this.jumpMode.getText_2().equals("FireBall") && mc.thePlayer.onGround && this.jumpTicks == 5) {
            mc.thePlayer.jump();
         }

         if (var1 instanceof RenderGuiEvent && Objects.equals(this.jumpMode.getText_2(), "FireBall") && this.jumpTicks <= 14) {
            ScaledResolution var17 = new ScaledResolution(mc);
            double var19 = var17.getScaledWidth_double() / (double)2.0F;
            double var20 = var17.getScaledHeight_double() / (double)2.0F - (double)30.0F;
            byte var8 = 80;
            double var9 = (double)var8 / (double)2.0F;
            RenderUtil.drawBorderedRect(var19 - var9, var20 - (double)2.0F, var19 + var9, var20 + (double)2.0F, (double)1.0F, ColorUtil.grayscale(0, 100), ColorUtil.grayscale(0, 150));
            float var11 = (float)this.timer.getTimeSinceReset();
            float var12 = var11 + 1.0F;
            float var13 = var12 + (var11 - var12) * mc.timer.renderPartialTicks;
            double var14 = (double)(var8 - 2) * Math.max(Math.min((double)var13 / (double)750.0F, (double)1.0F), (double)0.0F);
            RenderUtil.drawRectImmediate(var19 - var9 + (double)1.0F, var20 - (double)1.0F, var19 - var9 + (double)1.0F + var14, var20 + (double)1.0F, ColorPalette.colorRGBA_7.toArgb());
         }

      }
   }

   public static int getForwardInput() {
      int var0 = 0;
      if (mc.gameSettings.keyBindForward.isKeyDown()) {
         ++var0;
      }

      if (mc.gameSettings.keyBindBack.isKeyDown()) {
         --var0;
      }

      return var0;
   }

   public static int getStrafeInput() {
      int var0 = 0;
      if (mc.gameSettings.keyBindLeft.isKeyDown()) {
         ++var0;
      }

      if (mc.gameSettings.keyBindRight.isKeyDown()) {
         --var0;
      }

      return var0;
   }

   public static float getMovementYaw(float var0, float var1, float var2) {
      TargetStrafe var3 = (TargetStrafe)((TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class)).getModule();
      if (var3.isEnabled() && !Float.isNaN(var3.getStrafeYaw(mc.thePlayer.rotationYaw, mc.thePlayer.motionY))) {
         return var3.getStrafeYaw(mc.thePlayer.rotationYaw, mc.thePlayer.motionY);
      } else {
         if (var1 < 0.0F) {
            var0 += 180.0F;
         }

         if (var2 != 0.0F) {
            float var4 = var1 == 0.0F ? 1.0F : 0.5F * Math.signum(var1);
            var0 += -90.0F * var4 * Math.signum(var2);
         }

         return MathHelper.wrapAngleTo180_float(var0);
      }
   }
}
