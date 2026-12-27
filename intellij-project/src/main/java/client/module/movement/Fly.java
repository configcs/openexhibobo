package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MoveEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.CombatUtil;
import client.util.ModeSetting;
import client.util.MovementUtil;
import client.util.Setting;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import net.minecraft.block.BlockAir;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;

public class Fly extends Module {
   public ModeSetting modeSetting = new ModeSetting("Modes", "Normal", new String[]{"Normal", "Vanilla", "Mospixel"});
   public float savedFallDistance;
   public Timer timer = new Timer();
   public Timer timer_2 = new Timer();
   boolean motionCancelled = false;
   public static final long TELEPORT_GRACE_MS = 1000L;

   public Fly(ModuleInfo var1) {
      super(var1);
      this.isSetting(new Setting("MODES", this.modeSetting, "No fall damage bypass methods."));
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerMotionEvent.class, MoveEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null && !CombatUtil.isFeetInLiquid() && !CombatUtil.isStandingInLiquid() && mc.thePlayer.capabilities.allowEdit && !mc.thePlayer.capabilities.allowFlying && !mc.thePlayer.isSpectator()) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1.getEvent();
            if (var3.getPacket() instanceof S08PacketPlayerPosLook) {
               this.timer_2.reset();
            }

            if (this.modeSetting.getText_2().equalsIgnoreCase("Normal") && mc.thePlayer.motionY < (double)0.0F && (double)mc.thePlayer.fallDistance > 2.124) {
               if (var3.getPacket() instanceof C03PacketPlayer) {
                  C03PacketPlayer var4 = (C03PacketPlayer)var3.getPacket();
                  if (var4.isMoving() && var4.P()) {
                     var3.setPacket(new C03PacketPlayer$C04PacketPlayerPosition(var4.E, var4.O, var4.a, var4.onGround));
                  }
               } else if (var3.getPacket() instanceof C02PacketUseEntity) {
                  C02PacketUseEntity var11 = (C02PacketUseEntity)var3.getPacket();
                  if (var11.getAction().equals(C02PacketUseEntity$Action.ATTACK)) {
                     var3.setCancelled(true);
                  }
               }
            }
         }

         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var10 = (PlayerMotionEvent)var1;
            if (!this.timer_2.matches(TELEPORT_GRACE_MS) || HypixelUtil.isScoreboardTitleContaining("PIT")) {
               this.savedFallDistance = 0.0F;
               return;
            }

            if (this.savedFallDistance > mc.thePlayer.fallDistance || mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically) {
               this.savedFallDistance = 0.0F;
            }

            if (this.modeSetting.getText_2().equalsIgnoreCase("Normal")) {
               if (mc.thePlayer.motionY < (double)0.0F && (double)mc.thePlayer.fallDistance > 2.124) {
                  double var12 = mc.thePlayer.motionY;
                  double var6 = (double)(mc.thePlayer.fallDistance - this.savedFallDistance);
                  double var8 = var6 + -((var12 - 0.08) * (double)0.98F);
                  if (var8 >= (double)3.0F && mc.thePlayer.posY > (double)50.0F && mc.thePlayer.posY < (double)255.0F) {
                     if (this.hasBlockBelow() && var12 > (double)-4.0F && var10.isPost()) {
                        if (!this.motionCancelled) {
                           this.savedFallDistance = mc.thePlayer.fallDistance;
                           MovementUtil.handlePlayerMotion(var10);
                           this.motionCancelled = true;
                           return;
                        }

                        this.motionCancelled = false;
                     }

                     if (var10.isPost() && this.motionCancelled) {
                        this.motionCancelled = false;
                     }
                  }
               } else {
                  this.motionCancelled = false;
               }
            }

            if (this.modeSetting.getText_2().equalsIgnoreCase("Vanilla") && (double)mc.thePlayer.fallDistance > (double)3.0F) {
               var10.computePlayerMotionEvent_3(true);
            }

            if (this.modeSetting.getText_2().equalsIgnoreCase("Mospixel") && var10.isPre() && (double)mc.thePlayer.fallDistance > (double)3.0F) {
               var10.computePlayerMotionEvent_3(mc.thePlayer.ticksExisted % 2 == 0);
            }
         }

      }
   }

   public boolean hasBlockBelow() {
      for(int var2 = (int)mc.thePlayer.posY; var2 >= 0; --var2) {
         double[][] var3 = new double[][]{{(double)0.0F, (double)0.0F}, {-0.35, -0.35}, {-0.35, 0.35}, {0.35, 0.35}, {0.35, -0.35}};

         for(double[] var7 : var3) {
            double var8 = var7[0];
            double var10 = var7[1];
            double var12 = var8 + mc.thePlayer.posX;
            double var14 = (double)var2;
            double var16 = var10 + mc.thePlayer.posZ;
            BlockPos var18 = new BlockPos(var12, var14, var16);
            if (!(mc.theWorld.getBlockState(var18).getBlock() instanceof BlockAir)) {
               return true;
            }
         }
      }

      return false;
   }
}
