package client.gui.component;

public class ContextMenuAction {
   public static ContextMenuAction contextMenuAction = new ContextMenuAction("Load");
   public static ContextMenuAction contextMenuAction_2 = new ContextMenuAction("Save");
   public static ContextMenuAction contextMenuAction_3 = new ContextMenuAction("Delete");
   public static ContextMenuAction contextMenuAction_4 = new ContextMenuAction("Create");
   public static ContextMenuAction contextMenuAction_5 = new ContextMenuAction("Open Folder");
   public String label;

   public ContextMenuAction(String var1) {
      this.label = var1;
   }

   public String getText() {
      return this.label;
   }
}
