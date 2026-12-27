package client.util;

import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;

public class MouseGrabSetting extends Setting {
   public MouseGrabSetting(String var1, Boolean var2, String var3) {
      super(var1, var2, var3);
   }

   public void setBooleanValue(Boolean var1) {
      super.setValue(var1);
      Minecraft var2 = Minecraft.getMinecraft();
      if (var2.thePlayer != null && var2.currentScreen != null) {
         Mouse.setGrabbed(!Mouse.isGrabbed());
      }

   }

   public void setValue(Object var1) {
      this.setBooleanValue((Boolean)var1);
   }
}
