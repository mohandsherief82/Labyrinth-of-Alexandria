import { Component, input } from "@angular/core";

@Component({
    imports: [],
    selector: "app-menu-panel",
    styleUrl: "./menu-panel.css",
    templateUrl: "./menu-panel.html",
})
export class MenuPanel {
    menuTitle = input.required<string>(); 
}
