package client.network;

import client.module.Module;

public final class PacketCondition extends IPacketCondition {
   public final Module module;
   public final IPacketCondition iPacketCondition;
   public boolean moduleDisabled;

   public PacketCondition(Module var1, IPacketCondition var2) {
      this.moduleDisabled = false;
      this.module = var1;
      this.iPacketCondition = var2;
      if (!var1.isEnabled()) {
         this.moduleDisabled = true;
      }

   }

   public PacketCondition(Module var1) {
      this(var1, (IPacketCondition)null);
   }

   public boolean testCondition() {
      if (!this.module.isEnabled()) {
         this.moduleDisabled = true;
      }

      if (this.moduleDisabled) {
         return true;
      } else {
         return this.iPacketCondition != null && this.iPacketCondition.isConditionMet();
      }
   }
}
