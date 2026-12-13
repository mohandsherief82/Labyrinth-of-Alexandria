import { Component, input, output } from "@angular/core";
import { GameStateDto } from "../../../models/game-models";
import { ButtonPrimary } from "../../shared/button-primary/button-primary";
import { RouterLink } from "@angular/router";

@Component({
    imports: [ButtonPrimary, RouterLink],
    selector: "app-end-game",
    styleUrl: "./end-game.css",
    templateUrl: "./end-game.html",
})
export class EndGame {
    state = input.required<GameStateDto | null>()
    restart = output();

    formatTime(ms = 0): string {
        alert(this.state());
        const totalSeconds = Math.floor(ms / 1000);
        const minutes = Math.floor(totalSeconds / 60);
        const seconds = totalSeconds % 60;

        return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
    }
}
