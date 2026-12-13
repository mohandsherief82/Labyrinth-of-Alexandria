import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { MazeSummaryDto, MazeTemplateRequest } from '../models/maze';
import { GameStateDto, MoveRequestDto, SavedSession, SavedSessionInfo, SaveGameRequest, StartGameRequestDto } from '../models/game-models';

@Injectable({ providedIn: 'root' })
export class GameService {
    private readonly http = inject(HttpClient);
    private readonly url = 'http://localhost:8080/api';

    
    listGames() {
        return this.http.get<Record<string, SavedSessionInfo>>(`${this.url}/games/saved`);
    }
    
    deleteGame(id: string) {
        return this.http.delete(`${this.url}/games/${id}`);
    }

    saveGame(id: string, req: SaveGameRequest) {
        return this.http.post(`${this.url}/games/${id}/save`, req);
    }
    

    
    listMazes() {
        return this.http.get<MazeSummaryDto[]>(`${this.url}/mazes`);
    }
    
    saveTemplate(req: MazeTemplateRequest) {
        return this.http.post(`${this.url}/mazes/templates`, req);
    }
    
    deleteTemplate(id: string) {
        return this.http.delete(`${this.url}/mazes/templates/${encodeURIComponent(id)}`);
    }
    
    
    

    startGame(req: StartGameRequestDto) {
        return this.http.post<GameStateDto>(`${this.url}/games`, req);
    }
    
    restartGame(id: string) {
        return this.http.post<GameStateDto>(`${this.url}/games/${id}/restart`, null);
    }
    
    getGame(id: string) {
        return this.http.get<GameStateDto>(`${this.url}/games/${id}`);
    }
    
    move(id: string, req: MoveRequestDto) {
        return this.http.post<GameStateDto>(`${this.url}/games/${id}/moves`, req);
    }
}