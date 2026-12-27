package exhibition.gui.generators.handlers.altening;

import client.gui.altmanager.AlteningAlt;
import client.misc.StringPair;
import client.util.HttpUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import exhibition.Client;
import exhibition.util.security.Connection;
import exhibition.util.security.Crypto;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import net.minecraft.util.CryptManager;

public class AlteningGenHandler {
   public String licenseUrl = "http://api.thealtening.com/v2/license";
   public String generateUrl = "http://api.thealtening.com/v2/generate";
   public String apiKey = null;
   public AlteningAlt alteningAlt;

   public AlteningAlt getAlteningAlt() {
      return this.alteningAlt;
   }

   public void setAlteningAlt(AlteningAlt var1) {
      this.alteningAlt = var1;
   }

   public AlteningGenHandler() {
      this.processFile();
   }

   public boolean login(String var1) {
      this.apiKey = var1;
      if (this.getAlteningAlt_2() != null) {
         return true;
      } else {
         this.apiKey = null;
         return false;
      }
   }

   public AlteningAlt getAlteningAlt_2() {
      if (this.apiKey != null && !this.apiKey.equals("")) {
         Connection var1 = new Connection(this.licenseUrl);
         var1.computeConnection_2(new String[]{"key", this.apiKey});
         HttpUtil.processConnection(var1);
         JsonObject var2 = (JsonObject)JsonParser.parseString(var1.getText_3().trim());

         try {
            this.processFile_2();
            String var3 = var2.get("licenseType").isJsonNull() ? "None" : var2.get("licenseType").getAsString();
            String var4 = var2.get("expires").isJsonNull() ? "Expired" : var2.get("expires").getAsString();
            return this.alteningAlt = new AlteningAlt(this, var2.get("username").getAsString(), var2.get("hasLicense").getAsBoolean(), var3, var4);
         } catch (Exception var5) {
            var5.printStackTrace();
            return null;
         }
      } else {
         return null;
      }
   }

   public StringPair getStringPair() {
      if (!this.alteningAlt.limitReached && this.apiKey != null && !this.apiKey.equals("")) {
         try {
            Connection var1 = new Connection(this.generateUrl);
            var1.computeConnection_2(new String[]{"key", this.apiKey});
            HttpUtil.processConnection(var1);
            JsonObject var2 = (JsonObject)JsonParser.parseString(var1.getText_3().trim());
            if (var2.get("limit").getAsBoolean()) {
               this.alteningAlt.markLimitReached();
            }

            return new StringPair(this, var2.get("username").getAsString(), var2.get("token").getAsString());
         } catch (Exception var3) {
            var3.printStackTrace();
            return null;
         }
      } else {
         return null;
      }
   }

   public File getFile() {
      String var10002 = Client.getFile_3().getAbsolutePath();
      return new File(var10002 + File.separator + "Other" + File.separator + "Altening.txt");
   }

   public void processFile() {
      File var1 = this.getFile();
      if (var1.exists()) {
         try {
            BufferedReader var2 = new BufferedReader(new InputStreamReader(new FileInputStream(var1), StandardCharsets.UTF_8));
            this.apiKey = Crypto.decrypt(CryptManager.T(), var2.readLine());
            var2.close();
         } catch (Exception var3) {
         }
      }

   }

   public void processFile_2() {
      if (this.apiKey != null && !this.apiKey.equals("")) {
         File var1 = this.getFile();
         if (!var1.exists()) {
            try {
               if (var1.createNewFile()) {
                  System.out.println("API Key created successfully!");
               }
            } catch (Exception var4) {
               System.out.println("Error loading API Key! " + var4.getMessage());
               return;
            }
         }

         try {
            BufferedWriter var2 = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(var1), StandardCharsets.UTF_8));
            ((Writer)var2).write(Crypto.encrypt(CryptManager.T(), this.apiKey));
            ((Writer)var2).close();
         } catch (Exception var3) {
            System.out.println("Error writing to API Key file! " + var3.getMessage());
         }

      }
   }

   public String getText_3() {
      return this.apiKey;
   }
}
