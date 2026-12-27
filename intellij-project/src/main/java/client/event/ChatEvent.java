package client.event;

public class ChatEvent extends Event {
   public String message;

   public void fire(String var1) {
      this.message = var1;
      super.fire();
   }

   public String getText() {
      return this.message;
   }

   public void setText(String var1) {
      this.message = var1;
   }
}
