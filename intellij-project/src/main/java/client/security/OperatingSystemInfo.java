package client.security;

import oshi.software.os.OperatingSystem;

public class OperatingSystemInfo implements HardwareIdentifier {
   public final String family;
   public final String version;
   public final String buildNumber;

   public OperatingSystemInfo(OperatingSystem var1) {
      this.family = this.normalizeIdentifier(var1.getFamily());
      this.version = this.normalizeIdentifier(var1.getVersionInfo().getVersion());
      this.buildNumber = this.normalizeIdentifier(var1.getVersionInfo().getBuildNumber());
   }

   public String getText() {
      return this.family;
   }

   public String getText_2() {
      return this.version;
   }

   public String getText_3() {
      return this.buildNumber;
   }
}
