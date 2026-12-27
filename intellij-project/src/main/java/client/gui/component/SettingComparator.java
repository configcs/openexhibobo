package client.gui.component;

import client.minecraft.ShaderOption;
import java.util.Comparator;

public class SettingComparator implements Comparator {
   public int compare(ShaderOption var1, ShaderOption var2) {
      return var1.getText().compareToIgnoreCase(var2.getText());
   }

   public int compare(Object var1, Object var2) {
      return this.compare((ShaderOption)var1, (ShaderOption)var2);
   }
}
