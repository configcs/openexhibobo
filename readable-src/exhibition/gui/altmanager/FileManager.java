package exhibition.gui.altmanager;

import client.gui.altmanager.AltFile;
import exhibition.Client;
import java.io.File;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;

public class FileManager {
   public static ArrayList arrayList = new ArrayList();
   public final File file = getFile();

   public FileManager() {
      this.processFile();
      arrayList.add(new Alts("alts", false, true, this.file));
   }

   public static File getFile() {
      Minecraft var0 = Minecraft.getMinecraft();
      return var0 != null && var0.mcDataDir != null ? new File(var0.mcDataDir, Client.clientFolderName) : Client.getFile_3();
   }

   public void loadAltFiles() {
      for(AltFile var3 : client.util.DecompilerRuntime.<AltFile>asIterable(arrayList)) {
         try {
            if (var3.isEnabled()) {
               var3.processFile();
            }
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }

   }

   public void saveAltFiles() {
      for(AltFile var3 : client.util.DecompilerRuntime.<AltFile>asIterable(arrayList)) {
         try {
            var3.save();
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }

   }

   public AltFile getAltFileForClass(Class var1) {
      for(AltFile var3 : client.util.DecompilerRuntime.<AltFile>asIterable(arrayList)) {
         if (var3.getClass() == var1) {
            return var3;
         }
      }

      return null;
   }

   public void processFile() {
      if (!this.file.exists()) {
         if (this.file.mkdirs()) {
            System.out.println("Directory is created!");
         } else {
            System.out.println("Failed to create directory!");
         }
      }

   }
}
