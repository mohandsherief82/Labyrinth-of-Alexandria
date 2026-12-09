// services/asset-preloader.service.ts
import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AssetPreloaderService {

  // caching the images in img elements to stop them from reloading when routing
  private readonly cache: HTMLImageElement[] = [];

  preload(urls: string[]): void {
    for (const url of urls) {
      const img = new Image();
      img.src = url;
      this.cache.push(img);
    }
  }
}