package client.gui;

import imgui.ImDrawData;
import imgui.ImFontAtlas;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImVec2;
import imgui.ImVec4;
import imgui.type.ImInt;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;

public final class ImGuiRenderer {
   public int glVersion = 0;
   public String glslVersion = "";
   public int fontTextureId = 0;
   public int shaderProgram = 0;
   public int vertexShader = 0;
   public int fragmentShader = 0;
   public int textureUniform = 0;
   public int projMtxUniform = 0;
   public int positionAttrib = 0;
   public int uvAttrib = 0;
   public int colorAttrib = 0;
   public int vertexBuffer = 0;
   public int indexBuffer = 0;
   public int vertexArray = 0;
   public final ImVec2 imVec2 = new ImVec2();
   public final ImVec2 imVec2_2 = new ImVec2();
   public final ImVec2 imVec2_3 = new ImVec2();
   public final ImVec4 imVec4 = new ImVec4();
   public final FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(16);
   public int lastActiveTexture = 0;
   public int lastProgram = 0;
   public int lastTexture = 0;
   public int lastArrayBuffer = 0;
   public int lastVertexArray = 0;
   public final IntBuffer intBuffer = BufferUtils.createIntBuffer(16);
   public final IntBuffer intBuffer_2 = BufferUtils.createIntBuffer(16);
   public int lastBlendSrcRgb = 0;
   public int lastBlendDstRgb = 0;
   public int lastBlendSrcAlpha = 0;
   public int lastBlendDstAlpha = 0;
   public int lastBlendEquationRgb = 0;
   public int lastBlendEquationAlpha = 0;
   public boolean blendEnabled = false;
   public boolean cullFaceEnabled = false;
   public boolean depthTestEnabled = false;
   public boolean alphaTestEnabled = false;
   public boolean scissorTestEnabled = false;

   public void init() {
      this.initRenderer((String)null);
   }

   public void initRenderer(String var1) {
      this.queryGlVersion();
      this.configureBackend();
      if (var1 == null) {
         this.glslVersion = "#version 130";
      } else {
         this.glslVersion = var1;
      }

      this.createDeviceObjects();
      if (ImGui.getIO().hasConfigFlags(1024)) {
         this.setupViewportCallback();
      }

   }

   public void renderDrawData(ImDrawData var1) {
      if (var1.getCmdListsCount() > 0) {
         var1.getDisplaySize(this.imVec2);
         var1.getDisplayPos(this.imVec2_3);
         var1.getFramebufferScale(this.imVec2_2);
         float var3 = this.imVec2_3.x;
         float var4 = this.imVec2_3.y;
         float var5 = this.imVec2_2.x;
         float var6 = this.imVec2_2.y;
         int var7 = (int)(this.imVec2.x * this.imVec2_2.x);
         int var8 = (int)(this.imVec2.y * this.imVec2_2.y);
         if (var7 > 0 && var8 > 0) {
            this.backupGlState();
            this.setupRenderState(var7, var8);

            for(int var9 = 0; var9 < var1.getCmdListsCount(); ++var9) {
               GL15.glBufferData(34962, var1.getCmdListVtxBufferData(var9), 35040);
               GL15.glBufferData(34963, var1.getCmdListIdxBufferData(var9), 35040);

               for(int var10 = 0; var10 < var1.getCmdListCmdBufferSize(var9); ++var10) {
                  var1.getCmdListCmdBufferClipRect(var9, var10, this.imVec4);
                  float var11 = (this.imVec4.x - var3) * var5;
                  float var12 = (this.imVec4.y - var4) * var6;
                  float var13 = (this.imVec4.z - var3) * var5;
                  float var14 = (this.imVec4.w - var4) * var6;
                  if (!(var13 <= var11) && !(var14 <= var12)) {
                     GL11.glScissor((int)var11, (int)((float)var8 - var14), (int)(var13 - var11), (int)(var14 - var12));
                     int var15 = var1.getCmdListCmdBufferTextureId(var9, var10);
                     int var16 = var1.getCmdListCmdBufferElemCount(var9, var10);
                     int var17 = var1.getCmdListCmdBufferIdxOffset(var9, var10);
                     int var18 = var1.getCmdListCmdBufferVtxOffset(var9, var10);
                     int var19 = var17 * 2;
                     GL11.glBindTexture(3553, var15);
                     if (this.glVersion >= 320) {
                        GL32.glDrawElementsBaseVertex(4, var16, 5123, (long)var19, var18);
                     } else {
                        GL11.glDrawElements(4, var16, 5123, (long)var19);
                     }
                  }
               }
            }

            this.destroyVertexArray();
            this.restoreGlState();
         }
      }
   }

