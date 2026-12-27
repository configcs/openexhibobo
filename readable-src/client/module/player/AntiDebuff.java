package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.RenderGuiEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.CombatUtil;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.potion.Potion;

public class AntiDebuff extends Module {
   public AntiDebuff(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent var3) {
         if (var3.isPre()) {
            if (CombatUtil.isStandingInLiquid()) {
               return;
            }

            if (mc.thePlayer.isPotionActive(Potion.blindness.getId())) {
               mc.thePlayer.removePotionEffect(Potion.blindness.getId());
            }

            if (mc.thePlayer.isPotionActive(Potion.confusion.getId())) {
               mc.thePlayer.removePotionEffect(Potion.confusion.getId());
            }

            if (mc.thePlayer.isPotionActive(Potion.digSlowdown.getId())) {
               mc.thePlayer.removePotionEffect(Potion.digSlowdown.getId());
            }

            if (mc.thePlayer.isPotionActive(Potion.moveSlowdown.getId())) {
               mc.thePlayer.removePotionEffect(Potion.moveSlowdown.getId());
            }

            if (mc.thePlayer.isBurning() && mc.thePlayer.isCollidedVertically) {
               for(int var4 = 0; var4 < 12; ++var4) {
                  mc.getNetHandler().addToSendQueue(new C03PacketPlayer(true));
               }
            }
         }
      } else {
         RenderGuiEvent var5 = (RenderGuiEvent)var1.getEvent();
         mc.fontRendererObj.drawStringWithShadow("" + mc.thePlayer.getActivePotionEffects().size(), (double)200.0F, (double)200.0F, -1);
      }

   }
}
