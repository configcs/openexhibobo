package client.security;

import oshi.hardware.ComputerSystem;

public class ComputerSystemIdentifier implements HardwareIdentifier {
   public final String manufacturer;
   public final String serialNumber;
   public final String model;
   public final int totalRamGb;

   public ComputerSystemIdentifier(ComputerSystem var1, int var2) {
      this.manufacturer = this.normalizeIdentifier(var1.getManufacturer());
      this.serialNumber = this.normalizeIdentifier(var1.getSerialNumber());
      this.model = this.normalizeIdentifier(var1.getModel());
      this.totalRamGb = var2;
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

   public int getTotalRam() {
      return this.totalRamGb;
   }
}
