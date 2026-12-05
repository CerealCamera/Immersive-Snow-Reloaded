package net.cerealcamera.immersive_snow_reloaded;

import net.cerealcamera.immersive_snow_reloaded.mixin.ChunkMapAccessor;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;

public class Queue {

    /** Queue for chunks to be processed in the current tick. */
    private static final ArrayList<ChunkPos> currentTickChunks = new ArrayList<>();

    /** Queue for chunks to be processed in the next tick. */
    private static final ArrayList<ChunkPos> nextTickChunks = new ArrayList<>();

    /** Adds a chunk to the queue if it isn't in it already. */
    public static void tryAdd(ChunkPos chunkPos, boolean currentTick) {
        if (!currentTickChunks.contains(chunkPos) && !nextTickChunks.contains(chunkPos)) {
            add(chunkPos, currentTick);
        }
    }

    /** Immediately adds an entry to the queue. */
    public static void add(ChunkPos chunkPos, boolean currentTick) {
        if (currentTick) currentTickChunks.add(chunkPos);
        else nextTickChunks.add(chunkPos);
    }

    /** Returns the size of the current-tick queue. */
    public static int size() {
        return currentTickChunks.size();
    }

    /** Returns true if the current-tick queue is empty. */
    public static boolean isEmpty() {
        return currentTickChunks.isEmpty();
    }

    /** Removes the element at the front of the current-tick queue and returns it. */
    public static ChunkPos pop() {
        return currentTickChunks.removeFirst();
    }

    /** Removes a specific chunk from the queue. */
    public static void remove(ChunkPos chunkPos) {
        currentTickChunks.remove(chunkPos);
        nextTickChunks.remove(chunkPos);
    }

    /** Shuffles items from the next-tick queue to the end of the current-tick queue. */
    public static void shuffle() {
        currentTickChunks.addAll(nextTickChunks);
        nextTickChunks.clear();
    }

    /** Clears all items in both the current-tick and next-tick queues. */
    public static void clear() {
        currentTickChunks.clear();
        nextTickChunks.clear();
    }

    /** Adds all visible chunks to the queue. */
    public static void addAll(ServerLevel level) {
        if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;

        Queue.clear();
        DeferredQueue.resetValues();
        DeferredQueue.clear();

        ChunkMapAccessor chunkMap = (ChunkMapAccessor) level.getChunkSource().chunkMap;
        for (ChunkHolder chunk : chunkMap.getVisibleChunkMap().values()) {
            Queue.tryAdd(chunk.getPos(), false);
        }
    }
}
