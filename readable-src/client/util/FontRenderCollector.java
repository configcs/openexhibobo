package client.util;

import java.util.List;

public class FontRenderCollector implements FontRenderCallback {
   final List drawCommands;

   public FontRenderCollector(List var1) {
      this.drawCommands = var1;
   }

   public void drawText(TTFFontRenderer var1, String var2, float var3, float var4, int var5, boolean var6, boolean var7) {
      this.drawCommands.add(new TextDrawCommand(var1, var2, var3, var4, var5, var6, var7));
   }
}
