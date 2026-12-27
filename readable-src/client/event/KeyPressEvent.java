package client.event;

public class KeyPressEvent extends Event {
   public int keyCode;

   public void fire(int var1) {
      this.keyCode = var1;
      super.fire();
   }

   public int getKeyCode() {
      return this.keyCode;
   }

   public void setKeyCode(int var1) {
      this.keyCode = var1;
   }
}
