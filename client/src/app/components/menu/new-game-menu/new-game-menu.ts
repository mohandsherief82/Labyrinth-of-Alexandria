import { Component, computed, inject, linkedSignal, Signal, signal, WritableSignal } from "@angular/core";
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
import { timeout } from "rxjs";

@Component({
    imports: [ButtonPrimary, BackDirective, FormsModule, MenuPanel],
    selector: "app-new-game-menu",
    styleUrl: "./new-game-menu.css",
    templateUrl: "./new-game-menu.html",
})
export class NewGameMenu {
    private readonly gameService = inject(GameService);
    private readonly router = inject(Router);
    private readonly location = inject(Location);

    readonly levels = Object.values(Level);
    readonly levelsHints = [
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

    readonly widthLimit = [10, 40];;
    readonly heightLimit = [10, 40];

    template = signal(
        (this.location.getState() as { template?: MazeSummaryDto } | null)?.template
    );

    level = signal<Level>(Level.EASY);
    mazeId = linkedSignal(() => this.template()?.id ?? "New Maze");
    width = linkedSignal(() => this.template()?.width ?? 10);
    height = linkedSignal(() => this.template()?.height ?? 10);
    seed = signal<string>('');

    gameReq = computed<StartGameRequestDto>(() => ({
        level: this.level(),
        seed: this.parseSeed(this.seed()),
        mazeId: this.mazeId().slice(0, 30).trim(),
    }));

    templateReq = computed<MazeTemplateRequest>(() => ({
        id: this.mazeId().slice(0, 30).trim(),
        seed: this.parseSeed(this.seed()) ?? 0,
        width: this.clamp(this.width(), this.widthLimit[0], this.widthLimit[1]),
        height: this.clamp(this.height(), this.heightLimit[0], this.heightLimit[1]),
    }));

    constructor() {
        this.location.replaceState(this.location.path());
    }

    runInvalidAnimation = signal(false);
    saveTemplateText = signal("Save Template")
    startGameText = signal("Start New Game")

    buttonTextChange(sign : WritableSignal<string>, text: string, orig : string) {
        sign.set(text);
        setTimeout(() => {sign.set(orig)}, 1500);
    }

    templateBtn() {
        if (this.template() === undefined) {
            this.router.navigate(["/mazes"]);
        } else {
            this.template.set(undefined);
            this.seed.set('');
        }
    }

    startGame() {
        this.gameService.startGame(this.gameReq()).subscribe({
            next: (data) => {
                this.router.navigate([`/play/${data.gameId}`]);
            },

            error: () => {
                this.buttonTextChange(this.startGameText, "Couldn't Start Game", "Start New Game");
            }
        });
    }

    saveTemplate() {
        if (this.isValidMazeName(this.mazeId())) {
            this.gameService.saveTemplate(this.templateReq()).subscribe({
                next: () => {
                    this.buttonTextChange(this.saveTemplateText, "Saved!", "Save Template");
                },

                error: () => {
                    this.buttonTextChange(this.saveTemplateText, "Couldn't Save", "Save Template");
                }
            });
            
        } else {
            this.runInvalidAnimation.set(false);
            requestAnimationFrame(() => {
                this.runInvalidAnimation.set(true);
            })
        }
    }
    

    // Validations

    // convert any given seed to a valid number
    parseSeed(raw: string){
        const s = raw.trim();
        if (!s) return undefined;

        const num = Number(s);
        if (Number.isSafeInteger(num)) return num;

        let hash = 0;
        for (let i = 0; i < s.length; i++) {

            // | 0 so that js starts wrapping on overflow instead of rounding
            hash = (hash * 31 + s.charCodeAt(i)) | 0;
        }
        return Math.abs(hash);
    }

    // check if the val is a number and clamp it
    clamp = (val: number, min: number, max: number) => {
        const num = Number(val);
        return Number.isNaN(num) ? min : Math.min(Math.max(Math.trunc(num), min), max);
    };

    // validate the maze name
    isValidMazeName(str: string) {
        if (str.length < 5 || str.length > 30 || str.trim() == '') {
            return false;
        }

        for (let ch of str) {
            let isLower = ch >= 'a' && ch <= 'z';
            let isUpper = ch >= 'A' && ch <= 'Z';
            let isDigit = ch >= '0' && ch <= '9';
            let isSpace = ch === ' ';

            if (!isLower && !isUpper && !isDigit && !isSpace) {
                return false;
            }
        }

        return true;
    }
}