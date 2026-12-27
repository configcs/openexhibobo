package client.minecraft;

import client.misc.FloatTriple;
import client.util.AlphaTestState;
import client.util.BlendState;
import client.util.ShaderProgramType;
import java.nio.IntBuffer;
import java.util.Arrays;

public class ShaderProgram {
   public final int index;
   public final String name;
   public final ShaderProgramType shaderProgramType;
   public final ShaderProgram shaderProgram;
   public AlphaTestState alphaTestState;
   public BlendState blendState;
   public FloatTriple floatTriple;
   public final Boolean[] boolValArray = new Boolean[8];
   public int programId;
   public int objectId;
   public String drawBuffers;
   public IntBuffer intBuffer;
   public IntBuffer intBuffer_2;
   public int mipmapEnabled;
   public int countInstances;
   public final boolean[] flagArray = new boolean[8];

   public ShaderProgram(int var1, String var2, ShaderProgramType var3, ShaderProgram var4) {
      this.index = var1;
      this.name = var2;
      this.shaderProgramType = var3;
      this.shaderProgram = var4;
   }

   public ShaderProgram(int var1, String var2, ShaderProgramType var3, boolean var4) {
      this.index = var1;
      this.name = var2;
      this.shaderProgramType = var3;
      this.shaderProgram = var4 ? this : null;
   }

   public void resetStates() {
      this.alphaTestState = null;
      this.blendState = null;
      this.floatTriple = null;
      Arrays.fill(this.boolValArray, (Object)null);
   }

   public void resetProgramIds() {
      this.programId = 0;
      this.objectId = 0;
   }

   public void resetProperties() {
      this.drawBuffers = null;
      this.mipmapEnabled = 0;
      this.countInstances = 0;
      if (this.intBuffer_2 == null) {
         this.intBuffer_2 = Shaders.computeIntBuffer(8);
      }

   }

   public void processShaderProgram(ShaderProgram var1) {
      this.programId = var1.getProgramId();
      this.alphaTestState = var1.getAlphaTestState();
      this.blendState = var1.getBlendState();
      this.floatTriple = var1.getFloatTriple();
      System.arraycopy(var1.getBoolValArray(), 0, this.boolValArray, 0, this.boolValArray.length);
      this.drawBuffers = var1.getText_2();
      this.intBuffer = var1.getIntBuffer();
      this.mipmapEnabled = var1.getMipmapEnabled();
      this.countInstances = var1.getCountInstances();
      System.arraycopy(var1.getFlagArray(), 0, this.flagArray, 0, this.flagArray.length);
   }

   public int getIndex() {
      return this.index;
   }

   public String getText() {
      return this.name;
   }

   public ShaderProgramType getShaderProgramType() {
      return this.shaderProgramType;
   }

   public ShaderProgram getShaderProgram() {
      return this.shaderProgram;
   }

   public int getProgramId() {
      return this.programId;
   }

   public int getObjectId() {
      return this.objectId;
   }

   public String getText_2() {
      return this.drawBuffers;
   }

   public IntBuffer getIntBuffer() {
      return this.intBuffer;
   }

   public IntBuffer getIntBuffer_2() {
      return this.intBuffer_2;
   }

   public int getMipmapEnabled() {
      return this.mipmapEnabled;
   }

   public int getCountInstances() {
      return this.countInstances;
   }

   public AlphaTestState getAlphaTestState() {
      return this.alphaTestState;
   }

   public BlendState getBlendState() {
      return this.blendState;
   }

   public FloatTriple getFloatTriple() {
      return this.floatTriple;
   }

   public Boolean[] getBoolValArray() {
      return this.boolValArray;
   }

   public boolean[] getFlagArray() {
      return this.flagArray;
   }

   public void setProgramId(int var1) {
      this.programId = var1;
   }

   public void setObjectId(int var1) {
      this.objectId = var1;
   }

   public void setText_2(String var1) {
      this.drawBuffers = var1;
   }

   public void setIntBuffer(IntBuffer var1) {
      this.intBuffer = var1;
   }

   public void setMipmapEnabled(int var1) {
      this.mipmapEnabled = var1;
   }

   public void setCountInstances(int var1) {
      this.countInstances = var1;
   }

   public void setAlphaTestState(AlphaTestState var1) {
      this.alphaTestState = var1;
   }

   public void setBlendState(BlendState var1) {
      this.blendState = var1;
   }

   public void setFloatTriple(FloatTriple var1) {
      this.floatTriple = var1;
   }

   public String getResolvedName() {
      if (this.programId == 0) {
         return "none";
      } else {
         ShaderProgram var2;
         for(var2 = this; var2.getObjectId() != this.programId; var2 = var2.getShaderProgram()) {
            if (var2.getShaderProgram() == null || var2.getShaderProgram() == var2) {
               return "unknown";
            }
         }

         return var2.getText();
      }
   }

   public String toString() {
      String var10000 = this.name;
      int var10001 = this.programId;
      int var10002 = this.objectId;
      String var1 = this.getResolvedName();
      int var2 = var10002;
      int var3 = var10001;
      String var4 = var10000;
      return "name: " + var4 + ", id: " + var3 + ", ref: " + var2 + ", real: " + var1;
   }
}
