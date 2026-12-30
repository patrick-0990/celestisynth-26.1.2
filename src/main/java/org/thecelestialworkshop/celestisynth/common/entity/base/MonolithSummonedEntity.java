package org.thecelestialworkshop.celestisynth.common.entity.base;

import javax.annotation.Nullable;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;

public interface MonolithSummonedEntity {
   void setMonolith(@Nullable StarMonolith var1);

   @Nullable
   StarMonolith getMonolith();
}
