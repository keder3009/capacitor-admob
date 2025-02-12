import { registerPlugin } from '@capacitor/core';

import type { googleAdmodPlugin } from './definitions';

const googleAdmod = registerPlugin<googleAdmodPlugin>('googleAdmod', {
  web: () => import('./web').then((m) => new m.googleAdmodWeb()),
});

export * from './definitions';
export { googleAdmod };
