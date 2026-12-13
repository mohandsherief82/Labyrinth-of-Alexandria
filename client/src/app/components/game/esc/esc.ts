import { Component, model, output, signal, WritableSignal } from "@angular/core";
import { ButtonPrimary } from "../../shared/button-primary/button-primary";
import { Slider } from "./slider/slider";
import { RouterLink } from "@angular/router";
import { FormsModule } from "@angular/forms";

@Component({
    imports: [ButtonPrimary, Slider, RouterLink, FormsModule],
    selector: "app-esc",
    styleUrl: "./esc.css",
    templateUrl: "./esc.html",
})
export class Esc {
    zoom = model.required<number>();
    fog = model.required<number>();
    esc = model.required<number>();
    changingSlider = signal(false);

    save = output();
    restart = output();

    saveGameText = model("Save Session");

}
