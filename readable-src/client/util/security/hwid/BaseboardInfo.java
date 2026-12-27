package client.util.security.hwid;

import client.security.HardwareIdentifier;
import oshi.hardware.Baseboard;

public class BaseboardInfo implements HardwareIdentifier {
   public final String manufacturer;
   public final String serialNumber;
   public final String model;

   public BaseboardInfo(Baseboard var1) {
      this.manufacturer = this.normalizeIdentifier(var1.getManufacturer());
      this.serialNumber = this.normalizeIdentifier(var1.getSerialNumber());
      this.model = this.normalizeIdentifier(var1.getModel());
   }

   public String getText() {
      return this.manufacturer;
   }

   public String getText_2() {
      return this.serialNumber;
   }

   public String getText_3() {
      return this.model;
   }
}
