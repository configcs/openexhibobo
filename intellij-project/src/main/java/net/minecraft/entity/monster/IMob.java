package net.minecraft.entity.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.passive.IAnimals;

public interface IMob extends IAnimals {
   Predicate mobSelector = new IMob$1();
   Predicate VISIBLE_MOB_SELECTOR = new IMob$2();
}
