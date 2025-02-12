import { WebPlugin } from '@capacitor/core';

import type { googleAdmodPlugin } from './definitions';

export class googleAdmodWeb extends WebPlugin implements googleAdmodPlugin {
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }
}
