package exhibition.util.security;

import exhibition.Client;
import exhibition.util.FileUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class LoginUtil {
   public static final File LOGIN_FILE = FileUtils.computeFile("Data");
   public static int savedUid = -1;

   public static void save(String var0, String var1) {
      ArrayList var2 = new ArrayList();
      var2.add(var0);
      var2.add(var1);
      var2.add(String.valueOf(savedUid));
      var2.add(Client.isBetaBuild() ? getPassword() : Client.buildVersion);
      FileUtils.processFile(LOGIN_FILE, var2, true);
   }

   public static List loadEntries() {
      return FileUtils.getListForFile(LOGIN_FILE);
   }

   public static int getUid() {
      List var0 = loadEntries();
      return !var0.isEmpty() && var0.size() >= 3 ? Integer.parseInt((String)var0.get(2)) : -1;
   }

   public static String getUsername() {
      return loadEntries().isEmpty() ? "New User" : (String)loadEntries().get(0);
   }

   public static String getPassword() {
      List var0 = loadEntries();
      return var0.size() < 4 ? "" : (String)var0.get(3);
   }
}
