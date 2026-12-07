import { Component } from "@angular/core";
import { ButtonPrimary } from "../shared/button-primary/button-primary";

@Component({
    imports: [ButtonPrimary],
    selector: "app-game",
    styleUrl: "./game.css",
    templateUrl: "./game.html",
})
export class Game {}
