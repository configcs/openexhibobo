package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.event.RenderEntityEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ModeSetting;
import client.util.Setting;
import client.util.SmoothTransition;

public class Outline extends Module {
   public ModeSetting modeSetting = new ModeSetting("Color", "Friend", new String[]{"Friend", "TeamColor", "Team", "Custom", "Rainbow"});
   public Setting width = new Setting("WIDTH", 2, "The width of the outline.", (double)0.5F, (double)0.5F, (double)5.0F);
   public boolean isActive = false;
   public int outlineColor = 0;
   public SmoothTransition smoothTransition = new SmoothTransition(0.0F);

   public Outline(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("COLOR", new Setting("COLOR", this.modeSetting, "Sets the color for chams. (Bugged/Broken)"));
      this.settingMap.put("WIDTH", this.width);
   }

   public Category getCategory() {
      return Category.category_5;
   }

   @EventSubscribe(
      x = {Render3DEvent.class, RenderEntityEvent.class}
   )
   public void onEvent(Event var1) {
   }
}
