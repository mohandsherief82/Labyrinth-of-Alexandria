import { Component, input, signal } from "@angular/core";
import { MazeSummaryDto } from "../../../../models/maze";

@Component({
    imports: [],
    selector: "app-maze-card",
    styleUrl: "./maze-card.css",
    templateUrl: "./maze-card.html",
})
export class MazeCard {
    maze = input.required<MazeSummaryDto>();
}
