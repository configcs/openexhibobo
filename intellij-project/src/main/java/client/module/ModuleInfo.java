package client.module;

import client.util.KeyModifier;
import com.google.gson.annotations.Expose;

public class ModuleInfo {
   public final LegacyCategory legacyCategory;
   public final String name;
   public final String description;
   @Expose
   public int keyCode;
   @Expose
   public KeyModifier keyModifier;

   public ModuleInfo(LegacyCategory var1, String var2, String var3, int var4, KeyModifier var5) {
      this.legacyCategory = var1;
      this.name = var2;
      this.description = var3;
      this.keyCode = var4;
      this.keyModifier = var5;
   }

   public ModuleInfo(LegacyCategory var1, String var2, String var3) {
      this(var1, var2, var3, 0, KeyModifier.None);
   }

   public LegacyCategory getLegacyCategory() {
      return this.legacyCategory;
   }

   public String getText() {
      return this.name;
   }

   public int getKeyCode() {
      return this.keyCode;
   }

   public void setKeyCode(int var1) {
      this.keyCode = var1;
   }

   public KeyModifier getKeyModifier() {
      return this.keyModifier;
   }

   public void setKeyModifier(KeyModifier var1) {
      this.keyModifier = var1;
   }

   public void processModuleInfo(ModuleInfo var1) {
      this.keyCode = var1.keyCode;
      this.keyModifier = var1.keyModifier;
   }
}
