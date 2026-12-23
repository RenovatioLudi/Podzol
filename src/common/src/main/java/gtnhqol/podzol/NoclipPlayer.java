package gtnhqol.podzol;

/** Added to Player by a mixin. */
public interface NoclipPlayer {

    /** Whether Podzol's noclip is on for this player in this tick. */
    boolean podzol$noclipping();

    /** Server side: whether this player's client has creativeNoclip on. True until the client says otherwise. */
    boolean podzol$wanted();

    void podzol$setWanted(boolean wanted);

    /** Server side: the abilities changed (a game mode switch). Ends noclip at once if it no longer applies. */
    void podzol$abilitiesChanged();
}
