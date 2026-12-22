package com.huyetis.huyethoakiem;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Hinh anh cua Cong Bi Ngan: re cay o giua va vong hoa bi ngan do. size = ban kinh. */
public class GateEntity extends TimedEntity {
    public GateEntity(EntityType<? extends GateEntity> type, Level level) {
        super(type, level);
    }
}
