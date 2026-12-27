package client.module.render;

import client.event.Event;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;

public class Stretch extends Module {
   public Setting stretch = new Setting("STRETCH", (double)0.5F, "Stretch Percentage", 0.1, (double)0.0F, (double)2.0F);

   public Stretch(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.stretch);
   }

   public Category getCategory() {
      return super.getCategory();
   }

   public void onEvent(Event var1) {
   }

   public double getStretchAmount() {
      return this.isEnabled() ? ((Number)this.stretch.getValue()).doubleValue() : (double)0.0F;
   }
}
