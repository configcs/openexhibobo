package net.minecraft.util;

public class ChatComponentText extends ChatComponentStyle {
   public final String text;

   public ChatComponentText(String var1) {
      this.text = var1;
   }

   public String e() {
      return this.text;
   }

   public String getUnformattedTextForChat() {
      return this.text;
   }

   public ChatComponentText createCopy() {
      ChatComponentText var2 = new ChatComponentText(this.text);
      var2.setChatStyle(this.getChatStyle().createShallowCopy());

      for(IChatComponent var4 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.getSiblings())) {
         var2.appendSibling(var4.createCopy());
      }

      return var2;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof ChatComponentText)) {
         return false;
      } else {
         ChatComponentText var2 = (ChatComponentText)var1;
         return this.text.equals(var2.e()) && super.equals(var1);
      }
   }

   public String toString() {
      String var10000 = this.text;
      String var10001 = String.valueOf(this.siblings);
      String var1 = String.valueOf(this.getChatStyle());
      String var2 = var10001;
      String var3 = var10000;
      return "TextComponent{text='" + var3 + "', siblings=" + var2 + ", style=" + var1 + "}";
   }

   public IChatComponent createCopy2() {
      return this.createCopy();
   }
}
