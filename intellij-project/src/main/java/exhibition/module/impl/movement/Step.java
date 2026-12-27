package exhibition.module.impl.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MovementEvent;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.network.PacketUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.combat.AutoPot;
import exhibition.util.Timer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;

public class Step extends Module {
   public double[] valArray;
   public int slowTicks = 0;
   public Setting timer = new Setting("TIMER", false, "Timer (Helps bypass)");
   public Setting delay = new Setting("DELAY", 150, "The delay that must pass before you step again.", (double)50.0F, (double)0.0F, (double)500.0F);
   public Setting speedCheck = new Setting("SPEED-CHECK", false, "Disables step when using Speed.");
   public Timer timer_2 = new Timer();
   public static final double[] valArray_2 = new double[]{(double)0.42F, 0.7531999805212024};

   public Step(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("TIMER", this.timer);
      this.settingMap.put(this.delay.getText(), this.delay);
      this.settingMap.put(this.speedCheck.getText(), this.speedCheck);
   }

   @EventSubscribe(
      x = {MovementEvent.class, GameTickEvent.class, PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof MovementEvent) {
         if ((Boolean)this.speedCheck.getValue() && Client.getModuleManager().isClass(Speed.class)) {
            return;
         }

         if (mc.gameSettings.keyBindJump.isKeyDown()) {
            return;
         }

         if (Client.getModuleManager().isClass(LongJump.class) || AutoPot.splashing) {
            var1.setCancelled(true);
            return;
         }

         MovementEvent var3 = (MovementEvent)var1;

         try {
            if (!mc.thePlayer.onGround || !mc.thePlayer.isCollidedVertically) {
               return;
            }

            if (this.timer_2.matches((long)((Number)this.delay.getValue()).intValue())) {
               if (var3.isPreMove()) {
                  var3.setVal((double)1.0F);
                  var3.setModified(true);
               } else if (var3.isModified()) {
                  if ((Boolean)this.timer.getValue()) {
                     this.slowTicks = 1;
                     mc.timer.timerSpeed = 0.5F;
                  }

                  this.valArray = valArray_2;

                  for(double var7 : this.valArray) {
                     PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + var7, mc.thePlayer.posZ, false));
                  }

                  var3.setModified(false);
                  KillAura.critJumpPhase = 0;
                  Speed.speedState = 0;
               }
            }
         } catch (Exception var9) {
            var9.printStackTrace();
         }
      }

      if (var1 instanceof PlayerTickEvent && this.slowTicks >= 0) {
         --this.slowTicks;
         if (this.slowTicks <= 0) {
            mc.timer.timerSpeed = 1.0F;
            this.timer_2.reset();
         }
      }

   }

   public void onDisable() {
      float var1 = mc.timer.timerSpeed;
      if (var1 == 0.4582F || var1 == 0.30523F || var1 == 0.20526F) {
         mc.timer.timerSpeed = 1.0F;
         this.slowTicks = -1;
      }

   }
}