   public void destroy() {
      GL15.glDeleteBuffers(this.vertexBuffer);
      GL15.glDeleteBuffers(this.indexBuffer);
      GL20.glDetachShader(this.shaderProgram, this.vertexShader);
      GL20.glDetachShader(this.shaderProgram, this.fragmentShader);
      GL20.glDeleteProgram(this.shaderProgram);
      GL11.glDeleteTextures(this.fontTextureId);
      this.destroyPlatformWindows();
   }

   public void createFontTexture() {
      GL11.glDeleteTextures(this.fontTextureId);
      ImFontAtlas var1 = ImGui.getIO().getFonts();
      ImInt var2 = new ImInt();
      ImInt var3 = new ImInt();
      ByteBuffer var4 = var1.getTexDataAsRGBA32(var2, var3);
      this.fontTextureId = GL11.glGenTextures();
      GL11.glBindTexture(3553, this.fontTextureId);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexImage2D(3553, 0, 6408, var2.get(), var3.get(), 0, 6408, 5121, var4);
      var1.setTexID(this.fontTextureId);
   }

   public void queryGlVersion() {
      int var1 = GL11.glGetInteger(33307);
      int var2 = GL11.glGetInteger(33308);
      this.glVersion = var1 * 100 + var2 * 10;
   }

   public void configureBackend() {
      ImGuiIO var1 = ImGui.getIO();
      var1.setBackendRendererName("imgui_java_impl_opengl3_lwjgl2_exhibition");
      if (this.glVersion >= 320) {
         var1.addBackendFlags(8);
      }

      var1.addBackendFlags(4096);
   }

   public void createDeviceObjects() {
      int var1 = GL11.glGetInteger(32873);
      int var2 = GL11.glGetInteger(34964);
      int var3 = GL11.glGetInteger(34229);
      this.createShaderProgram();
      this.textureUniform = GL20.glGetUniformLocation(this.shaderProgram, "Texture");
      this.projMtxUniform = GL20.glGetUniformLocation(this.shaderProgram, "ProjMtx");
      this.positionAttrib = GL20.glGetAttribLocation(this.shaderProgram, "Position");
      this.uvAttrib = GL20.glGetAttribLocation(this.shaderProgram, "UV");
      this.colorAttrib = GL20.glGetAttribLocation(this.shaderProgram, "Color");
      this.vertexBuffer = GL15.glGenBuffers();
      this.indexBuffer = GL15.glGenBuffers();
      this.createFontTexture();
      GL11.glBindTexture(3553, var1);
      GL15.glBindBuffer(34962, var2);
      GL30.glBindVertexArray(var3);
   }

   public void createShaderProgram() {
      int var2 = this.getGlslVersion();
      String var3;
      String var4;
      if (var2 < 130) {
         var3 = this.getVertexShaderLegacy();
         var4 = this.getFragmentShaderLegacy();
      } else if (var2 == 300) {
         var3 = this.getVertexShader300();
         var4 = this.getFragmentShader300();
      } else if (var2 >= 410) {
         var3 = this.getVertexShader410();
         var4 = this.getFragmentShader410();
      } else {
         var3 = this.getVertexShaderModern();
         var4 = this.getFragmentShaderModern();
      }

      this.vertexShader = this.compileShader(35633, var3);
      this.fragmentShader = this.compileShader(35632, var4);
      this.shaderProgram = GL20.glCreateProgram();
      GL20.glAttachShader(this.shaderProgram, this.vertexShader);
      GL20.glAttachShader(this.shaderProgram, this.fragmentShader);
      GL20.glLinkProgram(this.shaderProgram);
      if (GL20.glGetProgrami(this.shaderProgram, 35714) == 0) {
         throw new IllegalStateException("Failed to link shader program:\n" + GL20.glGetProgramInfoLog(this.shaderProgram, 9999999));
      }
   }

   public int getGlslVersion() {
      Pattern var1 = Pattern.compile("\\d+");
      Matcher var2 = var1.matcher(this.glslVersion);
      if (var2.find()) {
         return Integer.parseInt(var2.group());
      } else {
         throw new IllegalArgumentException("Invalid GLSL version string: " + this.glslVersion);
      }
   }

