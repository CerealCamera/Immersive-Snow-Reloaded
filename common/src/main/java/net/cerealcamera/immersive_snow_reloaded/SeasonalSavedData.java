package net.cerealcamera.immersive_snow_reloaded;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class SeasonalSavedData extends SavedData {
    private int seasonalTicks;
    private int coldSeasonalTicks;

    public static final SavedDataType<SeasonalSavedData> ID = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(ImmersiveSnowReloaded.MOD_ID, "seasonal_data"),
            SeasonalSavedData::new,
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.intRange(0, 10000).fieldOf("seasonalTicks").forGetter(sd -> sd.seasonalTicks),
                    Codec.intRange(0, 80000).fieldOf("coldSeasonalTicks").forGetter(sd -> sd.coldSeasonalTicks)
            ).apply(instance, SeasonalSavedData::new)),
            null
    );

    public SeasonalSavedData(int seasonalTicks, int coldSeasonalTicks) {
        this.seasonalTicks = seasonalTicks;
        this.coldSeasonalTicks = coldSeasonalTicks;
    }

    public SeasonalSavedData() {}

    public int getSeasonalTicks() {
        return this.seasonalTicks;
    }

    public int getColdSeasonalTicks() {
        return this.coldSeasonalTicks;
    }

    public void setSeasonalTicks(int seasonalTicks) {
        this.seasonalTicks = Mth.clamp(seasonalTicks, 0, 10000);
        setDirty();
    }

    public void setColdSeasonalTicks(int coldSeasonalTicks) {
        this.coldSeasonalTicks = Mth.clamp(coldSeasonalTicks, 0, 80000);
        setDirty();
    }
}
