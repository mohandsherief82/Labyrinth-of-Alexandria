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
}
