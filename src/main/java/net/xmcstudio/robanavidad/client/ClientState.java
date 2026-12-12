package net.xmcstudio.robanavidad.client;

import net.xmcstudio.robanavidad.network.MissionPacket;
import net.xmcstudio.robanavidad.network.SubtitlePacket;

/** Estado visual que el servidor nos manda. Solo cliente. */
public final class ClientState {
    public static final int CREDITS_TICKS = 230;

    public static boolean missionVisible;
    public static String objective = "";
    public static int cur, max;
    public static boolean hasTarget;
    public static double tx, ty, tz;

    public static String subSpeaker = "", subText = "";
    public static int subColor, subDuration, subAge;
    public static boolean subPortrait;

    public static int creditsAge = -1;

    public static void applyMission(MissionPacket p) {
        missionVisible = p.visible; objective = p.objective; cur = p.cur; max = p.max;
        hasTarget = p.hasTarget; tx = p.tx; ty = p.ty; tz = p.tz;
    }

    public static void applySubtitle(SubtitlePacket p) {
        if (p.duration <= 0) { subText = ""; subDuration = 0; return; }
        subSpeaker = p.speaker; subColor = p.color; subText = p.text;
        subDuration = p.duration; subAge = 0; subPortrait = p.portrait;
    }

    public static void applyCredits() { creditsAge = 0; }

    public static void tick() {
        if (subDuration > 0 && ++subAge > subDuration) { subDuration = 0; subText = ""; }
        if (creditsAge >= 0 && ++creditsAge > CREDITS_TICKS) creditsAge = -1;
    }

    public static void reset() {
        missionVisible = false; hasTarget = false; subDuration = 0; subText = ""; creditsAge = -1;
    }

    private ClientState() {}
}
