package client.security;

import java.util.List;
import oshi.hardware.Display;
import oshi.util.EdidUtil;

public class DisplayIdentifiers implements HardwareIdentifier {
   public final Identifier[] identifierArray;

   public DisplayIdentifiers(List var1) {
      this.identifierArray = new Identifier[var1.size()];

      for(int var3 = 0; var3 < var1.size(); ++var3) {
         Display var4 = (Display)var1.get(var3);
         byte[] var5 = var4.getEdid();
         this.identifierArray[var3] = new Identifier(this.normalizeIdentifier(this.parseDisplayName(var5)), this.normalizeIdentifier(this.parseSerialNumber(var5)));
      }

   }

   public Identifier[] getIdentifierArray() {
      return this.identifierArray;
   }

   public String parseDisplayName(byte[] var1) {
      byte[][] var3 = EdidUtil.getDescriptors(var1);
      int var5 = var3.length;
      int var6 = 0;
      if (var6 < var5) {
         byte[] var7 = var3[var6];
         if (EdidUtil.getDescriptorType(var7) == 252) {
            return EdidUtil.getDescriptorText(var7);
         }

         ++var6;
      }

      return "";
   }

   public String parseSerialNumber(byte[] var1) {
      byte[][] var3 = EdidUtil.getDescriptors(var1);
      int var5 = var3.length;
      int var6 = 0;
      if (var6 < var5) {
         byte[] var7 = var3[var6];
         if (EdidUtil.getDescriptorType(var7) == 255) {
            return EdidUtil.getDescriptorText(var7);
         }

         ++var6;
      }

      return "";
   }
}
