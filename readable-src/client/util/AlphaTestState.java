package client.util;

public class AlphaTestState {
   public boolean enabled;
   public int func;
   public float ref;

   public AlphaTestState() {
      this(false, 519, 0.0F);
   }

   public AlphaTestState(boolean var1) {
      this(var1, 519, 0.0F);
   }

   public AlphaTestState(boolean var1, int var2, float var3) {
      this.enabled = var1;
      this.func = var2;
      this.ref = var3;
   }

   public void setState(boolean var1, int var2, float var3) {
      this.enabled = var1;
      this.func = var2;
      this.ref = var3;
   }

   public void processAlphaTestState(AlphaTestState var1) {
      this.enabled = var1.enabled;
      this.func = var1.func;
      this.ref = var1.ref;
   }

   public void setFuncAndRef(int var1, float var2) {
      this.func = var1;
      this.ref = var2;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public void enable() {
      this.enabled = true;
   }

   public void disable() {
      this.enabled = false;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public int getFunc() {
      return this.func;
   }

   public float getAmount() {
      return this.ref;
   }

   public String toString() {
      float var1 = this.ref;
      int var2 = this.func;
      boolean var3 = this.enabled;
      return "enabled: " + var3 + ", func: " + var2 + ", ref: " + var1;
   }
}
