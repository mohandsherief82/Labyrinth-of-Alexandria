import { Component, computed, effect, input, signal } from "@angular/core";
import { GameStateDto, PositionDto, tile } from "../../../models/game-models";

@Component({
    imports: [],
    selector: "app-maze",
    styleUrl: "./maze.css",
    templateUrl: "./maze.html",
})
export class Maze {
    fogRadius = input.required<number>();  
    zoomLevel = input.required<number>();
    state = input.required<GameStateDto | null>();

    private prevHeroPos: PositionDto | null = null;
    isSliding = signal(false);
    mazeOpacity = signal(1);
    mazeTransform = signal('translate(0, 0)');

    tiles = computed<tile[][]>(() => {
        const result: tile[][] = [];
        let state = this.state();
        if (!state) return [];
        const cells = state.cells;

        const sx =  state.heroPosition.x;
        const sy =  state.heroPosition.y;
        
        const height =  state.height;
        const width =  state.width;

        const extra = this.fogRadius()+1

        for (let dy = -extra; dy <= extra; dy++) {
            let row : tile[] = [];

            for (let dx = -extra; dx <= extra; dx++) {
                let x = sx + dx;
                let y = sy + dy;
                
                let entities = [];
                let type = '';

                if (x < 0 || x >= width || y < 0 || y >= height) {
                    type = "outside";
                } else {
                    
                    let cell = cells[y][x];
                    if (cell == "WALL") {
                        if (y+1 < height && !["WALL", "EXIT", "ENTRANCE"].includes(cells[y+1][x])) type = "wall_front";
                        else type = "wall_top"; 
                    } else if (cell == "ENTRANCE" || cell == "EXIT") {
                        const prefix = cell.toLowerCase();
                        let dir = "south"; 
    
                        if (y - 1 >= 0 && cells[y - 1][x] == "FLOOR") dir = "north";
                        else if (x - 1 >= 0 && cells[y][x - 1] == "FLOOR") dir = "west";
                        else if (x + 1 < width && cells[y][x + 1] == "FLOOR") dir = "east";
    
                        type = `${prefix}_${dir}`;
                    } else type = cell.toLowerCase();

                }

                if (state.enemyPositions.some(pos => pos.x === x && pos.y === y) ?? false) {
                    entities.push({type: "enemy", asset: state.level.toLowerCase(), moves: true});
                }

                if (state.gemPositions.some(pos => pos.x === x && pos.y === y) ?? false) {
                    entities.push({type: "gem", asset: "gem", moves: false});
                }

                const val = (x * 19 + y * 37 + width*height) % 97;
                const variant = type === 'outside'? '': `var-${val%4}`;
                
                let decor: string | undefined;

                if (val % 100 < 15) {
                    if (type === 'floor' && this.floorDecors.length > 0) {
                        decor = this.floorDecors[val % this.floorDecors.length];
                    } else if (type === 'wall_front' && this.wallDecors.length > 0) {
                        decor = this.wallDecors[val % this.wallDecors.length];
                    }
                }

                row.push({ type, entities, variant, decor});
            }
            result.push(row);
        }

        return result;
    });
        
    constructor() {
        effect(() => {
            const pos = this.state()?.heroPosition ?? null;
            if (pos && this.prevHeroPos) {
                const dx = pos.x - this.prevHeroPos.x;
                const dy = pos.y - this.prevHeroPos.y;
                if (dx !== 0 || dy !== 0) {
                    this.animateSlide(dx, dy);
                }
            }
            this.prevHeroPos = pos;
        });
    }

    private animateSlide(dx: number, dy: number) {
        this.isSliding.set(false);

        const isTeleport = Math.abs(dx) > 1 || Math.abs(dy) > 1;
        this.mazeOpacity.set(isTeleport ? 0 : 1);

        if (!isTeleport) this.mazeTransform.set(`translate(calc(${dx} * var(--zoom)), calc(${dy} * var(--zoom)))`);

        requestAnimationFrame(() => {
            this.isSliding.set(true);
            this.mazeTransform.set('translate(0, 0)');
            this.mazeOpacity.set(1);
        });
    }

    private readonly floorDecors: string[] = [
        'floor_bush',
        'floor_pebbles',
        'floor_bones',
        'floor_skull',
        'floor_pottery',
        'floor_sand',
        'floor_crack',
    ];

    private readonly wallDecors: string[] = [
        'wall_torch',
        'wall_vine',
        'wall_cracks',
        'wall_eye_carving',
        'wall_ankh_plaque',
        'wall_chain',
        'wall_cobweb',
        'wall_moss',
    ];
}
