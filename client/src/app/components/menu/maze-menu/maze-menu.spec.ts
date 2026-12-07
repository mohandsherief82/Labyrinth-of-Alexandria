import { ComponentFixture, TestBed } from "@angular/core/testing";
import { MazeMenu } from "./maze-menu";

describe("MazeMenu", () => {
    let component: MazeMenu;
    let fixture: ComponentFixture<MazeMenu>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [MazeMenu],
        }).compileComponents();

        fixture = TestBed.createComponent(MazeMenu);
        component = fixture.componentInstance;
        await fixture.whenStable();
    });

    it("should create", () => {
        expect(component).toBeTruthy();
    });
});
