package client.minecraft;

import client.misc.SimpleCallback;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

public class ShaderExpressionSet {
   public CustomShaderUniform[] customShaderUniformArray;
   public SimpleCallback[] simpleCallbackArray;

   public ShaderExpressionSet(CustomShaderUniform[] var1, Map var2) {
      this.customShaderUniformArray = var1;
      ArrayList var4 = new ArrayList();
      Iterator var5 = var2.keySet().iterator();
      if (var5.hasNext()) {
         String var6 = (String)var5.next();
         ShaderExpressionValue var7 = (ShaderExpressionValue)var2.get(var6);
         if (var7 instanceof SimpleCallback) {
            SimpleCallback var8 = (SimpleCallback)var7;
            var4.add(var8);
         }
      }

      this.simpleCallbackArray = (SimpleCallback[])var4.toArray(new SimpleCallback[var4.size()]);
   }

   public void bindProgram(int var1) {
      int var3 = 0;
      if (var3 < this.customShaderUniformArray.length) {
         CustomShaderUniform var4 = this.customShaderUniformArray[var3];
         var4.setShaderProgram(var1);
         ++var3;
      }

   }

   public void updateUniforms() {
      this.runCallbacks();

      for(int var2 = 0; var2 < this.customShaderUniformArray.length; ++var2) {
         CustomShaderUniform var3 = this.customShaderUniformArray[var2];
         var3.updateValue();
      }

   }

   public void runCallbacks() {
      for(int var2 = 0; var2 < this.simpleCallbackArray.length; ++var2) {
         SimpleCallback var3 = this.simpleCallbackArray[var2];
         var3.invalidateCache();
      }

   }

   public void reset() {
      int var2 = 0;
      if (var2 < this.customShaderUniformArray.length) {
         CustomShaderUniform var3 = this.customShaderUniformArray[var2];
         var3.resetUniform();
         ++var2;
      }

   }
}
