package client.network.via;

import client.util.ObjectFormatter;

public class EnumNameConverter implements ObjectFormatter {
   public String getStringForEnum(Enum var1) {
      return var1.name();
   }

   public String format(Object var1) {
      return this.getStringForEnum((Enum)var1);
   }
}
