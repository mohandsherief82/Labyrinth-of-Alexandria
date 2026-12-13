import { Component, OnInit, inject, signal } from '@angular/core';
import { GameService } from '../../../services/game.service';
import { MazeSummaryDto } from '../../../models/maze';
import { ButtonPrimary } from '../../shared/button-primary/button-primary';
import { RouterLink } from '@angular/router';
import { MenuPanel } from '../../shared/menu-panel/menu-panel';
import { BackDirective } from "../../shared/back.directive";
import { MenuCard } from '../../shared/menu-card/menu-card';
import { SavedSession } from '../../../models/game-models';

@Component({
    imports: [ButtonPrimary, BackDirective, RouterLink, MenuPanel, MenuCard],
    selector: "app-load-game-menu",
    styleUrl: "./load-game-menu.css",
    templateUrl: "./load-game-menu.html",
})
export class LoadGameMenu {
    private readonly gameService = inject(GameService);
    
    selectedGame = signal<SavedSession | null>(null);
    games = signal<SavedSession[]>([]);

    constructor() {
        this.gameService.listGames().subscribe((data) => {
            const seen = new Set<string>();

            const sessions: SavedSession[] = Object.entries(data)
            .map(([name, session]) => ({
                name,
                savedAt: new Date(session.savedAt.toString()),
                id: session.sessionId,
            }))
            .sort((a, b) => b.savedAt.getTime() - a.savedAt.getTime())

            this.games.set(sessions);
        });
    }

    deleteGame(game : SavedSession | null) {
        if (game != null) {
            this.gameService.deleteGame(game.id).subscribe({
                next: () => {
                    this.games.set(this.games().filter((v) => v.name != game.name));
                    this.selectedGame.set(null);
                }
            });
        }
    }

    // Helper function to view the time
    
    timeAgo(date: Date): string {
        let seconds = Math.floor((Date.now() - date.getTime()) / 1000);
        if (seconds < 60) return 'Just now';

        let units : [string, number][] = [
            ['year', 31536000],
            ['month', 2592000],
            ['day', 86400],
            ['hour', 3600],
            ['min', 60],
        ];

        for (let [label, secs] of units) {
            let count = Math.floor(seconds / secs);
            if (count >= 1) {
                return `${count} ${label}${count > 1 ? 's' : ''} ago`;
            }
        }

        return 'Just now';
    }
}