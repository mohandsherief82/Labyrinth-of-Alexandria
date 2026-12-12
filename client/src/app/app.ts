import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AssetPreloaderService } from './services/asset.preloader';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: `./app.html`,
  styleUrl: './app.css',
})
export class App {

  private readonly preloader = inject(AssetPreloaderService);

  ngOnInit(): void {
    this.preloader.preload([
      '/background.png',

      '/menus/main-menu-background.png',
      '/menus/background_inner.png',
      '/menus/background_outer.png',

      '/menus/logo.png',

      '/menus/buttons/button_normal_lg.png',
      '/menus/buttons/button_hover_lg.png',
      '/menus/buttons/button_disabled_lg.png',
      '/menus/buttons/button_normal_md.png',
      '/menus/buttons/button_hover_md.png',
      '/menus/buttons/button_disabled_md.png',
      '/menus/buttons/button_normal_sm.png',
      '/menus/buttons/button_hover_sm.png',
      '/menus/buttons/button_disabled_sm.png',
      
      
      '/menus/maze_card/left_unselected.png',
      '/menus/maze_card/right_unselected.png',
      '/menus/maze_card/middle_unselected.png',
      '/menus/maze_card/left_selected.png',
      '/menus/maze_card/right_selected.png',
      '/menus/maze_card/middle_selected.png',

      '/game/enemy/easy.png',
      '/game/enemy/medium.png',
      '/game/enemy/hard.png',
    ]);
  }
}