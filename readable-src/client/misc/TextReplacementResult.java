package client.misc;

import net.minecraft.util.IChatComponent;

public final class TextReplacementResult {
   public final boolean isModified;
   public final IChatComponent iChatComponent;

   public TextReplacementResult(boolean var1, IChatComponent var2) {
      this.isModified = var1;
      this.iChatComponent = var2;
   }
}
