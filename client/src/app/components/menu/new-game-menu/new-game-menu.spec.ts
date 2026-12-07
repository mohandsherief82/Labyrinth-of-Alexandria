import { ComponentFixture, TestBed } from "@angular/core/testing";
import { NewGameMenu } from "./new-game-menu";

describe("NewGameMenu", () => {
    let component: NewGameMenu;
    let fixture: ComponentFixture<NewGameMenu>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [NewGameMenu],
        }).compileComponents();

        fixture = TestBed.createComponent(NewGameMenu);
        component = fixture.componentInstance;
        await fixture.whenStable();
    });

    it("should create", () => {
        expect(component).toBeTruthy();
    });
});
