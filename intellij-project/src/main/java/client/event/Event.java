package client.event;

public abstract class Event {
   public boolean cancelled;

   public void fire() {
      this.cancelled = false;
      EventBus.getEventForEvent(this);
   }

   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public Event getEvent() {
      return this;
   }
}
