package client.security;

public class Identifier {
   public final String name;
   public final String serialNumber;

   public Identifier(String var1, String var2) {
      this.name = var1;
      this.serialNumber = var2;
   }

   public String getText() {
      return this.name;
   }

   public String getText_2() {
      return this.serialNumber;
   }
}
