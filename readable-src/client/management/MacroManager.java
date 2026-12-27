package client.management;

import client.misc.Macro;
import exhibition.management.keybinding.KeyHandler;
import exhibition.util.FileUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class MacroManager {
   public static final File file = FileUtils.computeFile("Macros");
   public static HashMap hashMap = new HashMap();

   public MacroManager() {
      this.loadMacros();
   }

   public boolean matches(int var1, String var2) {
      if (hashMap.containsKey(var1)) {
         return false;
      } else {
         hashMap.put(var1, new Macro(var2, var1));
         this.saveMacros();
         return true;
      }
   }

   public void removeMacro(int var1) {
      Macro var2 = (Macro)hashMap.remove(var1);
      if (var2 != null) {
         KeyHandler.removeKeybind(var2, var2.getKeybind());
      }

      this.saveMacros();
   }

   public Macro computeMacro(int var1) {
      return (Macro)hashMap.getOrDefault(var1, (Object)null);
   }

   public void loadMacros() {
      List var2 = FileUtils.getListForFile(file);
      Iterator var3 = var2.iterator();
      if (var3.hasNext()) {
         String var4 = (String)var3.next();

         try {
            String[] var5 = var4.split(":");
            int var6 = Integer.parseInt(var5[0]);
            if (!hashMap.containsKey(var6)) {
               String var7 = var5[1];
               Macro var8 = new Macro(var7, var6);
               hashMap.put(var6, var8);
            }

            System.out.println("Macro already exists: " + var4);
         } catch (Exception var9) {
            System.out.println("Failed loading macro: " + var4);
         }
      }

   }

   public void saveMacros() {
      ArrayList var2 = new ArrayList();
      Iterator var3 = hashMap.entrySet().iterator();
      if (var3.hasNext()) {
         Map.Entry var4 = (Map.Entry)var3.next();
         var2.add(String.format("%s:%s", var4.getKey(), ((Macro)var4.getValue()).getText()));
      }

      FileUtils.processFile(file, var2, true);
   }
}
