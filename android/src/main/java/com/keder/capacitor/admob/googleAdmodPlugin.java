package com.keder.capacitor.admob;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.OrientationEventListener;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatButton;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdOptions;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd;
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.json.JSONArray;

@CapacitorPlugin(name = "googleAdmod")
public class googleAdmodPlugin extends Plugin {
    LinearLayout bLinearLayout;
    AdLoader adLoader;
    LinearLayout linearLayout;
    RewardedAd mRewardedAd;
    InterstitialAd mInterstitialAd;
    RewardedInterstitialAd mRewardedInterstitialAd;
    AdView adView;
    int prevOrientation = 0;
    String bannerAdPosition = "bottom";
    Boolean bannerAdHidden = false;
    private googleAdmod implementation = new googleAdmod();

    @PluginMethod
    public void echo(PluginCall call) {
        String value = call.getString("value");

        JSObject ret = new JSObject();
        ret.put("value", implementation.echo(value));
        call.resolve(ret);
    }

    @SuppressLint("ResourceType")
    @Override
    public void load() {
        linearLayout = new LinearLayout(getContext());
        linearLayout.setId(254398);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        linearLayout.setOrientation(LinearLayout.VERTICAL);

        bLinearLayout = new LinearLayout(getContext());
        LinearLayout.LayoutParams bParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        );
        bLinearLayout.setOrientation(LinearLayout.HORIZONTAL);

        getActivity()
                .runOnUiThread(
                        new Runnable() {
                            @Override
                            public void run() {
                                MobileAds.initialize(getContext(), new OnInitializationCompleteListener() {
                                    @Override
                                    public void onInitializationComplete(InitializationStatus initializationStatus) {

                                    }
                                });
                                getActivity().addContentView(linearLayout, params);
                                getActivity().addContentView(bLinearLayout, bParams);
                            }
                        }
                );

//    checkOrientationChange();
    }

    @PluginMethod
    public void initNativeAds(PluginCall call) {
            String adId = null;
//            Boolean isTestAd = call.getBoolean("isTesting");
//            int adsCount = call.getInt("adsCount");
//
//            if (isTestAd) {
//                adId = "ca-app-pub-3940256099942544/2247696110";
//            } else {Ï
                adId = call.getString("idAdd");
//            }
//
//            if (adsCount == 0) {
//                adsCount = 1;
//            } else if (adsCount > 5) {
//                adsCount = 5;
//            }

            JSObject res = new JSObject();
            ArrayList<Map> adsArray = new ArrayList<>();

            adLoader =
                    new AdLoader.Builder(getContext(), adId)
                            .forNativeAd(
                                    new NativeAd.OnNativeAdLoadedListener() {
                                        @SuppressLint("ResourceType")
                                        @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
                                        @Override
                                        public void onNativeAdLoaded(NativeAd nativeAd) {
                                            //                           Toast.makeText(getContext(), "HEADLINE " + nativeAd.getAdvertiser(), Toast.LENGTH_SHORT).show();
                                            Map<String, String> map = new HashMap<String, String>();

                                            if (nativeAd.getHeadline() != null) {
                                                map.put("headline", nativeAd.getHeadline());
                                            }

                                            if (nativeAd.getBody() != null) {
                                                map.put("body", nativeAd.getBody());
                                            }

                                            if (nativeAd.getIcon() != null) {
                                                map.put("icon", nativeAd.getIcon().getUri().toString());
                                            }

                                            if (nativeAd.getAdvertiser() != null) {
                                                map.put("advertiser", nativeAd.getAdvertiser());
                                            }

                                            if (nativeAd.getImages() != null) {
                                                if (nativeAd.getImages().size() > 0) {
                                                    map.put("cover", nativeAd.getImages().get(0).getUri().toString());
                                                } else {
                                                    map.put("cover", "");
                                                }
                                            }

                                            if (nativeAd.getCallToAction() != null) {
                                                map.put("cta", nativeAd.getCallToAction());
                                            }

                                            LinearLayout.LayoutParams lparams = new LinearLayout.LayoutParams(
                                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                            );

                                            NativeAdView templateView = new NativeAdView(getContext());
                                            int id = gen();
                                            templateView.setId(id);
                                            templateView.setLayoutParams(lparams);

                                            LayoutInflater inflater = (LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                                            inflater.inflate(R.layout.small_template, templateView, true);

                                            AppCompatButton CTABtn = templateView.findViewById(R.id.cta);

                                            CTABtn.setText(nativeAd.getCallToAction());

                                            templateView.setCallToActionView(CTABtn);
                                            templateView.setNativeAd(nativeAd);

                                            templateView.setLayoutParams(new LinearLayout.LayoutParams(1, 1));

                                            new Handler(Looper.getMainLooper())
                                                    .postDelayed(
                                                            new Runnable() {
                                                                public void run() {
                                                                    templateView.setLayoutParams(
                                                                            new LinearLayout.LayoutParams(
                                                                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                                                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                                                            )
                                                                    );
                                                                    templateView.setVisibility(View.INVISIBLE);
                                                                }
                                                            },
                                                            2000
                                                    );

                                            if (linearLayout != null) {
                                                linearLayout.addView(templateView);
                                            } else {
                                                Log.e("AdMobPlugin", "linearLayout sigue siendo null.");
                                            }

                                            map.put("id", String.valueOf(id));
                                            map.put("adChoicesUrl", "https://adssettings.google.com/whythisad");

                                            adsArray.add(map);

                                            if (adLoader.isLoading()) {
                                            } else {
                                                JSONArray jsonArray = new JSONArray(adsArray);
                                                JSObject res = new JSObject();
                                                res.put("ads", jsonArray);
                                                Log.i("kevin", res.toString());
                                                call.resolve(res);
                                            }
                                        }
                                    }
                            )
                            .withAdListener(
                                    new AdListener() {
                                        @Override
                                        public void onAdFailedToLoad(LoadAdError adError) {
                                            call.reject("Ad failed to load " + adError.getMessage());
                                        }
                                    }
                            )
                            .withNativeAdOptions(
                                    new NativeAdOptions.Builder()
                                            .build()
                            )
                            .build();

            adLoader.loadAds(new AdRequest.Builder().build(), 5);

    }

    @PluginMethod
    public void recordClick(PluginCall call) {
        int id = Integer.valueOf(call.getString("adKey"));
        getActivity()
                .runOnUiThread(
                        new Runnable() {
                            @Override
                            public void run() {
                                int lId = getActivity().getResources().getIdentifier("254398", "id", getContext().getPackageName());
                                LinearLayout linearLayout = getActivity().findViewById(lId);
                                NativeAdView nativeAdView = linearLayout.findViewById(id);

                                AppCompatButton CTABtn = nativeAdView.findViewById(R.id.cta);

                                CTABtn.performClick();
                            }
                        }
                );
    }

    public int gen() {
        Random r = new Random(System.currentTimeMillis());
        return ((1 + r.nextInt(2)) * 10000 + r.nextInt(10000));
    }
}
