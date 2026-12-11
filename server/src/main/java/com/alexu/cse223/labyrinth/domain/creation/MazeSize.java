package com.alexu.cse223.labyrinth.domain.creation;

/**
 * The size classes of a generated maze and what each one contains.
 */
public enum MazeSize{

    SMALL(1, 1, 1),         // 8x8 - 13x13
    MEDIUM(2, 2, 1),        // 14x14 - 27x27
    LARGE(3, 3, 2);         // 28x28 - 40x40

    private static final int SMALL_MAX_AREA = 13 * 13;
    private static final int MEDIUM_MAX_AREA = 27 * 27;

    private final int wellCount;
    private final int loopholePairs;
    private final int exitCount;

    MazeSize(int wellCount, int loopholePairs, int exitCount){
        this.wellCount = wellCount;
        this.loopholePairs = loopholePairs;
        this.exitCount = exitCount;
    }

    /**
     * Returns how many wells a maze of this size gets.
     *
     * @return the number of wells to place
     */
    public int getWellCount(){
        return wellCount;
    }

    /**
     * Returns how many loophole pairs a maze of this size gets.
     *
     * @return the number of loophole pairs to place each pair uses two cells
     */
    public int getLoopholePairs(){
        return loopholePairs;
    }

    /**
     * Returns how many exits a maze of this size gets.
     *
     * @return the number of exits to place
     */
    public int getExitCount(){
        return exitCount;
    }

    /**
     * Picks the size class of a maze from its dimensions.
     *
     * @param width  number of columns
     * @param height number of rows
     * @return small up to 13x13 in area, medium up to 27x27, large above that
     */
    public static MazeSize fromDimensions(int width, int height){
        int area = width * height;

        if (area <= SMALL_MAX_AREA) {
            return SMALL;
        }
        if (area <= MEDIUM_MAX_AREA) {
            return MEDIUM;
        }
        return LARGE;
    }
}