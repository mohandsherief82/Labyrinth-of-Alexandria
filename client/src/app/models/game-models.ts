import { Level } from "./level.enum";

export interface HudDto {
    lives: number;
    position: PositionDto;
    turnNumber: number;
    compassBearing: number;
    gemsCollected: number;
    level: Level;
}

export interface StartGameRequestDto {
    mazeId: string;
    level: Level;
    seed?: number;
    width: number;
    height: number;
}

export interface SavedSession {
    id: string;
    savedAt: Date;
}

export interface PositionDto {
    x: number;
    y: number;
}

export interface MoveRequestDto {
    direction: string,
}

export interface GameEventDto {
    type: string,
    elapsedTime: number,
}

export interface GameStateDto {
    gameId: string;
    state: string;
    level: Level;
    width: number;
    height: number;
    cells: string[][];
    heroPosition: PositionDto;
    enemyPositions: PositionDto[];
    gemPositions: PositionDto[];
    hud: HudDto;
    events: GameEventDto[];
    elapsedTime: number;
}

export interface tile {
    type: string;
    entities: {
        type: string, asset: string, moves: boolean
    } [];
    variant: string;
    decor?: string;
}