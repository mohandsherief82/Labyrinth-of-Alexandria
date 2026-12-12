import { Component, input } from "@angular/core";
import { GameStateDto } from "../../../models/game-models";

@Component({
    imports: [],
    selector: "app-end-game",
    styleUrl: "./end-game.css",
    templateUrl: "./end-game.html",
})
export class EndGame {
    state = input.required<GameStateDto | null>()

    formatTime(ms = 0): string {
        const totalSeconds = Math.floor(ms / 1000);
        const minutes = Math.floor(totalSeconds / 60);
        const seconds = totalSeconds % 60;

        return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
    }
}
