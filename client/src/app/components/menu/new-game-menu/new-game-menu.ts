import { Component, computed, inject, linkedSignal, signal } from "@angular/core";
import { Location } from "@angular/common";
import { ButtonPrimary } from "../../shared/button-primary/button-primary";
import { Router, RouterLink } from "@angular/router";
import { FormsModule } from "@angular/forms";
import { Level } from "../../../models/level.enum";
import { GameService } from "../../../services/game.service";
import { StartGameRequestDto } from "../../../models/start-game-request";
import { MenuPanel } from "../../shared/menu-panel/menu-panel";
import { BackDirective } from "../../shared/back.directive";
import { MazeSummaryDto, MazeTemplateRequest } from "../../../models/maze";

@Component({
    imports: [ButtonPrimary, BackDirective, FormsModule, MenuPanel],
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
    ];

    private readonly gameService = inject(GameService);
    private readonly router = inject(Router);
    private readonly location = inject(Location);

    template = signal(
        (this.location.getState() as { template?: MazeSummaryDto } | null)?.template
    );

    level = signal<Level>(Level.EASY);
    mazeId = linkedSignal(() => this.template()?.id ?? "New Maze");
    width = linkedSignal(() => this.template()?.width ?? 10);
    height = linkedSignal(() => this.template()?.height ?? 10);
    seed = signal<number | undefined>(undefined);

    gameReq = computed<StartGameRequestDto>(() => ({
        level: this.level(),
        seed: this.seed(),
        mazeId: this.mazeId(),
    }));

    templateReq = computed<MazeTemplateRequest>(() => ({
        id: this.mazeId(),
        seed: this.seed() ?? 0,
        width: this.width(),
        height: this.height(),
    }));

    constructor() {
        this.location.replaceState(this.location.path());
    }

    templateBtn() {
        if (this.template() === undefined) {
            this.router.navigate(["/mazes"]);
        } else {
            this.template.set(undefined);
            this.seed.set(undefined);
        }
    }

    startGame() {
        this.gameService.startGame(this.gameReq()).subscribe((data) => {
            this.router.navigate([`/play/${data.gameId}`]);
        });
    }

    saveTemplate() {
        this.gameService.saveTemplate(this.templateReq()).subscribe();
    }
}