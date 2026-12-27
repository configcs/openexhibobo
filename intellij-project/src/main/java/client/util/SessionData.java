package client.util;

public class SessionData {
   public final String username;
   public final String token;
   public final String uuid;
   public final String type;

   public SessionData(String var1, String var2, String var3, String var4) {
      this.username = var1;
      this.token = var2;
      this.uuid = var3;
      this.type = var4;
   }

   public String getText() {
      return this.username;
   }

   public String getText_2() {
      return this.token;
   }

   public String getText_3() {
      return this.uuid;
   }

   public String getText_4() {
      return this.type;
   }

   public SessionData computeSessionData(String var1, String var2, String var3, String var4) {
      return new SessionData(var1, var2, var3, var4);
   }

   public String toString() {
      String var1 = this.type;
      String var2 = this.uuid;
      String var3 = this.token;
      String var4 = this.username;
      return "Session(username=" + var4 + ", uuid=" + var3 + ", token=" + var2 + ", type=" + var1 + ")";
   }

   public int hashCode() {
      int var1 = this.username.hashCode();
      var1 = var1 * 31 + this.token.hashCode();
      var1 = var1 * 31 + this.uuid.hashCode();
      var1 = var1 * 31 + this.type.hashCode();
      return var1;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof SessionData)) {
         return false;
      } else {
         SessionData var2 = (SessionData)var1;
         if (!this.username.equals(var2.username)) {
            return false;
         } else if (!this.token.equals(var2.token)) {
            return false;
         } else {
            return this.uuid.equals(var2.uuid) ? false : this.type.equals(var2.type);
         }
      }
   }
}
