package client.network;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;

/** @deprecated */
@Deprecated
public class ProtocolVersionRange {
   public final ProtocolVersion protocolVersion;
   public final ProtocolVersion protocolVersion_2;

   public ProtocolVersionRange(ProtocolVersion var1, ProtocolVersion var2) {
      if (var1 == null && var2 == null) {
         throw new RuntimeException("Invalid protocol range");
      } else {
         this.protocolVersion = var1;
         this.protocolVersion_2 = var2;
      }
   }

   public static ProtocolVersionRange getProtocolVersionRangeForProtocolVersion(ProtocolVersion var0) {
      return new ProtocolVersionRange((ProtocolVersion)null, var0);
   }

   public static ProtocolVersionRange getProtocolVersionRangeForProtocolVersion_2(ProtocolVersion var0) {
      return new ProtocolVersionRange(var0, var0);
   }

   public static ProtocolVersionRange getProtocolVersionRangeForProtocolVersion_3(ProtocolVersion var0) {
      return new ProtocolVersionRange(var0, (ProtocolVersion)null);
   }

   public boolean isProtocolVersion(ProtocolVersion var1) {
      if (this.protocolVersion != null && var1.olderThan(this.protocolVersion)) {
         return false;
      } else {
         return this.protocolVersion_2 == null || var1.olderThanOrEqualTo(this.protocolVersion_2);
      }
   }

   public String toString() {
      if (this.protocolVersion == null) {
         return this.protocolVersion_2.getName() + "+";
      } else if (this.protocolVersion_2 == null) {
         return this.protocolVersion.getName() + "-";
      } else if (this.protocolVersion == this.protocolVersion_2) {
         return this.protocolVersion.getName();
      } else {
         String var10000 = this.protocolVersion.getName();
         return var10000 + " - " + this.protocolVersion_2.getName();
      }
   }
}
