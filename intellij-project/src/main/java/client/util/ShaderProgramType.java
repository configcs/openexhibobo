package client.util;

public enum ShaderProgramType {
   NONE(""),
   SHADOW("shadow"),
   GBUFFERS("gbuffers"),
   DEFERRED("deferred"),
   COMPOSITE("composite");

   public final String prefix;

   ShaderProgramType(String arg2) {
      this.prefix = arg2;
   }

   public String getText() {
      return this.prefix;
   }
}
