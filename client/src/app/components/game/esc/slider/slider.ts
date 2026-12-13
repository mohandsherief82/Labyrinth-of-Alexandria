import { Component, computed, ElementRef, input, model, output, viewChild } from "@angular/core";

@Component({
    imports: [],
    selector: "app-slider",
    styleUrl: "./slider.css",
    templateUrl: "./slider.html",
})
export class Slider {
    min = input<number>(0);
    max = input<number>(10);
    step = input<number>(1);
    value = model<number>(50);

    moving = model<boolean>();

    private readonly track = viewChild.required<ElementRef<HTMLElement>>("track");
    private isDragging = false;

    percentage = computed(() => {
        const min = this.min();
        const max = this.max();
        if (max <= min) return 0;
        const clamped = Math.min(max, Math.max(min, this.value()));
        return ((clamped - min) / (max - min)) * 100;
    });

    onPointerDown(event: PointerEvent): void {
        event.preventDefault();
        this.isDragging = true;
        this.track().nativeElement.setPointerCapture(event.pointerId);
        this.updateFromClientY(event.clientY);
        this.moving.set(false);
    }
    
    onPointerMove(event: PointerEvent): void {
        if (!this.isDragging) return;
        this.updateFromClientY(event.clientY);
        this.moving.set(true);
    }
    
    onPointerUp(event: PointerEvent): void {
        if (!this.isDragging) return;
        this.isDragging = false;
        this.track().nativeElement.releasePointerCapture(event.pointerId);
        this.moving.set(false);
    }

    private updateFromClientY(clientY: number): void {
        const rect = this.track().nativeElement.getBoundingClientRect();
        if (rect.height <= 0) return;

        const ratio = Math.min(1, Math.max(0, (rect.bottom - clientY) / rect.height));
        const raw = this.min() + ratio * (this.max() - this.min());
        const step = this.step();
        const stepped = step > 0 ? Math.round(raw / step) * step : raw;
        const clamped = Math.min(this.max(), Math.max(this.min(), stepped));

        this.value.set(Number(clamped.toFixed(4)));
    }
}
