package com.gtextras.gt.meteor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The offsets of a Blood Magic meteor of a given radius, ordered bottom layer first and rim to centre. */
final class MeteorShape {

    private static final Map<Integer, int[][]> CACHE = new ConcurrentHashMap<>();

    private MeteorShape() {}

    static int[][] of(int radius) {
        return CACHE.computeIfAbsent(radius, MeteorShape::build);
    }

    private static int[][] build(int radius) {
        List<int[]> out = new ArrayList<>();
        float limit = (radius + 0.5f) * (radius + 0.5f);
        for (int y = -radius; y <= radius; y++) {
            List<int[]> layer = new ArrayList<>();
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z <= limit) layer.add(new int[] { x, y, z });
                }
            }
            layer.sort((a, b) -> Integer.compare(b[0] * b[0] + b[2] * b[2], a[0] * a[0] + a[2] * a[2]));
            out.addAll(layer);
        }
        return out.toArray(new int[0][]);
    }
}
