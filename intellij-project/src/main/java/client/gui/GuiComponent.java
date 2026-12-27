package client.gui;

import java.util.ArrayList;
import java.util.List;

public abstract class GuiComponent implements GuiMouseListener {
   public List children = new ArrayList();

   public void mouseClicked(float var1, float var2, int var3) {
   }

   public void mouseReleased(float var1, float var2, int var3) {
   }

   public void render(float var1, float var2) {
   }

   public void keyTyped(int var1) {
   }

   public void processGuiComponent(GuiComponent var1) {
      this.children.add(var1);
   }

   public List getChildren() {
      return this.children;
   }
}
