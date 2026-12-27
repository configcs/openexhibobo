package net.minecraft.client.renderer.block.model;

public enum ItemCameraTransforms$TransformType {
   NONE,
   THIRD_PERSON,
   FIRST_PERSON,
   HEAD,
   GUI,
   GROUND,
   FIXED;

   public static final ItemCameraTransforms$TransformType[] $VALUES = j();

   public static ItemCameraTransforms$TransformType[] j() {
      return new ItemCameraTransforms$TransformType[]{NONE, THIRD_PERSON, FIRST_PERSON, HEAD, GUI, GROUND, FIXED};
   }
}
