package exhibition.util.security;

public class AuthResult {
   public boolean success;
   public String error;
   public int uid = -1;
   public boolean beta = false;
   public String message;

   public boolean isSuccess() {
      return this.success;
   }

   public boolean isInvalidUser() {
      return "invalid_user".equals(this.error);
   }

   public boolean isInvalidPassword() {
      return "invalid_password".equals(this.error);
   }

   public boolean isBanned() {
      return "banned".equals(this.error);
   }

   public boolean isAccessDenied() {
      return "access_denied".equals(this.error);
   }

   public boolean isLoginFailed() {
      return "login_failed".equals(this.error);
   }
}
