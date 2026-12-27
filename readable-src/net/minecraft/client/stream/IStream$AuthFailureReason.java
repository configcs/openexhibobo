package net.minecraft.client.stream;

public enum IStream$AuthFailureReason {
   ERROR,
   INVALID_TOKEN;

   public static final IStream$AuthFailureReason[] $VALUES = W();

   public static IStream$AuthFailureReason[] W() {
      return new IStream$AuthFailureReason[]{ERROR, INVALID_TOKEN};
   }
}
