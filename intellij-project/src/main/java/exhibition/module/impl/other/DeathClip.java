package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.Setting;

public class DeathClip extends Module {
   public static String distKey = "DIST";
   public static String clipKey = "CLIP";
   public static String messageKey = "MESSAGE";
   boolean clipped;
   public int clipCounter = 0;

   public DeathClip(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(clipKey, new Setting(clipKey, true, "Vertical Clip."));
      this.settingMap.put(distKey, new Setting(distKey, (double)2.0F, "Distance to clip.", (double)1.0F, (double)-10.0F, (double)10.0F));
      this.settingMap.put(messageKey, new Setting(messageKey, "/sethome", "Command to execute after clipping."));
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      PlayerMotionEvent var3 = (PlayerMotionEvent)var1;
      boolean var4 = (Boolean)((Setting)this.settingMap.get(clipKey)).getValue();
      float var5 = ((Number)((Setting)this.settingMap.get(distKey)).getValue()).floatValue();
      if (var3.isPre()) {
         if (var4 && mc.thePlayer.getHealth() == 0.0F && !this.clipped) {
            mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + (double)var5, mc.thePlayer.posZ);
            ++this.clipCounter;
            this.clipped = true;
         } else if (mc.thePlayer.getHealth() == 0.0F && !this.clipped) {
            float var6 = mc.thePlayer.rotationYaw;
            mc.thePlayer.setPosition(mc.thePlayer.posX + (double)(var5 * 2.0F) * Math.cos(Math.toRadians((double)(var6 + 90.0F))) + (double)0.0F * Math.sin(Math.toRadians((double)(var6 + 90.0F))), mc.thePlayer.posY + (double)0.001F, mc.thePlayer.posZ + ((double)(var5 * 2.0F) * Math.sin(Math.toRadians((double)(var6 + 90.0F))) - (double)0.0F * Math.cos(Math.toRadians((double)(var6 + 90.0F)))));
            ++this.clipCounter;
            this.clipped = true;
         }

         if (this.clipCounter > 0) {
            ++this.clipCounter;
            if (this.clipCounter >= 4) {
               ChatUtil.sendChatPacket(((String)((Setting)this.settingMap.get(messageKey)).getValue()).toString());
               this.clipCounter = 0;
            }
         }

         if (mc.thePlayer.getHealth() > 0.0F) {
            this.clipped = false;
         }
      }

   }
}
