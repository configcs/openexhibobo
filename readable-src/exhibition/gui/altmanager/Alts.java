package exhibition.gui.altmanager;

import client.gui.altmanager.AccountType;
import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltFile;
import client.gui.altmanager.AltManager;
import client.gui.altmanager.AltStatus;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;
import org.apache.logging.log4j.LogManager;

public class Alts extends AltFile {
   public static final long EXPIRED_TIME = -1L;

   public Alts(String var1, boolean var2, boolean var3, File var4) {
      super(var1, var2, var3, var4);
   }

   public void processFile() throws IOException {
      if (!this.getFile().exists()) {
         this.save();
      } else {
         Scanner var2 = new Scanner(this.getFile());
         String var3 = null;

         while(var2.hasNextLine()) {
            String var4 = var2.nextLine();
            if (!var4.equals("") && !var4.equals("\n") && var4.contains(":")) {
               if (!var4.startsWith("lastalt:")) {
                  String[] var5 = var4.split(" ")[0].split(" \\(")[0].replace(" - SFA", "").replace(" | SFA", "").split(":");
                  if (var5.length >= 5) {
                     long var6 = Long.parseLong(var5[4]) > System.currentTimeMillis() ? Long.parseLong(var5[4]) : EXPIRED_TIME;
                     AccountType var8 = AccountType.MOJANG;
                     if (var5.length >= 7) {
                        try {
                           var8 = AccountType.valueOf(var5[6]);
                        } catch (Exception var10) {
                           var8 = AccountType.MOJANG;
                        }
                     }

                     AltAccount var9 = new AltAccount(var5[0], var5[1], var5[2], AltStatus.valueOf(var5[3]), var6, var8);
                     if (var5.length >= 6) {
                        var9.setFavorite(Boolean.parseBoolean(var5[5]));
                     }

                     AltManager.alts.add(var9);
                  } else {
                     AltManager.alts.add(new AltAccount(var5[0], var5[1]));
                  }
               } else if (var4.startsWith("lastalt:")) {
                  var3 = var4.substring(8);
               }
            }
         }

         if (var3 != null) {
            for(AltAccount var12 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
               if (var12.getDisplayName().equals(var3)) {
                  AltManager.altAccount = var12;
               }
            }
         }

         var2.close();
         LogManager.getLogger().info("Loaded " + this.getText() + " File!");
      }
   }

   public void save() throws IOException {
      PrintWriter var2 = new PrintWriter(new FileWriter(this.getFile()));

      for(AltAccount var4 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
         if (var4.getDisplayName().equals("")) {
            String var10001 = var4.getText_2();
            var2.println(var10001 + ":" + var4.getText_3() + ":" + var4.getText_2() + ":" + String.valueOf(var4.getAltStatus()) + ":" + var4.getTime() + ":" + var4.isFavorite() + ":" + String.valueOf(var4.getAccountType()));
         } else {
            String var5 = var4.getText_2();
            var2.println(var5 + ":" + var4.getText_3() + ":" + var4.getDisplayName() + ":" + String.valueOf(var4.getAltStatus()) + ":" + var4.getTime() + ":" + var4.isFavorite() + ":" + String.valueOf(var4.getAccountType()));
         }
      }

      if (AltManager.altAccount != null) {
         var2.println("lastalt:" + AltManager.altAccount.getDisplayName());
      }

      var2.close();
   }
}
