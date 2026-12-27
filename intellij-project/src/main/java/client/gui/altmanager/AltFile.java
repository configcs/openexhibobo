package client.gui.altmanager;

import java.io.File;
import java.io.IOException;

public abstract class AltFile {
   public final File file;
   public final String fileName;
   public boolean enabled;
   public static final String FILE_EXTENSION = ".txt";

   public AltFile(String var1, boolean var2, boolean var3, File var4) {
      this.fileName = var1;
      this.enabled = var3;
      this.file = new File(var4, var1 + ".txt");
      if (!this.file.exists()) {
         try {
            File var5 = this.file.getParentFile();
            if (var5 != null && !var5.exists()) {
               var5.mkdirs();
            }

            this.save();
         } catch (Exception var6) {
            var6.printStackTrace();
         }
      }

   }

   public final File getFile() {
      return this.file;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public final String getText() {
      return this.fileName;
   }

   public abstract void processFile() throws IOException;

   public abstract void save() throws IOException;
}
