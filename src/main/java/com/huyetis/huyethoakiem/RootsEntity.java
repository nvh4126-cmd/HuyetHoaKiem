package com.huyetis.huyethoakiem;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Bo re cay anh dao troi mot muc tieu. size = chieu cao cua re (block). */
public class RootsEntity extends TimedEntity {
    public RootsEntity(EntityType<? extends RootsEntity> type, Level level) {
        super(type, level);
    }
}
