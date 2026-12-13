import { Component, HostListener, OnDestroy, OnInit, WritableSignal, inject, signal } from '@angular/core';
import { Location } from '@angular/common';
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
    private readonly location = inject(Location);

    gameState = signal<GameStateDto | null>(null);
    fogRadius = signal(6);   
    zoomLevel = signal(80);
    saveGameText = signal("Save Session");

    private gameId = '';
    private isMoving = false;
    private esc = signal(0);
    private isSaved = signal(true);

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

        const navState = this.location.getState() as { isNew?: boolean } | null;

        if (navState?.isNew) {
            this.isSaved.set(false);
            this.location.replaceState(this.location.path());
        } else {
            this.gameService.listGames().subscribe((saved) => {
                const sessions = Object.entries(saved).map(([name, session]) => (session.sessionId));
                this.isSaved.set(sessions.includes(this.gameId));
            });
        }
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

    restart() {
        this.gameService.restartGame(this.gameId).subscribe({
            next: (data) => {
                this.gameState.set(data);
                this.esc.set(0)       
            },
            error: (err) => {
                console.error("Couldn't Restart Game", err);
            }
        });
    }

    save() {
        this.gameService.saveGame(this.gameId, {saveName : this.gameId.replaceAll('-', '')}).subscribe({
            next: (data) => {
                this.buttonTextChange(this.saveGameText, 'Saved!', 'Save Session')
                this.isSaved.set(true);
            },
            error: (err) => {
                console.error("Couldn't Save Game", err);
                this.buttonTextChange(this.saveGameText, "Couldn't Save!", 'Save Session')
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
        if (!this.isSaved()) this.gameService.deleteGame(this.gameId).subscribe();
    }

    buttonTextChange(sign : WritableSignal<string>, text: string, orig : string) {
        sign.set(text);
        setTimeout(() => {sign.set(orig)}, 1500);
    }
}