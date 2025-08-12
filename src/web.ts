import { WebPlugin } from '@capacitor/core';

import type { googleAdmodPlugin, ResponseInitNativeAdss } from './definitions';

export class googleAdmodWeb extends WebPlugin implements googleAdmodPlugin {
  recordClick(options: { adKey: string; }): Promise<void> {
    console.log('initNativeAds', options);
    throw new Error('Method not implemented.');
  }
  initNativeAds(options: { idAdd: string; }): Promise<ResponseInitNativeAdss> {
    console.log('initNativeAds', options);
    throw new Error('Method not implemented.');
  }
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }
  
}
