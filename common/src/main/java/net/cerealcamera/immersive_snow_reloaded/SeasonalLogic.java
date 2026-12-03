package net.cerealcamera.immersive_snow_reloaded;

import net.cerealcamera.immersive_snow_reloaded.hook.SereneSeasonsHook;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import sereneseasons.api.season.Season;

public class SeasonalLogic {
    private static SeasonalSavedData savedData;

    public static void init(Level level) {
        savedData = level.getServer().getDataStorage().computeIfAbsent(SeasonalSavedData.ID);

        if (level.getServer().getDataStorage().get(SeasonalSavedData.ID) == null) {
            SereneSeasonsHook.setApproximateSeasonalTicks(level);
        } else {
            setSeasonalTicks(level, savedData.getSeasonalTicks());
            setColdSeasonalTicks(level, savedData.getColdSeasonalTicks());
        }
    }

    public static double getProcessChance(Level level, boolean cold, boolean strict) {
        if (cold) {
            Season.SubSeason season = SereneSeasonsHook.getCurrentSubSeason(level);

            if (!strict && season.getSeason() == Season.AUTUMN && season != Season.SubSeason.LATE_AUTUMN)
                return 0;
            return savedData.getColdSeasonalTicks() / 64000.0;
        }
        return savedData.getSeasonalTicks() / 4000.0;
    }

    public static void incrementSeasonalTicks(ServerLevel level) {
        Season.SubSeason season = SereneSeasonsHook.getCurrentSubSeason(level);

        int seasonalTicks = 0;
        if (season.getSeason() == Season.SPRING)
            seasonalTicks = 1;
        else if (season.getSeason() == Season.WINTER && level.getWeatherData().isRaining())
            seasonalTicks = 1;

        int coldSeasonalTicks = 0;
        if (season.getSeason() == Season.WINTER || season == Season.SubSeason.LATE_AUTUMN && level.getWeatherData().isRaining()) {
            coldSeasonalTicks = 1;
            if (season.getSeason() == Season.WINTER) coldSeasonalTicks = 16;
        } else if (season.getSeason() == Season.SPRING && season != Season.SubSeason.EARLY_SPRING) {
            coldSeasonalTicks = 16;
        }

        savedData.setSeasonalTicks(savedData.getSeasonalTicks() + seasonalTicks);
        savedData.setColdSeasonalTicks(savedData.getColdSeasonalTicks() + coldSeasonalTicks);
    }

    public static void setSeasonalTicks(Level level, int seasonalTicks) {
        savedData.setSeasonalTicks(seasonalTicks);
    }

    public static void setColdSeasonalTicks(Level level, int coldSeasonalTicks) {
        savedData.setColdSeasonalTicks(coldSeasonalTicks);
    }
}
