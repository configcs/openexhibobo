package client.event;

public class BooleanEvent extends Event {
   public boolean value;

   public void fire(boolean var1) {
      this.value = var1;
      super.fire();
   }

   public boolean isValue() {
      return this.value;
   }

   public void setValue(boolean var1) {
      this.value = var1;
   }
}
