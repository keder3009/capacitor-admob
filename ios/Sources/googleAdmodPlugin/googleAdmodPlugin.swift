import Foundation
import Capacitor
import GoogleMobileAds

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(googleAdmodPlugin)
public class googleAdmodPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "googleAdmodPlugin"
    public let jsName = "googleAdmod"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "echo", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "initNativeAds", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "recordClick", returnType: CAPPluginReturnPromise)
    ]
    
    private var nativeAdLoader: GADAdLoader?
    private var nativeAds: [GADNativeAd] = []
    private var nativeAdViews: [GADNativeAdView] = []
    private var adsToLoad = 5
    private var adsLoaded = 0
    private var callRef: CAPPluginCall?
    
    private let implementation = googleAdmod()
    
    @objc func echo(_ call: CAPPluginCall) {
        let value = call.getString("value") ?? ""
        call.resolve([
            "value": implementation.echo(value)
        ])
    }
    
    @objc func initNativeAds(_ call: CAPPluginCall) {
        // return call.reject("aun no desarrollado completamente falta funcionalidad de click en anuncio")
        guard let adUnitID = call.getString("idAdd") else {
            call.reject("Ad Unit ID is required")
            return
        }
        
        print("initNativeAds llamado con ID: \(adUnitID)")
        
        self.callRef = call // Guardamos la referencia de la llamada para devolver el resultado al frontend
        self.nativeAds.removeAll()
        self.adsLoaded = 0
        
        nativeAdLoader = GADAdLoader(
            adUnitID: adUnitID,
            rootViewController: bridge?.viewController,
            adTypes: [.native],
            options: [GADNativeAdMediaAdLoaderOptions()]
        )
        
        nativeAdLoader?.delegate = self
        loadNextAd()
    }
    
    @objc func recordClick(_ call: CAPPluginCall) {
        guard let index = call.getInt("adKey"), index < nativeAds.count else {
            call.reject("Invalid ad index")
            return
        }

        let ad = nativeAds[index]
        let nativeAdView = nativeAdViews[index]
        
        DispatchQueue.main.async {
            print("🔹 Intentando registrar el clic en el anuncio")
            
            // 1. Registrar el clic en el anuncio
            ad.delegate?.nativeAdDidRecordClick?(ad)
            
            // 2. Simular el clic en el botón de CTA
            if let callToActionButton = nativeAdView.callToActionView as? UIButton {
                print("🔹 Simulando clic en el botón de CTA")
                
                // Simular el clic en el botón de CTA
                callToActionButton.sendActions(for: .touchUpInside)
            } else {
                print("🔴 No se encontró el botón de CTA en la vista del anuncio")
            }
        }

        call.resolve(["status": "click recorded and ad opened"])
    }
}

extension googleAdmodPlugin: GADNativeAdLoaderDelegate, GADNativeAdDelegate {
    public func adLoader(_ adLoader: GADAdLoader, didFailToReceiveAdWithError error: Error) {
        print("Error al recibir anuncio: \(error.localizedDescription)")
        notifyListeners("onNativeAdFailed", data: ["error": error.localizedDescription])
    }
    
    public func adLoader(_ adLoader: GADAdLoader, didReceive nativeAd: GADNativeAd) {
        adsLoaded += 1
        nativeAds.append(nativeAd)
        nativeAd.delegate = self
        print("Anuncio \(adsLoaded) recibido. Total esperados: \(adsToLoad)")

        if adsLoaded < adsToLoad {
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) { // Agrega un pequeño delay entre cargas
                self.loadNextAd()
            }
        } else {
            print("Todos los anuncios cargados. Enviando datos al frontend.")
            var adArray: [[String: Any]] = []
            
            for index in 0..<nativeAds.count {
                let ad = nativeAds[index]
                var adData: [String: Any] = [
                    "id": index,
                    "headline": ad.headline ?? ""
                ]
                
                if let body = ad.body {
                    adData["body"] = body
                }
                if let icon = ad.icon?.imageURL?.absoluteString {
                    adData["icon"] = icon
                }
                if let advertiser = ad.advertiser {
                    adData["advertiser"] = advertiser
                }
                if let callToAction = ad.callToAction {
                    adData["cta"] = callToAction
                }
                if let images = nativeAd.images, !images.isEmpty {
                    adData["cover"] = images[0].imageURL?.absoluteString ?? ""
                } else if let mainImage = nativeAd.mediaContent.mainImage {
                    adData["cover"] = mainImage.accessibilityIdentifier ?? ""
                } else {
                    adData["cover"] = ""
                }
                
                let nativeAdView = GADNativeAdView()
                let callToActionButton = UIButton(type: .system)
                callToActionButton.setTitle(ad.callToAction, for: .normal)
                callToActionButton.isUserInteractionEnabled = true
                callToActionButton.isHidden = true

                callToActionButton.translatesAutoresizingMaskIntoConstraints = false
                nativeAdView.addSubview(callToActionButton)

                nativeAdView.isUserInteractionEnabled = true
                callToActionButton.isUserInteractionEnabled = true

                nativeAdView.callToActionView = callToActionButton

                callToActionButton.translatesAutoresizingMaskIntoConstraints = false

                nativeAdView.addSubview(callToActionButton)

                NSLayoutConstraint.activate([
                    callToActionButton.centerXAnchor.constraint(equalTo: nativeAdView.centerXAnchor),
                    callToActionButton.bottomAnchor.constraint(equalTo: nativeAdView.bottomAnchor, constant: -10),
                    callToActionButton.widthAnchor.constraint(equalToConstant: 100),
                    callToActionButton.heightAnchor.constraint(equalToConstant: 40)
                ])
                nativeAdView.frame = CGRect(x: 0, y: 0, width: 300, height: 250)

                nativeAdView.callToActionView = callToActionButton
                nativeAdView.nativeAd = ad

                let clickableAssetViews: [GADNativeAssetIdentifier: UIView] = [
                    .callToActionAsset: UIButton()
                ]
                let nonclickableAssetViews: [GADNativeAssetIdentifier: UIView] = [:]

                ad.register(nativeAdView, clickableAssetViews: clickableAssetViews, nonclickableAssetViews: nonclickableAssetViews)

                nativeAdViews.append(nativeAdView)

                DispatchQueue.main.async {
                    // self.bridge?.viewController?.view.addSubview(nativeAdView)
                }
                
                adArray.append(adData)
            }
            
            callRef?.resolve(["ads": adArray])
            callRef = nil
        }
    }
    
    private func loadNextAd() {
        if adsLoaded < adsToLoad {
            print("Cargando anuncio \(adsLoaded + 1)/\(adsToLoad)")
            nativeAdLoader?.load(GADRequest())
        }
    }
    
}
