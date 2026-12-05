package net.cerealcamera.immersive_snow_reloaded;

import net.cerealcamera.immersive_snow_reloaded.mixin.ChunkMapAccessor;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;

public class DeferredQueue {

    /** Queue for chunks to be processed in the current tick. */
    private static final ArrayList<ChunkPos> queue = new ArrayList<>();

    private static double lastProcessChance;
    private static double lastColdProcessChance;

    public static void tick(ServerLevel level) {
        if (SeasonalLogic.shouldRecalculate(lastProcessChance, lastColdProcessChance)) {
            ChunkMapAccessor chunkMap = (ChunkMapAccessor) level.getChunkSource().chunkMap;
            for (ChunkHolder chunkHolder : chunkMap.getVisibleChunkMap().values()) {
                if (!level.isPositionEntityTicking(chunkHolder.getPos().getWorldPosition()) || Configuration.data.recalculateLoadedChunks)
                    DeferredQueue.tryAdd(chunkHolder.getPos());
            }
            resetValues();
        }

        if (!isEmpty()) {
            for (int i = 0; i < Math.min(size(), Configuration.data.maxUnsimulatedChunksToUpdatePerTick); i++) {
                Queue.tryAdd(pop(), true);
            }
        }
    }

    public static void resetValues() {
        lastProcessChance = SeasonalLogic.getProcessChance(false);
        lastColdProcessChance = SeasonalLogic.getProcessChance(true);
    }

    /** Adds a chunk to the queue if it isn't in it already. */
    public static void tryAdd(ChunkPos chunkPos) {
        if (!queue.contains(chunkPos)) {
            add(chunkPos);
        }
    }

    /** Immediately adds an entry to the queue. */
    public static void add(ChunkPos chunkPos) {
        queue.add(chunkPos);
    }

    /** Returns the size of the current-tick queue. */
    public static int size() {
        return queue.size();
    }

    /** Returns true if the current-tick queue is empty. */
    public static boolean isEmpty() {
        return queue.isEmpty();
    }

    /** Removes the element at the front of the current-tick queue and returns it. */
    public static ChunkPos pop() {
        return queue.removeFirst();
    }

    /** Removes a specific chunk from the queue. */
    public static void remove(ChunkPos chunkPos) {
        queue.remove(chunkPos);
    }

    /** Clears all items in both the current-tick and next-tick queues. */
    public static void clear() {
        queue.clear();
    }
}
