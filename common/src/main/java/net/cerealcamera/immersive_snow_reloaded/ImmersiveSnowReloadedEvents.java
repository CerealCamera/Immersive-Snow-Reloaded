package net.cerealcamera.immersive_snow_reloaded;

import net.cerealcamera.immersive_snow_reloaded.mixin.ChunkMapAccessor;
import net.cerealcamera.immersive_snow_reloaded.mixin.MinecraftServerInvoker;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;

public class ImmersiveSnowReloadedEvents {
    private static final boolean SERENE_SEASONS = ModHooks.sereneSeasonsLoaded();

    public static void onLevelLoad(ServerLevel level) {
        if (SERENE_SEASONS) {
            SeasonalLogic.init(level);
            DeferredQueue.resetValues();
            DeferredQueue.clear();
        }

        Queue.clear();
    }

    public static void onLevelUnload(ServerLevel level) {
        Queue.clear();
        DeferredQueue.clear();
    }

    public static void onChunkLoad(ServerLevel level, ChunkAccess chunk) {
       if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;
       Queue.tryAdd(chunk.getPos(), false);
    }

    public static void onChunkUnload(ServerLevel level, ChunkAccess chunk) {
        if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;
        Queue.remove(chunk.getPos());
        DeferredQueue.remove(chunk.getPos());
    }

    public static void onWorldTick(ServerLevel level) {
        MinecraftServerInvoker server = (MinecraftServerInvoker) level.getServer();
        if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;

        if (SERENE_SEASONS) {
            SeasonalLogic.incrementSeasonalTicks(level);
            DeferredQueue.tick(level);
        }

        if (Queue.isEmpty()) {
            Queue.shuffle();
            return;
        }

        for (int i = 0; i < Math.min(Queue.size(), Configuration.data.maxChunksToProcessPerTick); i++) {
            ChunkPos chunkPos = Queue.pop();

            // Check that not only the chunk is loaded, but its neighbors too. This is because, when sending block
            // updates that cross a chunk boundary, it will block until that chunk is loaded, which will cause
            // immense delay. The advantage of doing it all in a massive if-statement is that we immediately break if
            // one of the chunks isn't loaded, instead of waiting to check them all.
            if (!level.hasChunk(chunkPos.x(), chunkPos.z())
                    || !level.hasChunk(chunkPos.x() - 1, chunkPos.z() - 1)
                    || !level.hasChunk(chunkPos.x() + 1, chunkPos.z() - 1)
                    || !level.hasChunk(chunkPos.x() - 1, chunkPos.z() + 1)
                    || !level.hasChunk(chunkPos.x() + 1, chunkPos.z() + 1))
            {
                Queue.add(chunkPos, false);
                i--;
                continue;
            }

            Logic.processChunk(level, chunkPos);

            // Stop if there's no time left, and we've processed the minimum number of chunks.
            if (!server.snow$hasTimeRemaining() && i >= Configuration.data.minChunksToProcessPerTick) {
                break;
            }
        }
    }

    public static void onSeasonChange(ServerLevel level) {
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
