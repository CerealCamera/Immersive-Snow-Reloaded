package net.cerealcamera.immersive_snow_reloaded.hook;

import glitchcore.event.EventManager;
import net.cerealcamera.immersive_snow_reloaded.ImmersiveSnowReloadedEvents;
import net.cerealcamera.immersive_snow_reloaded.SeasonalLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonChangedEvent;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.init.ModTags;
import sereneseasons.season.SeasonHooks;

// Code adapted from Snow Real Magic mod
// https://github.com/Snownee/SnowRealMagic/blob/d6ea96f5a2eefc4bf25f233417e33f1e0690eef2/src/main/java/snownee/snow/compat/sereneseasons/SereneSeasonsCompat.java

public class SereneSeasonsHook {
    private static Season.SubSeason getPrevSeason(Season.SubSeason season) {
        return switch (season) {
            case EARLY_SPRING ->  Season.SubSeason.LATE_WINTER;
            case MID_SPRING -> Season.SubSeason.EARLY_SPRING;
            case LATE_SPRING -> Season.SubSeason.MID_SPRING;
            case EARLY_SUMMER -> Season.SubSeason.LATE_SPRING;
            case MID_SUMMER -> Season.SubSeason.EARLY_SUMMER;
            case LATE_SUMMER -> Season.SubSeason.MID_SUMMER;
            case EARLY_AUTUMN -> Season.SubSeason.LATE_SUMMER;
            case MID_AUTUMN -> Season.SubSeason.EARLY_AUTUMN;
            case LATE_AUTUMN -> Season.SubSeason.MID_AUTUMN;
            case EARLY_WINTER -> Season.SubSeason.LATE_AUTUMN;
            case MID_WINTER -> Season.SubSeason.EARLY_WINTER;
            case LATE_WINTER -> Season.SubSeason.MID_WINTER;
        };
    };

    public static void init() {
        EventManager.addListener((SeasonChangedEvent.Standard event) -> {
            Level level = event.getLevel();
            if (level.isClientSide() || !level.dimension().identifier().toString().equals("minecraft:overworld")) return;

            Season.SubSeason prevSeason = event.getPrevSeason();
            Season.SubSeason newSeason = event.getNewSeason();

            if (prevSeason != getPrevSeason(newSeason) && (newSeason.getSeason() == Season.WINTER || newSeason.getSeason() == Season.SPRING || newSeason == Season.SubSeason.LATE_AUTUMN)) {
                setApproximateSeasonalTicks(level);
            } else if (prevSeason.getSeason() != newSeason.getSeason()) {
                if (newSeason.getSeason() == Season.WINTER || newSeason.getSeason() == Season.SPRING) {
                    SeasonalLogic.setSeasonalTicks(level, 0);
                    if (newSeason.getSeason() == Season.SPRING)
                        SeasonalLogic.setColdSeasonalTicks(level, 0);
                } else if (newSeason.getSeason() == Season.SUMMER) {
                    SeasonalLogic.setSeasonalTicks(level, 2000);
                    SeasonalLogic.setColdSeasonalTicks(level, 32000);
                } else {
                    SeasonalLogic.setSeasonalTicks(level, 3000);
                    SeasonalLogic.setColdSeasonalTicks(level, 48000);
                }
            } else if (newSeason == Season.SubSeason.LATE_AUTUMN) {
                SeasonalLogic.setColdSeasonalTicks(level, 0);
            }

            ImmersiveSnowReloadedEvents.onSeasonChange((ServerLevel) level);
        });
    }

    public static void setApproximateSeasonalTicks(Level level) {
        Season.SubSeason season = getCurrentSubSeason(level);

        if (season == Season.SubSeason.LATE_AUTUMN) {
            SeasonalLogic.setSeasonalTicks(level, 3000);
            SeasonalLogic.setColdSeasonalTicks(level, 32000);
            return;
        }

        SeasonalLogic.setSeasonalTicks(level, season == Season.SubSeason.EARLY_SPRING || season == Season.SubSeason.EARLY_WINTER ? 1500 : 4000);
        SeasonalLogic.setColdSeasonalTicks(level, season == Season.SubSeason.MID_SPRING ? 32000 : 64000);
    }

    public static boolean shouldMelt(Level level, Biome biome, BlockPos pos) {
        return !coldEnoughToSnow(level, biome, pos);
    }

    public static boolean coldEnoughToSnow(Level level, Biome biome, BlockPos pos) {
        return SeasonHooks.getBiomeTemperature(level, Holder.direct(biome), pos, level.getSeaLevel()) < 0.15F;
    }

    public static boolean coldEnoughToSnowInSeason(Level level, Biome biome, BlockPos pos, Season.SubSeason season) {
        return SeasonHooks.getBiomeTemperatureInSeason(season, Holder.direct(biome), pos, level.getSeaLevel()) < 0.15F;
    }

    public static Season getCurrentSeason(Level level) {
        return SeasonHelper.getSeasonState(level).getSeason();
    }

    public static Season.SubSeason getCurrentSubSeason(Level level) {
        return SeasonHelper.getSeasonState(level).getSubSeason();
    }

    public static boolean isColdBiome(Level level, Biome biome, BlockPos pos) {
        return coldEnoughToSnowInSeason(level, biome, pos, Season.SubSeason.LATE_AUTUMN);
    }

    public static boolean isSeasonal(Biome biome) {
        Holder<Biome> biomeHolder = Holder.direct(biome);
        return !biomeHolder.is(ModTags.Biomes.BLACKLISTED_BIOMES) && !biomeHolder.is(ModTags.Biomes.TROPICAL_BIOMES);
    }
}
