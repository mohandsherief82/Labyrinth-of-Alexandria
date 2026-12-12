import { Component, OnInit, inject, signal } from '@angular/core';
import { GameService } from '../../../services/game.service';
import { MazeSummaryDto } from '../../../models/maze';
import { ButtonPrimary } from '../../shared/button-primary/button-primary';
import { MazeCard } from './maze-card/maze-card';
import { RouterLink } from '@angular/router';
import { StartGameRequestDto } from '../../../models/start-game-request';
import { MenuPanel } from '../../shared/menu-panel/menu-panel';
import { BackDirective } from "../../shared/back.directive";

@Component({
  selector: 'app-maze-menu',
  imports: [ButtonPrimary, BackDirective, MazeCard, RouterLink, MenuPanel],
  templateUrl: './maze-menu.html',
  styleUrl: './maze-menu.css',
})
export class MazeMenu {
  private readonly gameService = inject(GameService);
  
  selectedMaze = signal<MazeSummaryDto | null>(null);
  
  mazes = signal<MazeSummaryDto[]>([]);

  constructor() {
    this.gameService.listMazes().subscribe((data) => {
      this.mazes.set(data);
    });
  }

  deleteMaze(maze : MazeSummaryDto | null) {
    if (maze != null) {
      this.gameService.deleteTemplate(maze.id).subscribe();

      this.mazes.set(this.mazes().filter((v) => v.id != maze.id));
      this.selectedMaze.set(null);
    }
    
  }
}