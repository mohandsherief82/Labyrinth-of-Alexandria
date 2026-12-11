import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { MazeSummaryDto } from '../models/maze-summary';
import { StartGameRequestDto } from '../models/start-game-request';
import { GameStateDto, MoveRequestDto } from '../models/game-models';

@Injectable({ providedIn: 'root' })
export class GameService {
    private readonly http = inject(HttpClient);
    private readonly url = 'http://localhost:8080/api';

    listMazes() {
        return this.http.get<MazeSummaryDto[]>(`${this.url}/mazes`);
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
}