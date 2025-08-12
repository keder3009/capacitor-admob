declare module '@capacitor/core' {
  interface CapacitorCustomPlatform {
    googleAdmod: googleAdmodPlugin;
  }
}
export interface googleAdmodPlugin {
  echo(options: { value: string }): Promise<{ value: string }>;
  initNativeAds(options: { idAdd: string }): Promise<ResponseInitNativeAdss>;
  recordClick(options: { adKey: string }): Promise<void>;
}

export interface ResponseInitNativeAdss {
  adKey: string;
  body: string;
  callToAction: string;
  headline: string;
  imageUrl: string;
  store: string;
}
