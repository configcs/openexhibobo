package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import net.minecraft.network.play.server.S03PacketTimeUpdate;

public class Weather extends Module {
   public String timeKey = "TIME";

   public Weather(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.timeKey, new Setting(this.timeKey, 11000, "The time for shit", (double)500.0F, (double)0.0F, (double)24000.0F));
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1;
            if (var3.getPacket() instanceof S03PacketTimeUpdate) {
               var1.setCancelled(true);
            }
         } else {
            mc.theWorld.setWorldTime((long)((Number)((Setting)this.settingMap.get(this.timeKey)).getValue()).intValue());
         }

      }
   }
}
