package net.minecraft.client.gui;

import net.minecraft.util.IChatComponent;

public class ChatLine {
   public final int Z;
   public final IChatComponent lineString;
   public final int g;

   public ChatLine(int var1, IChatComponent var2, int var3) {
      this.lineString = var2;
      this.Z = var1;
      this.g = var3;
   }

   public IChatComponent getChatComponent() {
      return this.lineString;
   }

   public int I() {
      return this.Z;
   }

   public int k() {
      return this.g;
   }
}
