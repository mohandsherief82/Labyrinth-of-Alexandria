import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { MazeSummaryDto, MazeTemplateRequest } from '../models/maze';
import { StartGameRequestDto } from '../models/start-game-request';
import { GameStateDto, MoveRequestDto } from '../models/game-models';

@Injectable({ providedIn: 'root' })
export class GameService {
    private readonly http = inject(HttpClient);
    private readonly url = 'http://localhost:8080/api';

    
    listGames() {
        return this.http.get<Record<string, string>>(`${this.url}/games/saved`);
    }

    startGame(req: StartGameRequestDto) {
        return this.http.post<GameStateDto>(`${this.url}/games`, req);
    }
    
    deleteGame(id: string) {
        return this.http.delete(`${this.url}/games/${id}`);
    }
    
    getGame(id: string) {
        return this.http.get<GameStateDto>(`${this.url}/games/${id}`);
    }
    
    move(id: string, req: MoveRequestDto) {
        return this.http.post<GameStateDto>(`${this.url}/games/${id}/moves`, req);
    }
    
    listMazes() {
        return this.http.get<MazeSummaryDto[]>(`${this.url}/mazes`);
    }

    saveTemplate(req: MazeTemplateRequest) {
        return this.http.post(`${this.url}/mazes/templates`, req);
    }

    deleteTemplate(id: string) {
        return this.http.delete(`${this.url}/mazes/templates/${id} `);
    }
}