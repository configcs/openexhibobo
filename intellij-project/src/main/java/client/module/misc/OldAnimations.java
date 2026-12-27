package client.module.misc;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.minecraft.EyeHeightAnimator;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;

public class OldAnimations extends Module {
   public static boolean enabled = false;
   public static Setting swingUsing = new Setting("SWING-USING", false, "Allow left-click block damage while holding right-click.");
   public static Setting oldsneaking = new Setting("OLDSNEAKING", true, "1.7-style smooth sneak camera transition.");

   public OldAnimations(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{swingUsing, oldsneaking});
   }

   public static boolean isSwingWhileUsing() {
      return enabled && (Boolean)swingUsing.getValue();
   }

   public static boolean isOldSneaking() {
      return enabled && (Boolean)oldsneaking.getValue();
   }

   public void onEnable() {
      enabled = true;
   }

   public void onDisable() {
      enabled = false;
      EyeHeightAnimator.reset();
   }

   @EventSubscribe(
      x = {GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof GameTickEvent var2) {
         if (!var2.isPreTick()) {
            EyeHeightAnimator.updateEyeHeight(isOldSneaking());
         }
      }

   }
}
