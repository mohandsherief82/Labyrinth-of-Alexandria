export interface MazeSummaryDto {
    id: string;
    width: number;
    height: number;
    numExits: number;
    numLoopHolePairs: number;
}

export interface MazeTemplateRequest {
    id: string;
    seed: number;
    width: number;
    height: number;
}

export interface MazeTemplateDto {
    id: string;
    seed: number;
    width: number;
    height: number;
}