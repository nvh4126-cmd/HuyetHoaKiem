package com.huyetis.huyethoakiem;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Danh sach lanh dia dang hoat dong ma client can ve. */
public final class ClientDomains {
    private static final List<Domain> LIST = new ArrayList<>();

    private ClientDomains() {
    }

    public static List<Domain> all() {
        return LIST;
    }

    public static void add(double x, double y, double z, double radius, int duration) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        LIST.add(new Domain(x, y, z, radius, mc.level.getGameTime(), duration));
    }

    public static void removeExpired(long now) {
        LIST.removeIf(d -> now < d.startTick || now - d.startTick > d.duration + 5L);
    }

    public static final class Domain {
        public final double x;
        public final double y;
        public final double z;
        public final double radius;
        public final long startTick;
        public final int duration;

        /** Toa do hoa bi ngan (tuong doi so voi tam), sinh co dinh theo vi tri. */
        public final float[] lilyX;
        public final float[] lilyZ;
        public final float[] lilySize;
        public final float[] lilyDelay;
        public final int insideCount;

        private Domain(double x, double y, double z, double radius, long startTick, int duration) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = radius;
            this.startTick = startTick;
            this.duration = duration;

            Random rnd = new Random(Double.doubleToLongBits(x * 31.0D + z * 17.0D + y));
            int inside = 420;
            int outside = 180;
            int total = inside + outside;
            this.insideCount = inside;
            this.lilyX = new float[total];
            this.lilyZ = new float[total];
            this.lilySize = new float[total];
            this.lilyDelay = new float[total];
            for (int i = 0; i < total; i++) {
                double angle = rnd.nextDouble() * Math.PI * 2.0D;
                double r;
                if (i < inside) {
                    r = radius * 0.96D * Math.sqrt(rnd.nextDouble());
                } else {
                    r = radius + 1.0D + rnd.nextDouble() * 9.0D;
                }
                this.lilyX[i] = (float) (Math.cos(angle) * r);
                this.lilyZ[i] = (float) (Math.sin(angle) * r);
                this.lilySize[i] = 0.9F + rnd.nextFloat() * 0.6F;
                this.lilyDelay[i] = rnd.nextFloat() * 25.0F;
            }
        }
    }
}
