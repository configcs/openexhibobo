package net.minecraft.client.shader;

import java.io.IOException;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.util.JsonException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ShaderLinkHelper {
   public static final Logger logger = LogManager.getLogger();
   public static ShaderLinkHelper staticShaderLinkHelper;
   public static final long b = -6066807748467589120L;

   public static void setNewStaticShaderLinkHelper() {
      staticShaderLinkHelper = new ShaderLinkHelper();
   }

   public static ShaderLinkHelper getStaticShaderLinkHelper() {
      return staticShaderLinkHelper;
   }

   public void deleteShader(ShaderManager var1) {
      var1.A().deleteShader(var1);
      var1.x().deleteShader(var1);
      OpenGlHelper.glDeleteProgram(var1.getProgram());
   }

   public int createProgram() throws JsonException {
      int var1 = OpenGlHelper.glCreateProgram();
      if (var1 <= 0) {
         throw new JsonException("Could not create shader program (returned program ID " + var1 + ")");
      } else {
         return var1;
      }
   }

   public void linkProgram(ShaderManager var1) throws IOException {
      var1.A().attachShader(var1);
      var1.x().attachShader(var1);
      OpenGlHelper.glLinkProgram(var1.getProgram());
      int var2 = OpenGlHelper.glGetProgrami(var1.getProgram(), OpenGlHelper.GL_LINK_STATUS);
      if (var2 == 0) {
         logger.warn("Error encountered when linking program containing VS " + var1.x().getShaderFilename() + " and FS " + var1.A().getShaderFilename() + ". Log output:");
         logger.warn(OpenGlHelper.glGetProgramInfoLog(var1.getProgram(), (int)b));
      }

   }
}
