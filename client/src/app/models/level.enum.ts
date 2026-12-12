export enum Level {
    EASY = 'EASY',
    MEDIUM = 'MEDIUM',
    HARD = 'HARD',
}

export interface LevelHint {
    description: string;
    titleColor: string;
}

export const LEVEL_HINTS: Record<Level, LevelHint> = {
    [Level.EASY]: {
        description: "Guardians roam the maze randomly.",
        titleColor: "#78afa5",
    },
    [Level.MEDIUM]: {
        description: "Guardians hunt you when you get close.",
        titleColor: "#d9b96e",
    },
    [Level.HARD]: {
        description: "Guardians always track you.",
        titleColor: "#ce7963",
    },
}