package net.minecraft.util;

public class ChatComponentSelector extends ChatComponentStyle {
   public final String selector;

   public ChatComponentSelector(String var1) {
      this.selector = var1;
   }

   public String S() {
      return this.selector;
   }

   public String getUnformattedTextForChat() {
      return this.selector;
   }

   public ChatComponentSelector createCopy() {
      ChatComponentSelector var2 = new ChatComponentSelector(this.selector);
      var2.setChatStyle(this.getChatStyle().createShallowCopy());

      for(IChatComponent var4 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.getSiblings())) {
         var2.appendSibling(var4.createCopy());
      }

      return var2;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof ChatComponentSelector)) {
         return false;
      } else {
         ChatComponentSelector var2 = (ChatComponentSelector)var1;
         return this.selector.equals(var2.selector) && super.equals(var1);
      }
   }

   public String toString() {
      String var10000 = this.selector;
      String var10001 = String.valueOf(this.siblings);
      String var1 = String.valueOf(this.getChatStyle());
      String var2 = var10001;
      String var3 = var10000;
      return "SelectorComponent{pattern='" + var3 + "', siblings=" + var2 + ", style=" + var1 + "}";
   }

   public IChatComponent createCopy2() {
      return this.createCopy();
   }
}