   public void backupGlState() {
      this.lastActiveTexture = GL11.glGetInteger(34016);
      GL13.glActiveTexture(33984);
      this.lastProgram = GL11.glGetInteger(35725);
      this.lastTexture = GL11.glGetInteger(32873);
      this.lastArrayBuffer = GL11.glGetInteger(34964);
      this.lastVertexArray = GL11.glGetInteger(34229);
      GL11.glGetInteger(2978, this.intBuffer);
      GL11.glGetInteger(3088, this.intBuffer_2);
      this.lastBlendSrcRgb = GL11.glGetInteger(32969);
      this.lastBlendDstRgb = GL11.glGetInteger(32968);
      this.lastBlendSrcAlpha = GL11.glGetInteger(32971);
      this.lastBlendDstAlpha = GL11.glGetInteger(32970);
      this.lastBlendEquationRgb = GL11.glGetInteger(32777);
      this.lastBlendEquationAlpha = GL11.glGetInteger(34877);
      this.blendEnabled = GL11.glIsEnabled(3042);
      this.cullFaceEnabled = GL11.glIsEnabled(2884);
      this.depthTestEnabled = GL11.glIsEnabled(2929);
      this.alphaTestEnabled = GL11.glIsEnabled(2960);
      this.scissorTestEnabled = GL11.glIsEnabled(3089);
   }

   public void restoreGlState() {
      GL20.glUseProgram(this.lastProgram);
      GL11.glBindTexture(3553, this.lastTexture);
      GL13.glActiveTexture(this.lastActiveTexture);
      GL30.glBindVertexArray(this.lastVertexArray);
      GL15.glBindBuffer(34962, this.lastArrayBuffer);
      GL20.glBlendEquationSeparate(this.lastBlendEquationRgb, this.lastBlendEquationAlpha);
      GL14.glBlendFuncSeparate(this.lastBlendSrcRgb, this.lastBlendDstRgb, this.lastBlendSrcAlpha, this.lastBlendDstAlpha);
      if (this.blendEnabled) {
         GL11.glEnable(3042);
      } else {
         GL11.glDisable(3042);
      }

      if (this.cullFaceEnabled) {
         GL11.glEnable(2884);
      } else {
         GL11.glDisable(2884);
      }

      if (this.depthTestEnabled) {
         GL11.glEnable(2929);
      } else {
         GL11.glDisable(2929);
      }

      if (this.alphaTestEnabled) {
         GL11.glEnable(2960);
      } else {
         GL11.glDisable(2960);
      }

      if (this.scissorTestEnabled) {
         GL11.glEnable(3089);
      } else {
         GL11.glDisable(3089);
      }

      GL11.glViewport(this.intBuffer.get(0), this.intBuffer.get(1), this.intBuffer.get(2), this.intBuffer.get(3));
      GL11.glScissor(this.intBuffer_2.get(0), this.intBuffer_2.get(1), this.intBuffer_2.get(2), this.intBuffer_2.get(3));
   }

   public void setupRenderState(int var1, int var2) {
      this.vertexArray = GL30.glGenVertexArrays();
      GL11.glEnable(3042);
      GL14.glBlendEquation(32774);
      GL14.glBlendFuncSeparate(770, 771, 1, 771);
      GL11.glDisable(2884);
      GL11.glDisable(2929);
      GL11.glDisable(2960);
      GL11.glEnable(3089);
      GL11.glViewport(0, 0, var1, var2);
      float var3 = this.imVec2_3.x;
      float var4 = this.imVec2_3.x + this.imVec2.x;
      float var5 = this.imVec2_3.y;
      float var6 = this.imVec2_3.y + this.imVec2.y;
      this.floatBuffer.put(0, 2.0F / (var4 - var3));
      this.floatBuffer.put(5, 2.0F / (var5 - var6));
      this.floatBuffer.put(10, -1.0F);
      this.floatBuffer.put(12, (var4 + var3) / (var3 - var4));
      this.floatBuffer.put(13, (var5 + var6) / (var6 - var5));
      this.floatBuffer.put(15, 1.0F);
      GL20.glUseProgram(this.shaderProgram);
      GL20.glUniform1i(this.textureUniform, 0);
      GL20.glUniformMatrix4(this.projMtxUniform, false, this.floatBuffer);
      GL30.glBindVertexArray(this.vertexArray);
      GL15.glBindBuffer(34962, this.vertexBuffer);
      GL15.glBindBuffer(34963, this.indexBuffer);
      GL20.glEnableVertexAttribArray(this.positionAttrib);
      GL20.glEnableVertexAttribArray(this.uvAttrib);
      GL20.glEnableVertexAttribArray(this.colorAttrib);
      GL20.glVertexAttribPointer(this.positionAttrib, 2, 5126, false, 20, 0L);
      GL20.glVertexAttribPointer(this.uvAttrib, 2, 5126, false, 20, 8L);
      GL20.glVertexAttribPointer(this.colorAttrib, 4, 5121, true, 20, 16L);
   }

