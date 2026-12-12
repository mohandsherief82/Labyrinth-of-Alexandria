import { Component, computed, input } from "@angular/core";
import { HudDto } from "../../../models/game-models";

@Component({
    imports: [],
    selector: "app-hud",
    styleUrl: "./hud.css",
    templateUrl: "./hud.html",
})
export class Hud {
    hud = input<HudDto>();

    toSentenceCase(str : string) {
        return str ? str.charAt(0).toUpperCase() + str.slice(1).toLowerCase() : "";
    }

    dir = computed(() => {
        return ['N','NE','E','SE','S','SW','W','NW'][Math.round((this.hud()?.compassBearing ?? 0) / 45) % 8];
    })
}
