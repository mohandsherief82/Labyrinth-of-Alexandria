import { Component, computed, inject, linkedSignal, signal, WritableSignal } from "@angular/core";
import { Location } from "@angular/common";
import { ButtonPrimary } from "../../shared/button-primary/button-primary";
import { Router } from "@angular/router";
import { FormsModule } from "@angular/forms";
import { Level, LEVEL_HINTS } from "../../../models/level.enum";
import { GameService } from "../../../services/game.service";
import { MenuPanel } from "../../shared/menu-panel/menu-panel";
import { BackDirective } from "../../shared/back.directive";
import { MAZE_LIMITS, MazeSummaryDto, MazeTemplateRequest } from "../../../models/maze";
import { StartGameRequestDto } from "../../../models/game-models";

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
    readonly levelHints = LEVEL_HINTS;
    readonly limits = MAZE_LIMITS;

    error = signal("");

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
        width: this.clamp(this.width(), this.limits.width.min, this.limits.width.max),
        height: this.clamp(this.height(), this.limits.height.min, this.limits.height.max),
        ignoreId: this.template() === undefined,
    }));

    templateReq = computed<MazeTemplateRequest>(() => ({
        id: this.mazeId().slice(0, 30).trim(),
        seed: this.parseSeed(this.seed()) ?? 0,
        width: this.clamp(this.width(), this.limits.width.min, this.limits.width.max),
        height: this.clamp(this.height(), this.limits.height.min, this.limits.height.max),
    }));

    constructor() {
        this.location.replaceState(this.location.path());
    }

    runInvalidAnimation = signal<string | null>(null);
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
                this.router.navigate([`/play/${data.gameId}`], {state: {isNew: true}} );
            },

            error: (error) => {
                console.error("Could not start game:", error);
                this.buttonTextChange(this.startGameText, "Couldn't Start Game", "Start New Game");
                this.buttonTextChange(this.error, "Couldn't generate a valid maze, try a different seed.", "");
            }
        });
    }

    saveTemplate() {
        if (!this.isValidMazeName(this.mazeId())) {
            this.runInvalidAnimation.set(null);
            requestAnimationFrame(() => {
                this.runInvalidAnimation.set('name');
            })

            return;
        }
        
        if (this.seed() == null || this.seed() == "") {
            this.runInvalidAnimation.set(null);
            requestAnimationFrame(() => {
                this.runInvalidAnimation.set('seed');
            })
    
            return;
        }

        this.gameService.saveTemplate(this.templateReq()).subscribe({
            next: () => {
                this.buttonTextChange(this.saveTemplateText, "Saved!", "Save Template");
            },
            error: (error) => {
                console.error("Could not save template:", error);
                this.buttonTextChange(this.saveTemplateText, "Couldn't Save", "Save Template");
                this.buttonTextChange(this.error, "Couldn't generate a valid maze, try a different seed.", "");
            }
        });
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