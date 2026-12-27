package net.minecraft.client.resources;

public class Language implements Comparable {
   public final String languageCode;
   public final String v;
   public final String K;
   public final boolean bidirectional;
   public static final String a = "%s (%s)";

   public Language(String var1, String var2, String var3, boolean var4) {
      this.languageCode = var1;
      this.v = var2;
      this.K = var3;
      this.bidirectional = var4;
   }

   public String getLanguageCode() {
      return this.languageCode;
   }

   public boolean isBidirectional() {
      return this.bidirectional;
   }

   public String toString() {
      return String.format("%s (%s)", this.K, this.v);
   }

   public boolean equals(Object var1) {
      return this == var1 ? true : (!(var1 instanceof Language) ? false : this.languageCode.equals(((Language)var1).languageCode));
   }

   public int hashCode() {
      return this.languageCode.hashCode();
   }

   public int compareTo(Language var1) {
      return this.languageCode.compareTo(var1.languageCode);
   }

   public int compareTo(Object var1) {
      return this.compareTo((Language)var1);
   }
}
