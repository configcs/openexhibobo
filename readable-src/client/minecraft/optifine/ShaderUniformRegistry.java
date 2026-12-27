package client.minecraft.optifine;

import client.minecraft.ShaderUniform;
import client.minecraft.ShaderUniform1f;
import client.minecraft.ShaderUniform4f;
import client.minecraft.ShaderUniform4i;
import client.util.ShaderUniform2i;
import client.util.ShaderUniformMatrix4;
import client.util.ShaderUniformVec3;
import java.util.ArrayList;
import java.util.List;

public class ShaderUniformRegistry {
   public final List uniforms = new ArrayList();

   public void setShaderProgram(int var1) {
      for(int var3 = 0; var3 < this.uniforms.size(); ++var3) {
         ShaderUniform var4 = (ShaderUniform)this.uniforms.get(var3);
         var4.setProgram(var1);
      }

   }

   public void resetUniforms() {
      int var2 = 0;
      if (var2 < this.uniforms.size()) {
         ShaderUniform var3 = (ShaderUniform)this.uniforms.get(var2);
         var3.resetState();
         ++var2;
      }

   }

   public UniformIntTracker computeUniformIntTracker(String var1) {
      UniformIntTracker var2 = new UniformIntTracker(var1);
      this.uniforms.add(var2);
      return var2;
   }

   public ShaderUniform2i computeShaderUniform2i(String var1) {
      ShaderUniform2i var2 = new ShaderUniform2i(var1);
      this.uniforms.add(var2);
      return var2;
   }

   public ShaderUniform4i computeShaderUniform4i(String var1) {
      ShaderUniform4i var2 = new ShaderUniform4i(var1);
      this.uniforms.add(var2);
      return var2;
   }

   public ShaderUniform1f computeShaderUniform1f(String var1) {
      ShaderUniform1f var2 = new ShaderUniform1f(var1);
      this.uniforms.add(var2);
      return var2;
   }

   public ShaderUniformVec3 computeShaderUniformVec3(String var1) {
      ShaderUniformVec3 var2 = new ShaderUniformVec3(var1);
      this.uniforms.add(var2);
      return var2;
   }

   public ShaderUniform4f computeShaderUniform4f(String var1) {
      ShaderUniform4f var2 = new ShaderUniform4f(var1);
      this.uniforms.add(var2);
      return var2;
   }

   public ShaderUniformMatrix4 computeShaderUniformMatrix4(String var1) {
      ShaderUniformMatrix4 var2 = new ShaderUniformMatrix4(var1);
      this.uniforms.add(var2);
      return var2;
   }
}
