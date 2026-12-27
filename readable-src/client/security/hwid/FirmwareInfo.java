package client.security.hwid;

import client.security.HardwareIdentifier;
import oshi.hardware.Firmware;

public class FirmwareInfo implements HardwareIdentifier {
   public final String manufacturer;
   public final String version;
   public final String releaseDate;

   public FirmwareInfo(Firmware var1) {
      this.manufacturer = this.normalizeIdentifier(var1.getManufacturer());
      this.version = this.normalizeIdentifier(var1.getVersion());
      this.releaseDate = this.normalizeIdentifier(var1.getReleaseDate());
   }

   public String getText() {
      return this.manufacturer;
   }

   public String getText_2() {
      return this.version;
   }

   public String getText_3() {
      return this.releaseDate;
   }
}
