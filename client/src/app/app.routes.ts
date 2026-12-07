import { Routes } from '@angular/router';
import { Menu } from './components/menu/menu';
import { MainMenu } from './components/menu/main-menu/main-menu';
import { MazeMenu } from './components/menu/maze-menu/maze-menu';
import { Game } from './components/game/game';
import { NewGameMenu } from './components/menu/new-game-menu/new-game-menu';

export const routes: Routes = [
  {
    path: '',
    component: Menu,
    children: [
      { path: '', component: MainMenu },
      { path: 'mazes', component: MazeMenu },
      { path: 'new-game', component: NewGameMenu },
    ],
  },
  { path: 'play/:id', component: Game },
];