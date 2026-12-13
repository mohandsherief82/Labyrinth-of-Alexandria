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
    ignoreId: boolean;
}

export interface SaveGameRequest {
    saveName: string;
}

export interface SavedSession {
    id: string;
    name: string;
    savedAt: Date;
}
export interface SavedSessionInfo {
    sessionId: string;
    savedAt: String;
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
    elapsedTime: number;
    events: GameEventDto[];
}

export interface tile {
    type: string;
    entities: {
        type: string, asset: string, moves: boolean
    } [];
    variant: string;
    decor?: string;
}

export const FLOOR_DECORS: string[] = [
    'floor_bush',
    'floor_pebbles',
    'floor_bones',
    'floor_skull',
    'floor_pottery',
    'floor_sand',
    'floor_crack',
];

export const WALL_DECORS: string[] = [
    'wall_torch',
    'wall_vine',
    'wall_cracks',
    'wall_eye_carving',
    'wall_key',
    'wall_chain',
    'wall_cobweb',
    'wall_moss',
];