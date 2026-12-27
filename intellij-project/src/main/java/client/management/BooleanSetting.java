package client.management;

import client.util.Setting;

public class BooleanSetting extends Setting {
   public BooleanSetting(String var1, Boolean var2, String var3) {
      super(var1, var2, var3);
   }

   public Boolean getBooleanValue() {
      return (Boolean)super.getValue();
   }

   public void setBooleanValue(Boolean var1) {
      super.setValue(var1);
   }

   public Object getValue() {
      return this.getBooleanValue();
   }

   public void setValue(Object var1) {
      this.setBooleanValue((Boolean)var1);
   }
}
