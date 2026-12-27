package client.util;

import imgui.callback.ImStrConsumer;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;

public class ClipboardConsumer extends ImStrConsumer {
   ClipboardConsumer(ImGuiLwjgl2Backend var1) {
   }

   public void accept(String var1) {
      ImGuiLwjgl2Backend.getClipboard().setContents(new StringSelection(var1), (ClipboardOwner)null);
   }
}
