package client.network.via;

import client.util.ObjectFormatter;
import net.minecraft.item.EnumDyeColor;

public class ItemAttributeConverter implements ObjectFormatter {
   public String getStringForEnumDyeColor(EnumDyeColor var1) {
      return var1.getName();
   }

   public String format(Object var1) {
      return this.getStringForEnumDyeColor((EnumDyeColor)var1);
   }
}
