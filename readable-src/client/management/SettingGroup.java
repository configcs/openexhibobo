package client.management;

import client.util.Setting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class SettingGroup {
   public List settings;
   public String name;

   public SettingGroup(String var1, Setting[] var2) {
      this.settings = Arrays.asList(var2);
      this.name = var1;
   }

   public String getText() {
      return this.name;
   }

   public List getSettings() {
      return this.settings;
   }

   public Setting computeSetting(String var1) {
      Iterator var3 = this.settings.iterator();
      if (var3.hasNext()) {
         Setting var4 = (Setting)var3.next();
         if (var4.getText().equalsIgnoreCase(var1)) {
            return var4;
         }
      }

      return null;
   }

   public boolean isSettingEnabled(String var1) {
      Iterator var3 = this.settings.iterator();
      if (var3.hasNext()) {
         Setting var4 = (Setting)var3.next();
         if (var4.getText().equalsIgnoreCase(var1)) {
            return (Boolean)var4.getValue();
         }
      }

      return false;
   }

   public int getEnabledCount() {
      int var2 = 0;
      Iterator var3 = this.settings.iterator();
      if (var3.hasNext()) {
         Setting var4 = (Setting)var3.next();
         if ((Boolean)var4.getValue()) {
            ++var2;
         }
      }

      return var2;
   }

   public String toString() {
      ArrayList var2 = new ArrayList();
      Iterator var3 = this.settings.iterator();
      if (var3.hasNext()) {
         Setting var4 = (Setting)var3.next();
         if ((Boolean)var4.getValue()) {
            char var10001 = var4.getText().charAt(0);
            var2.add(var10001 + var4.getText().toLowerCase().substring(1));
         }
      }

      return Arrays.toString(var2.toArray());
   }
}
