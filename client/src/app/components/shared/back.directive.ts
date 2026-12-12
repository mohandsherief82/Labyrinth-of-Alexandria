import { Directive, HostListener, input, inject } from '@angular/core';
import { Location } from '@angular/common';
import { Router } from '@angular/router';

@Directive({
  selector: '[appBack]',
})
export class BackDirective {
  private location = inject(Location);
  private router = inject(Router);

  appBack = input<string>('/');

  @HostListener('click', ['$event'])
  onClick(event: Event): void {
    event.preventDefault();

    const state = this.location.getState() as { navigationId?: number } | null;

    if ((state?.navigationId ?? 0) > 1) {
      this.location.back();
    } else {
      this.router.navigateByUrl(this.appBack() || '/');
    }
  }
}