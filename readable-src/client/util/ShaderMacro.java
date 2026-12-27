package client.util;

public class ShaderMacro {
   public String name;
   public String value;
   public static final String DEFINE_PREFIX = "#define ";

   public ShaderMacro(String var1, String var2) {
      this.name = var1;
      this.value = var2;
   }

   public String getText() {
      return this.name;
   }

   public String getText_2() {
      return this.value;
   }

   public String buildDefinition() {
      return "#define " + this.name + " " + this.value;
   }

   public String toString() {
      return this.buildDefinition();
   }
}
