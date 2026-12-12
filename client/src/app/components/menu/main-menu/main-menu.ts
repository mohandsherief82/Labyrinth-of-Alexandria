import { Component } from "@angular/core";
import { ButtonPrimary } from "../../shared/button-primary/button-primary";
import { RouterLink } from "@angular/router";

@Component({
    imports: [ButtonPrimary, RouterLink],
    selector: "app-main-menu",
    styleUrl: "./main-menu.css",
    templateUrl: "./main-menu.html",
})
export class MainMenu {
}
