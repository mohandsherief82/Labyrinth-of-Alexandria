import { Level } from "./level.enum";

export interface StartGameRequestDto {
  mazeId: string,
  level: Level,
  seed?: number
}