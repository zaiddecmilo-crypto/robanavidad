package net.xmcstudio.robanavidad.story;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Progreso de la historia guardado en el mundo (overworld). */
public class StoryData extends SavedData {
    public int stage = Stage.INTRO;
    public int progress = 0;
    /** El cartel de créditos ya salió en este mundo: nunca vuelve a aparecer (ni con /saltar ni al recargar). */
    public boolean creditsShown = false;
    public boolean midFight = false;
    public final List<BlockPos> gifts = new ArrayList<>();
    public BlockPos cabin = null;

    public static StoryData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(StoryData::load, StoryData::new, "robanavidad_story");
    }

    public static StoryData load(CompoundTag tag) {
        StoryData d = new StoryData();
        d.stage = tag.getInt("Stage");
        d.progress = tag.getInt("Progress");
        d.creditsShown = tag.getBoolean("CreditsShown");
        d.midFight = tag.getBoolean("MidFight");
        for (long l : tag.getLongArray("Gifts")) d.gifts.add(BlockPos.of(l));
        if (tag.getBoolean("HasCabin")) d.cabin = BlockPos.of(tag.getLong("Cabin"));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("Stage", stage);
        tag.putInt("Progress", progress);
        tag.putBoolean("CreditsShown", creditsShown);
        tag.putBoolean("MidFight", midFight);
        tag.putLongArray("Gifts", gifts.stream().mapToLong(BlockPos::asLong).toArray());
        tag.putBoolean("HasCabin", cabin != null);
        if (cabin != null) tag.putLong("Cabin", cabin.asLong());
        return tag;
    }
}
