package client.security;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

public class AuthResponse {
   @SerializedName("code")
   public String code;
   @SerializedName("message")
   public String message;
   @SerializedName("data")
   public JsonObject jsonObject;
   @SerializedName("timestamp")
   public long timestamp;

   public boolean isSuccess() {
      return "SUCCESS".equals(this.code);
   }

   public boolean isInvalidUser() {
      return "INVALID_USER".equals(this.code);
   }

   public boolean isInvalidPassword() {
      return "INVALID_PASSWORD".equals(this.code);
   }

   public boolean isInvalidHwid() {
      return "INVALID_HWID".equals(this.code);
   }

   public boolean isBanned() {
      return "BANNED".equals(this.code);
   }

   public boolean isPublicKey() {
      return "PUBLIC_KEY".equals(this.code);
   }
}