   public void destroyVertexArray() {
      GL30.glDeleteVertexArrays(this.vertexArray);
   }

   public void setupViewportCallback() {
      ImGui.getPlatformIO().setRendererRenderWindow(new ImGuiViewportCallback(this));
   }

   public void destroyPlatformWindows() {
      ImGui.destroyPlatformWindows();
   }

   public int compileShader(int var1, CharSequence var2) {
      int var3 = GL20.glCreateShader(var1);
      GL20.glShaderSource(var3, var2);
      GL20.glCompileShader(var3);
      if (GL20.glGetShaderi(var3, 35713) == 0) {
         throw new IllegalStateException("Failed to compile shader:\n" + GL20.glGetShaderInfoLog(var3, 9999999));
      } else {
         return var3;
      }
   }

   public String getVertexShaderLegacy() {
      return this.glslVersion + "\nuniform mat4 ProjMtx;\nattribute vec2 Position;\nattribute vec2 UV;\nattribute vec4 Color;\nvarying vec2 Frag_UV;\nvarying vec4 Frag_Color;\nvoid main()\n{\n  Frag_UV = UV;\n  Frag_Color = Color;\n  gl_Position = ProjMtx * vec4(Position.xy,0,1);\n}\n";
   }

   public String getVertexShaderModern() {
      return this.glslVersion + "\nuniform mat4 ProjMtx;\nin vec2 Position;\nin vec2 UV;\nin vec4 Color;\nout vec2 Frag_UV;\nout vec4 Frag_Color;\nvoid main()\n{\n  Frag_UV = UV;\n  Frag_Color = Color;\n  gl_Position = ProjMtx * vec4(Position.xy,0,1);\n}\n";
   }

   public String getVertexShader300() {
      return this.glslVersion + "\nprecision highp float;\nlayout (location = 0) in vec2 Position;\nlayout (location = 1) in vec2 UV;\nlayout (location = 2) in vec4 Color;\nuniform mat4 ProjMtx;\nout vec2 Frag_UV;\nout vec4 Frag_Color;\nvoid main()\n{\n  Frag_UV = UV;\n  Frag_Color = Color;\n  gl_Position = ProjMtx * vec4(Position.xy,0,1);\n}\n";
   }

   public String getVertexShader410() {
      return this.glslVersion + "\nlayout (location = 0) in vec2 Position;\nlayout (location = 1) in vec2 UV;\nlayout (location = 2) in vec4 Color;\nuniform mat4 ProjMtx;\nout vec2 Frag_UV;\nout vec4 Frag_Color;\nvoid main()\n{\n  Frag_UV = UV;\n  Frag_Color = Color;\n  gl_Position = ProjMtx * vec4(Position.xy,0,1);\n}\n";
   }

   public String getFragmentShaderLegacy() {
      return this.glslVersion + "\n#ifdef GL_ES\n  precision mediump float;\n#endif\nuniform sampler2D Texture;\nvarying vec2 Frag_UV;\nvarying vec4 Frag_Color;\nvoid main()\n{\n  gl_FragColor = Frag_Color * texture2D(Texture, Frag_UV.st);\n}\n";
   }

   public String getFragmentShaderModern() {
      return this.glslVersion + "\nuniform sampler2D Texture;\nin vec2 Frag_UV;\nin vec4 Frag_Color;\nout vec4 Out_Color;\nvoid main()\n{\n  Out_Color = Frag_Color * texture(Texture, Frag_UV.st);\n}\n";
   }

   public String getFragmentShader300() {
      return this.glslVersion + "\nprecision mediump float;\nuniform sampler2D Texture;\nin vec2 Frag_UV;\nin vec4 Frag_Color;\nlayout (location = 0) out vec4 Out_Color;\nvoid main()\n{\n  Out_Color = Frag_Color * texture(Texture, Frag_UV.st);\n}\n";
   }

   public String getFragmentShader410() {
      return this.glslVersion + "\nin vec2 Frag_UV;\nin vec4 Frag_Color;\nuniform sampler2D Texture;\nlayout (location = 0) out vec4 Out_Color;\nvoid main()\n{\n  Out_Color = Frag_Color * texture(Texture, Frag_UV.st);\n}\n";
   }
}
