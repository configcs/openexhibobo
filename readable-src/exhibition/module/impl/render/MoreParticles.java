package exhibition.module.impl.render;

import client.event.Event;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;

public class MoreParticles extends Module {
   public Setting critMulti = new Setting("CRIT-MULTI", 1, "Enchantment Particle Multiplier", (double)1.0F, (double)0.0F, (double)30.0F);
   public Setting enchantMulti = new Setting("ENCHANT-MULTI", 1, "Enchantment Particle Multiplier", (double)1.0F, (double)0.0F, (double)30.0F);

   public MoreParticles(ModuleInfo var1) {
      super(var1);
      this.registerNamedSetting(this.critMulti.getText(), this.critMulti);
      this.registerNamedSetting(this.enchantMulti.getText(), this.enchantMulti);
   }

   public void onEvent(Event var1) {
   }

   public int getCritMultiplier() {
      return !this.isEnabled() ? 1 : ((Number)this.critMulti.getValue()).intValue();
   }

   public int getEnchantmentMultiplier() {
      return !this.isEnabled() ? 1 : ((Number)this.enchantMulti.getValue()).intValue();
   }
}
