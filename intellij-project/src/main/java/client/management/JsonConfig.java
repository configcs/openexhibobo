package client.management;

import client.util.FileCategory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import exhibition.Client;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public abstract class JsonConfig {
   public final Gson gson = (new GsonBuilder()).setPrettyPrinting().excludeFieldsWithoutExposeAnnotation().create();
   public FileCategory fileCategory;
   public File file;
   public File file_2;
   public static final String JSON_EXTENSION = ".json";

   public boolean save() {
      String var1 = this.gson.toJson(this);

      try {
         this.processFile_3();
         FileWriter var2 = new FileWriter(this.getFile_2());
         var2.write(var1);
         var2.close();
         return true;
      } catch (IOException var3) {
         var3.printStackTrace();
         return false;
      }
   }

   public JsonConfig getJsonConfig() {
      try {
         this.processFile_3();
         BufferedReader var1 = new BufferedReader(new FileReader(this.getFile_2()));
         return (JsonConfig)this.gson.fromJson(var1, this.getClass());
      } catch (IOException | RuntimeException var2) {
         ((Exception)var2).printStackTrace();
         return null;
      }
   }

   public void processFile_3() throws IOException {
      File var1 = this.getFile_2();
      if (!var1.exists()) {
         File var2 = this.getFile();
         if (!var2.exists()) {
            var2.mkdirs();
         }

         var1.createNewFile();
      }

   }

   public void processFile_2() {
      if (this.fileCategory == null) {
         this.fileCategory = FileCategory.Other;
      }

      String var1 = Client.getFile_3().getAbsolutePath();
      String var2 = var1 + (var1.endsWith(File.separator) ? this.fileCategory.getText() : File.separator + this.fileCategory.getText());
      this.file = new File(var2);
   }

   public void processFile() {
      if (this.file == null) {
         this.processFile_2();
      }

      String var2 = this.getFileName();
      String var3 = this.file.getAbsolutePath();
      String var4 = var3 + (var3.endsWith(File.separator) ? var2 : File.separator + var2);
      this.file_2 = new File(var4);
   }

   public File getFile() {
      if (this.file == null) {
         this.processFile_2();
      }

      return this.file;
   }

   public File getFile_2() {
      if (this.file_2 == null) {
         this.processFile();
      }

      return this.file_2;
   }

   public FileCategory getFileCategory() {
      return this.fileCategory;
   }

   public void setFileCategory(FileCategory var1) {
      this.fileCategory = var1;
   }

   public String getFileName() {
      String var10000 = this.getClass().getSimpleName();
      return var10000 + ".json";
   }
}
