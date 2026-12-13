package com.alexu.cse223.labyrinth.domain.creation;

import lombok.Getter;

/**
 * The size classes of a generated maze and what each one contains.
 */
@Getter
public enum MazeSize {

    /** Small maze (8x8 to 13x13). */
    SMALL(1, 1),
    /** Medium maze (14x14 to 27x27). */
    MEDIUM(2, 2),
    /** Large maze (28x28 to 40x40). */
    LARGE(3, 3);

    private static final int SMALL_MAX_AREA = 13 * 13;
    private static final int MEDIUM_MAX_AREA = 27 * 27;

    /**
     * -- GETTER --
     *  Returns how many wells a maze of this size gets.
     *
     * @return the number of wells to place
     */
    private final int wellCount;
    /**
     * -- GETTER --
     *  Returns how many loophole pairs a maze of this size gets.
     *
     * @return the number of loophole pairs to place each pair uses two cells
     */
    private final int loopholePairs;

    MazeSize(int wellCount, int loopholePairs){
        this.wellCount = wellCount;
        this.loopholePairs = loopholePairs;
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
