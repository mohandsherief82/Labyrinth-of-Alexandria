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

      // menu assets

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
      '/menus/buttons/button_square_normal.png',
      '/menus/buttons/button_square_hover.png',
      
      '/menus/maze_card/left_unselected.png',
      '/menus/maze_card/right_unselected.png',
      '/menus/maze_card/middle_unselected.png',
      '/menus/maze_card/left_selected.png',
      '/menus/maze_card/right_selected.png',
      '/menus/maze_card/middle_selected.png',

      // game assets

      '/game/background.png',
      '/game/fog.png',

      '/game/tiles/floor.png',
      '/game/tiles/exit_west.png',
      '/game/tiles/exit_south.png',
      '/game/tiles/exit_north.png',
      '/game/tiles/exit_east.png',
      '/game/tiles/entrance_west.png',
      '/game/tiles/entrance_south.png',
      '/game/tiles/entrance_north.png',
      '/game/tiles/entrance_east.png',
      '/game/tiles/well.png',
      '/game/tiles/wall_top.png',
      '/game/tiles/wall_front.png',
      '/game/tiles/outside.png',
      '/game/tiles/loophole.png',

      '/game/hero/hero.png',
      '/game/gem/gem.png',

      '/game/decor/wall_chain.png',
      '/game/decor/wall_cobweb.png',
      '/game/decor/wall_cracks.png',
      '/game/decor/wall_eye_carving.png',
      '/game/decor/wall_moss.png',
      '/game/decor/wall_torch.png',
      '/game/decor/wall_vine.png',
      '/game/decor/floor_bones.png',
      '/game/decor/floor_bush.png',
      '/game/decor/floor_crack.png',
      '/game/decor/floor_pebbles.png',
      '/game/decor/floor_pottery.png',
      '/game/decor/floor_sand.png',
      '/game/decor/floor_skull.png',
      '/game/decor/wall_key.png',

      '/game/hud/icons/position.png',
      '/game/hud/icons/skull.png',
      '/game/hud/icons/clock.png',
      '/game/hud/icons/exit.png',
      '/game/hud/icons/gem.png',
      '/game/hud/icons/heart_empty.png',
      '/game/hud/icons/heart_full.png',
      '/game/hud/icons/hourglass.png',
      '/game/hud/icons/loophole.png',
      '/game/hud/compass/compass_needle.png',
      '/game/hud/compass/compass_base.png',
      '/game/hud/compass/compass_center.png',
      '/game/hud/cards/main.png',
      '/game/hud/cards/won.png',
      '/game/hud/cards/compass.png',
      '/game/hud/cards/end.png',
      '/game/hud/cards/lost.png',

      '/game/enemy/easy.png',
      '/game/enemy/medium.png',
      '/game/enemy/hard.png',
    ]);
  }
}