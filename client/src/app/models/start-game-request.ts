import { Level } from "./level.enum";

export interface StartGameRequestDto {
  playerName: string,
  mazeId: string,
  level: Level,
  seed?: number
}