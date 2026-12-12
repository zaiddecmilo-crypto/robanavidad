package net.xmcstudio.robanavidad.story;

/** Etapas de la historia (se guardan en el mundo). */
public final class Stage {
    public static final int INTRO = 0;   // Escucha al Robanavidad (aparece de lejos + créditos)
    public static final int GIFTS = 1;   // Encuentra los 3 regalos malditos
    public static final int CHASE = 2;   // Sobrevive 45 s
    public static final int TRAVEL = 3;  // Llega al Monte Escarcha (cabaña)
    public static final int FIGHT = 4;   // Derrota al Robanavidad
    public static final int DONE = 5;    // Navidad salvada
    private Stage() {}
}
