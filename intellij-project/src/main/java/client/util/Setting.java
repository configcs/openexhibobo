package client.util;

import java.lang.reflect.Type;

public class Setting {
   public final String name;
   public final String description;
   public final Type valueType;
   public final double step;
   public final double min;
   public final double max;
   public Object value;

   public String getText_2() {
      return this.description;
   }

   public Setting(String var1, Object var2) {
      this(var1, var2, "");
   }

   public Setting(String var1, Object var2, String var3) {
      this.name = var1;
      this.value = var2;
      this.valueType = var2.getClass().getGenericSuperclass();
      this.description = var3;
      if (var2 instanceof Number) {
         this.step = (double)0.5F;
         this.min = (double)1.0F;
         this.max = (double)20.0F;
      } else {
         this.step = (double)0.0F;
         this.min = (double)0.0F;
         this.max = (double)0.0F;
      }

   }

   public Setting(String var1, Object var2, String var3, double var4, double var6, double var8) {
      this.name = var1;
      this.value = var2;
      this.valueType = var2.getClass().getGenericSuperclass();
      this.description = var3;
      this.step = var4;
      this.min = var6;
      this.max = var8;
   }

   public void setValue(Object var1) {
      this.value = var1;
   }

   public Object getValue() {
      return this.value;
   }

   public String getText() {
      return this.name;
   }

   public String getDisplayName() {
      char var10000 = this.getText().charAt(0);
      return var10000 + this.getText().toLowerCase().substring(1);
   }

   public Type getType() {
      return this.valueType;
   }

   public double getVal() {
      return this.step;
   }

   public double getVal_2() {
      return this.min;
   }

   public double getVal_3() {
      return this.max;
   }

   public void processSetting(Setting var1) {
      this.value = var1.value;
   }
}
