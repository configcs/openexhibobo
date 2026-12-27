package client.event;

public class MouseButtonEvent extends Event {
   public int button;
   public boolean pressed;

   public void fire(int var1, boolean var2) {
      this.button = var1;
      this.pressed = var2;
      super.fire();
   }

   public int getButton() {
      return this.button;
   }

   public void setButton(int var1) {
      this.button = var1;
   }

   public boolean isPressed() {
      return this.pressed;
   }

   public boolean isNoButton() {
      return this.button == -1;
   }

   public void setPressed(boolean var1) {
      this.pressed = var1;
   }
}
