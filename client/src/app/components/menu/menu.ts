import { Component } from "@angular/core";
import { ButtonPrimary } from "../shared/button-primary/button-primary";
import { RouterOutlet } from "@angular/router";

@Component({
  selector: 'app-menu',
  imports: [RouterOutlet],
  templateUrl: './menu.html',
  styleUrl: './menu.css',
})
export class Menu {}