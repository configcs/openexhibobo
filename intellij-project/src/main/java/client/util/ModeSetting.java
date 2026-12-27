package client.util;

public class ModeSetting {
   public String name;
   public String value;
   public String[] textArray;

   public ModeSetting(String var1, String var2, String[] var3) {
      this.name = var1;
      this.value = var2;
      this.textArray = var3;
   }

   public String getText() {
      return this.name;
   }

   public void setText(String var1) {
      this.name = var1;
   }

   public String getText_2() {
      return this.value;
   }

   public void setValue(String var1) {
      String[] var3 = this.textArray;
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         String var6 = var3[var5];
         if (var1.equalsIgnoreCase(var6)) {
            this.value = var6;
            return;
         }

         ++var5;
      }

   }

   public String[] getTextArray() {
      return this.textArray;
   }

   public void setTextArray(String[] var1) {
      this.textArray = var1;
   }

   public String toString() {
      return this.getText_2();
   }
}
