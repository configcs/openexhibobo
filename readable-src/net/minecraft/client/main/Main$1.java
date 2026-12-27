package net.minecraft.client.main;

import java.net.Authenticator;
import java.net.PasswordAuthentication;

public class Main$1 extends Authenticator {
   final String i;
   final String z;

   Main$1(String var1, String var2) {
      this.i = var1;
      this.z = var2;
   }

   public PasswordAuthentication getPasswordAuthentication() {
      return new PasswordAuthentication(this.i, this.z.toCharArray());
   }
}
