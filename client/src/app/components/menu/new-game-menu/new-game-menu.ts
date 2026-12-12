import { Component, inject } from "@angular/core";
import { ButtonPrimary } from "../../shared/button-primary/button-primary";
import { RouterLink } from "@angular/router";
import { FormsModule } from "@angular/forms";
import { Level } from "../../../models/level.enum";
import { GameService } from "../../../services/game.service";
import { StartGameRequestDto } from "../../../models/start-game-request";
import { MenuPanel } from "../../shared/menu-panel/menu-panel";

@Component({
    imports: [ButtonPrimary, RouterLink, FormsModule, MenuPanel],
    selector: "app-new-game-menu",
    styleUrl: "./new-game-menu.css",
    templateUrl: "./new-game-menu.html",
})
export class NewGameMenu {
    levels = Object.values(Level);
    levelsHints = [
        {
            description: "Guardians roam the maze randomally.",
            titleColor: "#78afa5",
        },
        {
            description: "Guardians hunt you when you get close.",
            titleColor: "#d9b96e",
        },
        {
            description: "Guardians always track you.",
            titleColor: "#ce7963",
        },

    ]


    private readonly gameService = inject(GameService);

    level: Level = Level.EASY;
    playerName = 'New Maze';
    width = 10;
    height = 10;
    seed = undefined;

    createMaze() {
        let req : StartGameRequestDto = {
            playerName: this.playerName,
            level: this.level,
            seed: this.seed,
            mazeId: '',
        }

        this.gameService.startGame(req).subscribe();
    }
    
}
