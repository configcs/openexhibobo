package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import exhibition.util.HypixelUtil;
import java.util.ArrayList;
import net.minecraft.client.settings.KeyBinding;

public class BedFucker extends Module {
   public boolean waitingForStart = false;
   public boolean walkingBack = false;
   public long walkEndTime = 0L;
   public Setting duration = new Setting("DURATION", 1200, "how long will walk back", (double)50.0F, (double)200.0F, (double)3000.0F);

   public BedFucker(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.duration);
   }

   public Category getCategory() {
      return super.getCategory();
   }

   @EventSubscribe(
      x = {MotionUpdateEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         long var3 = System.currentTimeMillis();
         if (this.walkingBack) {
            int var9 = mc.gameSettings.keyBindBack.getKeyCode();
            KeyBinding.setKeyBindState(var9, true);
            if (var3 >= this.walkEndTime) {
               KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), false);
               this.walkingBack = false;
            }

         } else {
            ArrayList var5 = HypixelUtil.getArrayList();
            if (var5 != null && var5.size() >= 5) {
               if (!HypixelUtil.isScoreboardTitleContaining("BED WARS")) {
                  this.waitingForStart = false;
               } else {
                  boolean var6 = false;

                  for(int var7 = 2; var7 < var5.size(); ++var7) {
                     String var8 = ((String)var5.get(var7)).toString().strip();
                     if (var8.contains("Waiting...") || var8.startsWith("Starting in")) {
                        var6 = true;
                        break;
                     }
                  }

                  if (var6) {
                     this.waitingForStart = true;
                  } else if (this.waitingForStart) {
                     this.waitingForStart = false;
                     this.walkingBack = true;
                     int var10 = ((Number)this.duration.getValue()).intValue();
                     this.walkEndTime = var3 + (long)var10;
                     int var11 = mc.gameSettings.keyBindBack.getKeyCode();
                     KeyBinding.setKeyBindState(var11, true);
                  }

               }
            }
         }
      }
   }

   public void onDisable() {
      this.waitingForStart = false;
      this.walkingBack = false;
      this.walkEndTime = 0L;
   }

   public void onEnable() {
      if (this.walkingBack) {
         int var1 = mc.gameSettings.keyBindBack.getKeyCode();
         KeyBinding.setKeyBindState(var1, false);
      }

   }
}
