package client.gui.console;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConsoleLog {
   public List logs = new CopyOnWriteArrayList();
   public static final String INVALID_INPUT_ERROR = "§cERROR: Invalid Input.";

   public void addLog(String var1) {
      if (this.logs.size() > 85) {
         this.logs.remove(this.logs.get(0));
      }

      this.logs.add(var1);
   }

   public void clearLogs() {
      this.logs.clear();
   }

   public List getLogs() {
      return this.logs;
   }

   public String getInvalidInputError(String var1) {
      String var2 = "§cERROR: Invalid Input.";
      return var2;
   }
}
