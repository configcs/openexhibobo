package client.util;

import client.module.Module;
import client.network.PacketGateCondition;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ModuleCondition extends PacketGateCondition {
   public final @NotNull Module module;
   public final @Nullable PacketGateCondition packetGateCondition;
   public boolean conditionMet;

   public ModuleCondition(@NotNull Module var1, @Nullable PacketGateCondition var2) {
      super();
      if (var1 == null) {
         checkModuleNotNull(0);
      }

      this.conditionMet = false;
      this.module = var1;
      this.packetGateCondition = var2;
      if (!var1.isEnabled()) {
         this.conditionMet = true;
      }

   }

   public ModuleCondition(@NotNull Module var1) {
      this(var1, (PacketGateCondition)null);
      if (var1 == null) {
         checkModuleNotNull(1);
      }
   }

   public boolean testCondition() {
      if (!this.module.isEnabled()) {
         this.conditionMet = true;
      }

      if (this.conditionMet) {
         return true;
      } else {
         return this.packetGateCondition != null && this.packetGateCondition.isConditionMet();
      }
   }

   // $FF: synthetic method
   public static void checkModuleNotNull(int var0) {
      throw new IllegalArgumentException(String.format("Argument for @NotNull parameter '%s' of %s.%s must not be null", "module", "eg", "<init>"));
   }
}
