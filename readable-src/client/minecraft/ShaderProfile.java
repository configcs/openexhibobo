package client.minecraft;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class ShaderProfile {
   public String name = null;
   public Map optionValues = new LinkedHashMap();
   public Set disabledPrograms = new LinkedHashSet();

   public ShaderProfile(String var1) {
      this.name = var1;
   }

   public String getText() {
      return this.name;
   }

   public void setOptionValue(String var1, String var2) {
      this.optionValues.put(var1, var2);
   }

   public void processShaderProfile(ShaderProfile var1) {
      if (var1 != null) {
         this.optionValues.putAll(var1.optionValues);
      }

   }

   public void applyOptions(ShaderOption[] var1) {
      for(int var3 = 0; var3 < var1.length; ++var3) {
         ShaderOption var4 = var1[var3];
         String var5 = var4.getText();
         String var6 = (String)this.optionValues.get(var5);
         if (var6 != null) {
            var4.setValue(var6);
         }
      }

   }

   public String[] getTextArray() {
      Set var1 = this.optionValues.keySet();
      String[] var2 = (String[])var1.toArray(new String[var1.size()]);
      return var2;
   }

   public String getOptionValue(String var1) {
      return (String)this.optionValues.get(var1);
   }

   public void disableProgram(String var1) {
      this.disabledPrograms.add(var1);
   }

   public void enableProgram(String var1) {
      this.disabledPrograms.remove(var1);
   }

   public Collection getCollection() {
      return new LinkedHashSet(this.disabledPrograms);
   }

   public void processCollection(Collection var1) {
      this.disabledPrograms.addAll(var1);
   }

   public boolean isProgramDisabled(String var1) {
      return this.disabledPrograms.contains(var1);
   }
}
