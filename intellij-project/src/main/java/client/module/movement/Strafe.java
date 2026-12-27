package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.TickEvent;
import client.misc.RotationMode;
import client.misc.SilentRotationHandler;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ModeSetting;
import client.util.Setting;

public class Strafe extends Module {
   public ModeSetting modeSetting = new ModeSetting("Mode", "None", new String[]{"None", "Silent", "Force"});
   public ModeSetting silentMode = new ModeSetting("Silent Mode", "Normal", new String[]{"Normal", "Myau"});

   public Strafe(ModuleInfo var1) {
      super(var1);
      this.isSetting(new Setting("MODE", this.modeSetting, "Fix Your Movement."));
      this.isSetting(new Setting("SILENT-MODE", this.silentMode, "Silent Movefix mode."));
   }

   @EventSubscribe(
      x = {TickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         this.setText(this.modeSetting.getText_2());
         if (var1 instanceof TickEvent) {
            switch (this.modeSetting.getText_2()) {
               case "None" -> SilentRotationHandler.rotationMode = RotationMode.OFF;
               case "Silent" -> SilentRotationHandler.rotationMode = RotationMode.SILENT;
               case "Force" -> SilentRotationHandler.rotationMode = RotationMode.FORCE;
            }
         }

      }
   }

   public void onDisable() {
      SilentRotationHandler.rotationMode = RotationMode.OFF;
   }
}
