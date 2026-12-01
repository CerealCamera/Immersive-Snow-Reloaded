package net.cerealcamera.immersive_snow_reloaded;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;

public class Memory {
    // TODO: fix some chunks not staying in the queue and some chunks not recalculating
    private static final boolean SERENE_SEASONS = ModHooks.sereneSeasonsLoaded();

    private static final ArrayList<ChunkPos> identifiers = new ArrayList<>();
    private static final ArrayList<Entry> entries = new ArrayList<>();

    public static void remember(Level level, ChunkPos chunkPos) {
        identifiers.add(chunkPos);
        if (SERENE_SEASONS)
            entries.add(new Entry(SeasonalLogic.getProcessChance(level, false, false), SeasonalLogic.getProcessChance(level, true, false)));
    }

    public static void forget(ChunkPos chunkPos) {
        int index = identifiers.indexOf(chunkPos);
        if (index == -1) return;

        identifiers.remove(index);
        entries.remove(index);
    }

    public static boolean shouldRecalculate(Level level, ChunkPos chunkPos) {
        boolean shouldRecalculate = SERENE_SEASONS ? getDifference(level, chunkPos) >= Configuration.data.memoryThreshold : !identifiers.contains(chunkPos);

        if (shouldRecalculate) forget(chunkPos); // Clear out so memory doesn't grow forever
        return shouldRecalculate;
    }

    private static double getDifference(Level level, ChunkPos chunkPos) {
        int index = identifiers.indexOf(chunkPos);
        if (index == -1) return 1;

        Entry entry = entries.get(index);
        double difference = SeasonalLogic.getProcessChance(level, false, false) - entry.seasonalTicks;
        double coldDifference = SeasonalLogic.getProcessChance(level, true, false) - entry.coldSeasonalTicks;

        return Math.max(difference, coldDifference);
    }

    public static void erase() {
        identifiers.clear();
        entries.clear();
    }

    private record Entry(double seasonalTicks, double coldSeasonalTicks) {}
}
