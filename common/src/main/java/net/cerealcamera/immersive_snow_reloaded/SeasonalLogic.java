package net.cerealcamera.immersive_snow_reloaded;

import net.cerealcamera.immersive_snow_reloaded.hook.SereneSeasonsHook;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import sereneseasons.api.season.Season;

public class SeasonalLogic {
    private static SeasonalSavedData savedData;

    public static void init(Level level) {
        savedData = level.getServer().getDataStorage().computeIfAbsent(SeasonalSavedData.ID);

        if (level.getServer().getDataStorage().get(SeasonalSavedData.ID) == null) {
            setApproximateSeasonalTicks(level);
        }
    }

    public static double getProcessChance(boolean cold) {
        if (cold) return savedData.getColdSeasonalTicks() / 80000.0;
        return savedData.getSeasonalTicks() / 10000.0;
    }

    public static void incrementSeasonalTicks(ServerLevel level) {
        Season.SubSeason season = SereneSeasonsHook.getCurrentSubSeason(level);

        // TODO: slower melting over time
        int seasonalTicks = 0;
        if (season.getSeason() != Season.WINTER)
            seasonalTicks = 1;
        else if (level.getWeatherData().isRaining())
            seasonalTicks = 2;

        int coldSeasonalTicks;
        if (season.getSeason() == Season.WINTER || season == Season.SubSeason.LATE_AUTUMN || season == Season.SubSeason.EARLY_SPRING && level.getWeatherData().isRaining()) {
            coldSeasonalTicks = 1;
            if (season.getSeason() == Season.WINTER) coldSeasonalTicks = 16;
        } else {
            coldSeasonalTicks = 16;
        }

        savedData.setSeasonalTicks(savedData.getSeasonalTicks() + seasonalTicks);
        savedData.setColdSeasonalTicks(savedData.getColdSeasonalTicks() + coldSeasonalTicks);
    }

    public static void setSeasonalTicks(int seasonalTicks) {
        savedData.setSeasonalTicks(seasonalTicks);
    }

    public static void setColdSeasonalTicks(int coldSeasonalTicks) {
        savedData.setColdSeasonalTicks(coldSeasonalTicks);
    }

    public static double getMaxDifference(double lastProcessChance, double lastColdProcessChance) {
        return Mth.absMax(getProcessChance(false) - lastProcessChance, getProcessChance(true) - lastColdProcessChance);
    }

    public static boolean shouldRecalculate(double lastProcessChance, double lastColdProcessChance) {
        return getMaxDifference(lastProcessChance, lastColdProcessChance) >= Configuration.data.unsimulatedChunkUpdateThreshold
                || (getProcessChance(false) == 1.0 || getProcessChance(false) == 0.0) && lastProcessChance != getProcessChance(false)
                || (getProcessChance(true) == 1.0 || getProcessChance(true) == 0.0) && lastColdProcessChance != getProcessChance(true);
    }

    public static void setApproximateSeasonalTicks(Level level) {
        Season.SubSeason season = SereneSeasonsHook.getCurrentSubSeason(level);

        SeasonalLogic.setSeasonalTicks(season == Season.SubSeason.EARLY_SPRING || season == Season.SubSeason.EARLY_WINTER ? 4000 : 10000);
        SeasonalLogic.setColdSeasonalTicks(season == Season.SubSeason.MID_SPRING || season == Season.SubSeason.LATE_AUTUMN ? 40000 : 80000);
    }

    public static void flipSeasonalTicks(boolean cold) {
        if (cold)
            savedData.setColdSeasonalTicks(80000 - savedData.getColdSeasonalTicks());
        else
            savedData.setSeasonalTicks(10000 - savedData.getSeasonalTicks());
    }
}
