package net.cerealcamera.immersive_snow_reloaded;

import net.cerealcamera.immersive_snow_reloaded.hook.SereneSeasonsHook;
import net.cerealcamera.immersive_snow_reloaded.mixin.ChunkMapAccessor;
import net.cerealcamera.immersive_snow_reloaded.mixin.MinecraftServerInvoker;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import sereneseasons.api.season.Season;

public class ImmersiveSnowReloadedEvents {
    private static final boolean SERENE_SEASONS = ModHooks.sereneSeasonsLoaded();

    public static void onLevelLoad(ServerLevel level) {
        Queue.clear();
        Memory.erase();
    }

    public static void onLevelUnload(ServerLevel level) {
        Queue.clear();
        Memory.erase();
    }

    public static void onChunkLoad(ServerLevel level, ChunkAccess chunk) {
       if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;
       Queue.tryAdd(chunk.getPos(), false);
    }

    public static void onChunkUnload(ServerLevel level, ChunkAccess chunk) {
        if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;
        Queue.remove(chunk.getPos());
        Memory.forget(chunk.getPos());
    }

    public static void onWorldTick(ServerLevel level) {
        MinecraftServerInvoker server = (MinecraftServerInvoker) level.getServer();
        if (!level.dimension().identifier().toString().equals("minecraft:overworld")) return;

        if (SERENE_SEASONS) {
            Season season = SereneSeasonsHook.getCurrentSeason(level);

            if (season == Season.WINTER && level.getWeatherData().isRaining())
                Logic.incrementSeasonalTicks(1);
            else if (season == Season.SPRING)
                Logic.incrementSeasonalTicks(level.getWeatherData().isRaining() ? 2 : 1);
        }

        if (Queue.isEmpty()) {
            Queue.shuffle();
            return;
        }

        for (int i = 0; i < Mth.clamp(Queue.size(), 0, Configuration.data.maxChunksToProcessPerTick); i++) {
            Queue.Entry entry = Queue.pop();
            ChunkPos chunkPos = entry.pos();
            int sittingFor = entry.waitingFor();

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
                if (sittingFor < 100 || Configuration.data.onlyReleaseOnUnload) {
                    Queue.add(new Queue.Entry(chunkPos, Configuration.data.onlyReleaseOnUnload ? 0 : sittingFor + 1), false);
                    i--; // Act as if we never began processing this chunk, to make sure we at least process something.
                } else {
                    // It's been sitting for a while, and it's still not loaded. Let's just forget it -- it'll make its
                    // way back into the queue eventually.
                    Memory.forget(chunkPos);
                }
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

        Memory.erase();
        Queue.clear();

        ChunkMapAccessor chunkMap = (ChunkMapAccessor) level.getChunkSource().chunkMap;
        for (ChunkHolder chunk : chunkMap.getVisibleChunkMap().values()) {
            Queue.tryAdd(chunk.getPos(), false);
        }
    }
}
