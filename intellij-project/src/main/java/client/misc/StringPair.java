package client.misc;

import exhibition.gui.generators.handlers.altening.AlteningGenHandler;

public class StringPair {
   String username;
   String token;

   public StringPair(final AlteningGenHandler var1, String var2, String var3) {
      this.username = var2;
      this.token = var3;
   }

   public String getText() {
      return this.username;
   }

   public String getText_2() {
      return this.token;
   }
}
