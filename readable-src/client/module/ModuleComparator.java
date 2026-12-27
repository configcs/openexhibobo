package client.module;

import exhibition.gui.click.ui.Menu;
import java.util.Comparator;

public class ModuleComparator implements Comparator {
   public ModuleComparator(Menu var1) {
   }

   public int compareModules(Module var1, Module var2) {
      return var1.getMain().compareTo(var2.getMain());
   }

   public int compare(Object var1, Object var2) {
      return this.compareModules((Module)var1, (Module)var2);
   }
}
