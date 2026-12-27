package exhibition.gui.screen;

public class LoginScreenState {
   public static LoginScreenState loginScreenState = computeLoginScreenState("Idle");
   public static LoginScreenState loginScreenState_2 = computeLoginScreenState("Authenticating");
   public static LoginScreenState loginScreenState_3 = computeLoginScreenState("Success");
   public static LoginScreenState loginScreenState_4 = computeLoginScreenState("Error");
   public static LoginScreenState loginScreenState_5 = computeLoginScreenState("Login Failed");
   public static LoginScreenState loginScreenState_6 = computeLoginScreenState("Invalid Password");
   public static LoginScreenState loginScreenState_7 = computeLoginScreenState("Invalid HWID");
   String stateName;

   static LoginScreenState computeLoginScreenState(String var0) {
      return new LoginScreenState(var0);
   }

   LoginScreenState(String var1) {
      this.stateName = var1;
   }

   public String getText() {
      return this.stateName;
   }
}
