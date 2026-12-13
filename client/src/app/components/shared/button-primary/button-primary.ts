import { Component, input, output } from "@angular/core";

@Component({
    imports: [],
    selector: "app-button-primary",
    styleUrl: "./button-primary.css",
    templateUrl: "./button-primary.html",
})
export class ButtonPrimary {
    label = input()
    clicked = output()
    size = input('lg');
    disable = input(false)

    height = input(72);
}
