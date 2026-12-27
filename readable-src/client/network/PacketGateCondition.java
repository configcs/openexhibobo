package client.network;

public abstract class PacketGateCondition {
   public boolean forced = false;

   public abstract boolean testCondition();

   public final boolean isConditionMet() {
      return this.forced || this.testCondition();
   }

   public final void force() {
      this.forced = true;
   }
}
