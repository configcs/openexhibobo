package client.gui;

import client.util.ImGuiLwjgl2Backend;
import imgui.callback.ImStrSupplier;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;

public class ImGuiClipboardSupplier extends ImStrSupplier {
   public ImGuiClipboardSupplier(ImGuiLwjgl2Backend var1) {
   }

   public String get() {
      Clipboard var1 = ImGuiLwjgl2Backend.getClipboard();
      if (var1.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
         try {
            return (String)var1.getData(DataFlavor.stringFlavor);
         } catch (Exception var3) {
            return null;
         }
      } else {
         return null;
      }
   }
}
