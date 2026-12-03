package net.cerealcamera.immersive_snow_reloaded;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.HashMap;

public class Memory {
    // TODO: fix some chunks not staying in the queue and some chunks not recalculating
    private static final boolean SERENE_SEASONS = ModHooks.sereneSeasonsLoaded();

    private static final HashMap<ChunkPos, Entry> data = new HashMap<ChunkPos, Entry>();

    public static void remember(Level level, ChunkPos chunkPos) {
        data.put(chunkPos, getEntry(level));
    }

    public static void forget(ChunkPos chunkPos) {
        data.remove(chunkPos);
    }

    public static boolean shouldRecalculate(Level level, ChunkPos chunkPos) {
        boolean shouldRecalculate = SERENE_SEASONS ? getDifference(level, chunkPos) >= Configuration.data.memoryThreshold : !data.containsKey(chunkPos);

        if (shouldRecalculate) forget(chunkPos); // Clear out so memory doesn't grow forever
        return shouldRecalculate;
    }

    private static double getDifference(Level level, ChunkPos chunkPos) {
        Entry entry = data.getOrDefault(chunkPos, new Entry(-1, -1));
        double difference = SeasonalLogic.getProcessChance(level, false, false) - entry.seasonalTicks;
        double coldDifference = SeasonalLogic.getProcessChance(level, true, false) - entry.coldSeasonalTicks;

        return Math.max(difference, coldDifference);
    }

    public static void erase() {
        data.clear();
    }

    private static Entry getEntry(Level level) {
        if (SERENE_SEASONS) return new Entry(SeasonalLogic.getProcessChance(level, false, false), SeasonalLogic.getProcessChance(level, true, false));
        return new Entry(0, 0);
    }

    private record Entry(double seasonalTicks, double coldSeasonalTicks) {}
}
