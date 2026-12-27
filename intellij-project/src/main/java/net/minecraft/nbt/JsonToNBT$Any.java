package net.minecraft.nbt;

public abstract class JsonToNBT$Any {
   public String json;

   public abstract NBTBase parse() throws NBTException;
}
