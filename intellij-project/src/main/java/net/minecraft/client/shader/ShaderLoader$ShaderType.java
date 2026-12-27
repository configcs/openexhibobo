package net.minecraft.client.shader;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.renderer.OpenGlHelper;

public enum ShaderLoader$ShaderType {
   VERTEX("vertex", ".vsh", OpenGlHelper.GL_VERTEX_SHADER),
   FRAGMENT("fragment", ".fsh", OpenGlHelper.GL_FRAGMENT_SHADER);

   public final String k;
   public final String z;
   public final int shaderMode;
   public final Map loadedShaders = Maps.newHashMap();
   public static final ShaderLoader$ShaderType[] $VALUES = X();

   ShaderLoader$ShaderType(String arg2, String arg3, int arg4) {
      this.k = arg2;
      this.z = arg3;
      this.shaderMode = arg4;
   }

   public String L() {
      return this.k;
   }

   public String x() {
      return this.z;
   }

   public int getShaderMode() {
      return this.shaderMode;
   }

   public Map getLoadedShaders() {
      return this.loadedShaders;
   }

   public static ShaderLoader$ShaderType[] X() {
      return new ShaderLoader$ShaderType[]{VERTEX, FRAGMENT};
   }
}
