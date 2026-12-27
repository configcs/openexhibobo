package client.util;

public class Version {
   public final int major;
   public final int minor;
   public final int patch;
   public final String suffix;

   public Version(int var1, int var2) {
      this(var1, var2, 0);
   }

   public Version(int var1, int var2, int var3) {
      this(var1, var2, var3, (String)null);
   }

   public Version(int var1, int var2, int var3, String var4) {
      this.major = var1;
      this.minor = var2;
      this.patch = var3;
      this.suffix = var4;
   }

   public int getMajor() {
      return this.major;
   }

   public int getMinor() {
      return this.minor;
   }

   public int getPatch() {
      return this.patch;
   }

   public int getVersionNumber() {
      return this.minor > 9 ? this.major * 100 + this.minor : (this.patch > 9 ? this.major * 100 + this.minor * 10 + 9 : this.major * 100 + this.minor * 10 + this.patch);
   }

   public String toString() {
      return this.suffix == null ? this.major + "." + this.minor + "." + this.patch : this.major + "." + this.minor + "." + this.patch + this.suffix;
   }
}
