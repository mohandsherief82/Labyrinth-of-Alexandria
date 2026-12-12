import { Component, HostListener, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLinkWithHref } from '@angular/router';
import { GameService } from '../../services/game.service';
import { GameStateDto, tile } from '../../models/game-models';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';
import { Hud } from './hud/hud';
import { FormsModule } from '@angular/forms';
import { Maze } from './maze/maze';
import { Esc } from './esc/esc';
import { EndGame } from './end-game/end-game';

@Component({
    selector: 'app-game',
    imports: [Hud, Maze, Esc, EndGame],
    templateUrl: './game.html',
    styleUrl: './game.css',
})
export class Game {
    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly gameService = inject(GameService);

    gameState = signal<GameStateDto | null>(null);
    fogRadius = signal(6);   
    zoomLevel = signal(80);

    private gameId = '';
    private isMoving = false;
    private esc = signal(0);

    ngOnInit() {
        this.gameId = this.route.snapshot.paramMap.get('id') ?? '';
        if (!this.gameId) { 
            this.router.navigate(['/']);
            return;
        }
        
        this.gameService.getGame(this.gameId).subscribe({
            next: (data) => {
                this.gameState.set(data);

                if (data == null) {
                    this.router.navigate(['/']);
                    return;
                }
            },

            error: (err: HttpErrorResponse) => {
                this.router.navigate(['/']);
                return;
            }
        });
    }

    move(dir: string): void {
        if (this.isMoving || this.esc() || this.gameState()?.state != 'IN_PROGRESS') return;
        this.isMoving = true;

        this.gameService.move(this.gameId, { direction: dir }).subscribe({
            next: (data) => {
                this.gameState.set(data);
                setTimeout(() => (this.isMoving = false), 50);
            },
            error: (err) => {
                this.isMoving = false;
                console.error('Move failed', err);
            }
        });
    }

    @HostListener('window:keydown', ['$event'])
    handleKeyDown(event: KeyboardEvent): void {
        if (event.repeat) return;

        switch (event.key) {
        case 'ArrowUp':
            event.preventDefault();
            this.move("UP");
            break;
        case 'ArrowDown':
            event.preventDefault();
            this.move("DOWN");
            break;
        case 'ArrowLeft':
            event.preventDefault();
            this.move("LEFT");
            break;
        case 'ArrowRight':
            event.preventDefault();
            this.move("RIGHT");
            break;
        case 'Escape':
            event.preventDefault();
            this.esc.update(v => 1-v);
            break;
        }
    }

    @HostListener('window:beforeunload')
    ngOnDestroy() {
        this.gameService.deleteGame(this.gameId).subscribe();
    }
}