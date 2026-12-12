import { Level } from "./level.enum";

export interface StartGameRequestDto {
  mazeId: string,
  level: Level,
  seed?: number
}

export interface SavedSession {
  id: string;
  savedAt: Date;
}