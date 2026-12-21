package com.htmltoapk.htmltoapk;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import android.content.pm.ActivityInfo;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.os.Environment;
import android.os.Message;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Base64;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.widget.VideoView;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {
    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private static final int FILE_CHOOSER_REQ = 1001;
    private static final String ALLOWED_HOST = "";

    // Lapis 1: Daftar 100+ domain jaringan iklan, tracker & pop-under
    private static final Set<String> AD_HOSTS = new HashSet<String>(Arrays.asList(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com", "adservice.google.com",
        "pagead2.googlesyndication.com", "adnxs.com", "adsafeprotected.com", "advertising.com",
        "adsterra.com", "highperformanceformat.com", "effectivegatecpm.com", "profitablecpmrate.com",
        "popads.net", "popcash.net", "propellerads.com", "monetag.com", "exoclick.com",
        "juicyads.com", "trafficjunky.net", "outbrain.com", "taboola.com", "mgid.com",
        "revcontent.com", "criteo.com", "pubmatic.com", "rubiconproject.com", "openx.net",
        "casalemedia.com", "smartadserver.com", "yieldmo.com", "unityads.unity3d.com",
        "applovin.com", "vungle.com", "adcolony.com", "inmobi.com", "onclickalgo.com",
        "alwingulla.com", "tsyndicate.com", "acscdn.com", "a-ads.com", "coinzilla.com",
        "mc.yandex.ru", "adform.net", "ads.yahoo.com", "amazon-adsystem.com", "bidswitch.net",
        "sharethrough.com", "33across.com", "undertone.com", "spotxchange.com", "media.net",
        "teads.tv", "zedo.com", "histats.com", "whos.amung.us", "adroll.com", "quantserve.com",
        "scorecardresearch.com", "omtrdc.net", "2mdn.net", "moatads.com", "admob.com",
        "adskeeper.com", "admaven.com", "ad-maven.com", "hilltopads.net", "onclkds.com",
        "clkmon.com", "realsrv.com", "galaksion.com", "evadav.com", "richpush.co",
        "trafficstars.com", "exosrv.com", "bidvertiser.com", "clickadu.com", "adcash.com",
        "shorte.st", "adf.ly", "ouo.io", "linkvertise.com", "shopee.co.id", "tokopedia.com",
        "lazada.co.id", "tiktokv.com", "google-analytics.com", "googletagmanager.com", "clarity.ms",
        "pushwoosh.com", "onesignal.com", "adsco.re", "betteradsystem.com", "cpmstar.com",
        "superads.cn", "adgebra.co.in", "adpushup.com", "ezoic.net", "mediavine.com"
    ));

    // Lapis 2: Filter host & pola URL skrip iklan
    private boolean isAdUrl(String rawUrl) {
        if (rawUrl == null) return false;
        String lower = rawUrl.toLowerCase();
        if (lower.startsWith("data:") || lower.startsWith("blob:") || lower.startsWith("file:")) return false;
        try {
            Uri u = Uri.parse(lower);
            String host = u.getHost();
            if (host != null) {
                for (String adHost : AD_HOSTS) {
                    if (host.equals(adHost) || host.endsWith("." + adHost)) {
                        return true;
                    }
                }
                if (host.startsWith("ads.") || host.startsWith("ad.") || host.startsWith("pop.")
                    || host.contains("adserver") || host.contains("popunder") || host.contains("adservice")) {
                    return true;
                }
            }
        } catch (Exception ignored) {}
        return lower.contains("/pagead/") || lower.contains("/adserver") || lower.contains("/popunder")
            || lower.contains("bannerad") || lower.contains("ads.js") || lower.contains("pop.js")
            || lower.contains("adsbygoogle") || lower.contains("adunit") || lower.contains("prebid")
            || lower.contains("vast.xml") || lower.contains("clicktrack") || lower.contains("monetag")
            || lower.contains("adsterra") || lower.contains("popads");
    }

    private String getAdBlockScript() {
        return "(function(){" +
            // Lapis 5 & 9: Kunci window.open & klik link eksternal palsu
            "  window.open = function(){ return null; };" +
            "  if(!window.__dikaAnchorPatched){" +
            "    window.__dikaAnchorPatched = true;" +
            "    var origClick = HTMLAnchorElement.prototype.click;" +
            "    HTMLAnchorElement.prototype.click = function(){" +
            "      try { if(this.target === '_blank' || (this.href && this.href.indexOf('http') === 0 && this.hostname !== location.hostname)) return; } catch(e){}" +
            "      return origClick.apply(this, arguments);" +
            "    };" +
            "  }" +
            // Lapis 8: CSS penghilang banner & iframe iklan
            "  var injectCss = function(){" +
            "    if(!document.getElementById('dika-adblock-css')){" +
            "      var st = document.createElement('style');" +
            "      st.id = 'dika-adblock-css';" +
            "      st.textContent = 'ins.adsbygoogle, [id*=google_ads], [class*=adsbox], [class*=ad-banner], [id*=ad_container], [id*=ad-banner], [class*=sponsored], [class*=popup-ad], iframe[src*=doubleclick], iframe[src*=googlesyndication], iframe[src*=adsterra], iframe[src*=popads], iframe[src*=monetag], iframe[src*=exoclick], iframe[src*=ad] { display:none !important; visibility:hidden !important; height:0 !important; width:0 !important; pointer-events:none !important; }';" +
            "      (document.head || document.documentElement).appendChild(st);" +
            "    }" +
            "  };" +
            // Lapis 6 & 7: Penyapu modal palsu ('Download is ready', 'Tap to proceed', dll) & overlay clickjacking
            "  var badPhrases = ['download is ready', 'tap to proceed', 'click to continue', 'your download is ready', 'disable adblock', 'adblock detected'];" +
            "  var sweep = function(){" +
            "    injectCss();" +
            "    document.querySelectorAll('a[target=_blank]').forEach(function(a){ a.removeAttribute('target'); });" +
            "    document.querySelectorAll('ins, [id*=google_ads], [class*=adsbox], [class*=ad-banner]').forEach(function(el){ el.remove(); });" +
            "    var nodes = document.querySelectorAll('div, section, aside, dialog');" +
            "    for(var i = 0; i < nodes.length; i++){" +
            "      var el = nodes[i];" +
            "      if(!el || !el.parentNode || el === document.body || el === document.documentElement) continue;" +
            "      if(el.querySelector('canvas')) continue;" +
            "      var txt = (el.innerText || '').toLowerCase();" +
            "      var matched = false;" +
            "      for(var p = 0; p < badPhrases.length; p++){" +
            "        if(txt.indexOf(badPhrases[p]) !== -1){ matched = true; break; }" +
            "      }" +
            "      if(matched && txt.length < 280){" +
            "        var target = el;" +
            "        while(target.parentNode && target.parentNode !== document.body && !target.parentNode.querySelector('canvas')){" +
            "          var cs = window.getComputedStyle(target.parentNode);" +
            "          if(cs.position === 'fixed' || cs.position === 'absolute'){ target = target.parentNode; break; }" +
            "          if((target.parentNode.innerText || '').length > 350) break;" +
            "          target = target.parentNode;" +
            "        }" +
            "        target.remove();" +
            "        continue;" +
            "      }" +
            "      var st = window.getComputedStyle(el);" +
            "      var zi = parseInt(st.zIndex, 10) || 0;" +
            "      if((st.position === 'fixed' || st.position === 'absolute') && zi >= 9999 && parseFloat(st.opacity) < 0.15 && !el.querySelector('button, input, canvas')){" +
            "        el.remove();" +
            "      }" +
            "    }" +
            "  };" +
            "  sweep();" +
            "  if(!window.__dikaSweep){" +
            "    window.__dikaSweep = setInterval(sweep, 400);" +
            "    try {" +
            "      new MutationObserver(sweep).observe(document.documentElement, { childList: true, subtree: true });" +
            "    } catch(e){}" +
            "  }" +
            "})();";
    }

    private void enableFullscreen() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
    }

    private void hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController ctrl = getWindow().getInsetsController();
            if (ctrl != null) {
                ctrl.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                ctrl.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
            );
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUI();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enableFullscreen();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        root.setFitsSystemWindows(false);

        webView = new WebView(this);
        webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDatabaseEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        // Strip '; wv' agar halaman otorisasi Google/GitHub berjalan normal di dalam APK
        try {
            String ua = settings.getUserAgentString();
            if (ua != null) {
                ua = ua.replace("; wv", "").replaceAll("Version/[0-9.]+ ", "");
                settings.setUserAgentString(ua);
            }
        } catch (Exception ignored) {}
        // Izinkan pop-up khusus halaman otorisasi (popup iklan tetap diblokir di onCreateWindow)
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidDownloader");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                if (request != null && request.getUrl() != null && isAdUrl(request.getUrl().toString())) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                }
                return super.shouldInterceptRequest(view, request);
            }

            private boolean isAuthUrl(String u) {
                if (u == null) return false;
                String lu = u.toLowerCase();
                return lu.contains("accounts.google.") || lu.contains("oauth2.google") ||
                       lu.contains("apis.google.") || lu.contains("ssl.gstatic.com") ||
                       lu.contains("github.com/login") || lu.contains("github.com/session") ||
                       lu.contains("github.com/oauth") || lu.contains("login.microsoftonline.") ||
                       lu.contains("appleid.apple.com") || lu.contains("auth0.com") ||
                       lu.contains("clerk.") || lu.contains("firebaseapp.com") ||
                       lu.contains("supabase.co/auth") || lu.contains("/oauth") ||
                       lu.contains("/authorize") || lu.contains("/auth/");
            }

            // Lapis 3: Blokir domain iklan tapi izinkan penuh halaman otorisasi (Google/GitHub OAuth)
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url == null) return false;
                if (isAuthUrl(url)) {
                    // Buka Google OAuth di browser sistem bila dibutuhkan agar tidak ditolak kebijakan Google
                    if (url.toLowerCase().contains("accounts.google.com/o/oauth2") || url.toLowerCase().contains("accounts.google.com/signin/oauth")) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                            return true;
                        } catch (Exception ignored) {}
                    }
                    return false;
                }
                if (isAdUrl(url)) return true;
                if (url.startsWith("dana://") || url.startsWith("whatsapp://") || url.startsWith("https://wa.me/") || url.startsWith("https://link.dana.id/")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                        return true;
                    } catch (Exception ignored) {}
                }
                if (ALLOWED_HOST != null && !ALLOWED_HOST.isEmpty() && url.startsWith("http")) {
                    try {
                        String host = Uri.parse(url).getHost();
                        if (host != null && !host.toLowerCase().equals(ALLOWED_HOST) && !host.toLowerCase().endsWith("." + ALLOWED_HOST)) {
                            return true;
                        }
                    } catch (Exception ignored) {}
                }
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                view.evaluateJavascript(getAdBlockScript(), null);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.evaluateJavascript(getAdBlockScript(), null);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                if (resultMsg == null) return false;
                final WebView tempWebView = new WebView(view.getContext());
                tempWebView.getSettings().setJavaScriptEnabled(true);
                tempWebView.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, String url) {
                        if (url == null) return true;
                        String lu = url.toLowerCase();
                        boolean isAuth = lu.contains("accounts.google.") || lu.contains("github.com/login") ||
                                         lu.contains("github.com/oauth") || lu.contains("/oauth") ||
                                         lu.contains("/authorize") || lu.contains("auth0.com") ||
                                         lu.contains("clerk.") || lu.contains("supabase.co/auth");
                        if (isAuth) {
                            try {
                                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                            } catch (Exception ignored) {
                                webView.loadUrl(url);
                            }
                        } else if (!isAdUrl(url)) {
                            webView.loadUrl(url);
                        }
                        try { tempWebView.destroy(); } catch (Exception ignored) {}
                        return true;
                    }
                });
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(tempWebView);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                result.cancel();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                result.cancel();
                return true;
            }

            @Override
            public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
                result.cancel();
                return true;
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams fileChooserParams) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                try {
                    Intent intent = fileChooserParams.createIntent();
                    startActivityForResult(intent, FILE_CHOOSER_REQ);
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
                return true;
            }
        });

        root.addView(webView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        webView.setVisibility(View.INVISIBLE);
        

        final Runnable[] afterSplash = new Runnable[1];
        final Runnable[] enterApp = new Runnable[1];

        
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
            }
        });
        final AdView adView = new AdView(this);
        adView.setAdSize(AdSize.BANNER);
        adView.setAdUnitId("ca-app-pub-3940256099942544/6300978111");
        adView.setVisibility(View.GONE);
        FrameLayout.LayoutParams adLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        adLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        root.addView(adView, adLp);
        final InterstitialAd[] interAd = new InterstitialAd[1];
        
        InterstitialAd.load(this, "ca-app-pub-3940256099942544/1033173712", new AdRequest.Builder().build(), new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(InterstitialAd ad) {
                interAd[0] = ad;
            }
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                interAd[0] = null;
            }
        });
        
        final boolean[] adsEntered = new boolean[1];
        enterApp[0] = new Runnable() {
            @Override
            public void run() {
                if (adsEntered[0]) return;
                adsEntered[0] = true;
                webView.setVisibility(View.VISIBLE);
                if (webView.getUrl() == null || webView.getUrl().isEmpty()) {
                    webView.loadUrl("file:///android_asset/www/index.html");
                }
                FrameLayout.LayoutParams wlp = (FrameLayout.LayoutParams) webView.getLayoutParams();
                wlp.bottomMargin = (int) (50 * getResources().getDisplayMetrics().density);
                webView.setLayoutParams(wlp);
                adView.setVisibility(View.VISIBLE);
                adView.loadAd(new AdRequest.Builder().build());
                
                webView.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (interAd[0] != null) {
                            interAd[0].show(MainActivity.this);
                            interAd[0] = null;
                        }
                    }
                }, 2500);
                
            }
        };
        

        
        final int[] vidDims = new int[]{0, 0};
        final VideoView videoView = new VideoView(this) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int w = getDefaultSize(0, widthMeasureSpec);
                int h = getDefaultSize(0, heightMeasureSpec);
                if (vidDims[0] > 0 && vidDims[1] > 0 && w > 0 && h > 0) {
                    float videoRatio = (float) vidDims[0] / (float) vidDims[1];
                    float screenRatio = (float) w / (float) h;
                    if (videoRatio > screenRatio) {
                        h = Math.round(w / videoRatio);
                    } else {
                        w = Math.round(h * videoRatio);
                    }
                }
                setMeasuredDimension(w, h);
            }
        };
        videoView.setBackgroundColor(Color.BLACK);
        FrameLayout.LayoutParams vlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        vlp.gravity = android.view.Gravity.CENTER;
        root.addView(videoView, vlp);
        final boolean[] splashDone = new boolean[1];
        final Runnable endSplash = new Runnable() {
            @Override
            public void run() {
                if (splashDone[0]) return;
                splashDone[0] = true;
                videoView.stopPlayback();
                videoView.setVisibility(View.GONE);
                Runnable next = afterSplash[0];
                if (next != null) {
                    next.run();
                } else if (enterApp[0] != null) {
                    enterApp[0].run();
                }
                hideSystemUI();
            }
        };
        videoView.setMediaController(null);
        videoView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return true;
            }
        });
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.intro_video);
        videoView.setVideoURI(videoUri);
        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                vidDims[0] = mp.getVideoWidth();
                vidDims[1] = mp.getVideoHeight();
                videoView.requestLayout();
                mp.setVolume(1.0f, 1.0f);
                videoView.start();
            }
        });
        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                endSplash.run();
            }
        });
        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                endSplash.run();
                return true;
            }
        });
        

        
        // Fullscreen Kunci APK (Vertikal / Horizontal / Sensor Otomatis)
        final String requiredLockPass = "1111111";
        final String lockOrient = "portrait";
        final int origOrientation = getRequestedOrientation();
        final Runnable applyLockOrient = new Runnable() {
            @Override
            public void run() {
                if ("landscape".equals(lockOrient)) {
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                } else if ("portrait".equals(lockOrient)) {
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                } else {
                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                }
            }
        };
        

        final FrameLayout lockOverlay = new FrameLayout(this);
        lockOverlay.setBackgroundColor(Color.parseColor("#040C1C"));
        lockOverlay.setClickable(true);
        lockOverlay.setFocusable(true);
        lockOverlay.setVisibility(View.GONE);

        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int padPx = (int) (24 * getResources().getDisplayMetrics().density);
        card.setPadding(padPx, padPx, padPx, padPx);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#18253E"));
        cardBg.setCornerRadius(24 * getResources().getDisplayMetrics().density);
        cardBg.setStroke((int) (1.5f * getResources().getDisplayMetrics().density), Color.parseColor("#5538BDF8"));
        card.setBackground(cardBg);

        // Baris atas: Kiri Foto Ikon APK | Kanan Nama APK
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView iconView = new ImageView(this);
        iconView.setImageResource(R.mipmap.ic_launcher);
        int iconSize = (int) (56 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconLp.rightMargin = (int) (14 * getResources().getDisplayMetrics().density);
        iconView.setLayoutParams(iconLp);
        topRow.addView(iconView);

        TextView appTitle = new TextView(this);
        appTitle.setText(getString(R.string.app_name));
        appTitle.setTextColor(Color.WHITE);
        appTitle.setTextSize(20);
        appTitle.setTypeface(null, Typeface.BOLD);
        topRow.addView(appTitle);
        card.addView(topRow);

        // Input Kata Sandi 7 Digit
        final EditText passInput = new EditText(this);
        passInput.setHint("Kata sandi 7 digit");
        passInput.setHintTextColor(Color.parseColor("#94A3B8"));
        passInput.setTextColor(Color.WHITE);
        passInput.setGravity(Gravity.CENTER);
        passInput.setSingleLine(true);
        passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passInput.setFilters(new InputFilter[]{ new InputFilter.LengthFilter(7) });
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(Color.parseColor("#0B1325"));
        inBg.setCornerRadius(14 * getResources().getDisplayMetrics().density);
        inBg.setStroke((int) getResources().getDisplayMetrics().density, Color.parseColor("#38BDF8"));
        passInput.setBackground(inBg);
        int inPad = (int) (14 * getResources().getDisplayMetrics().density);
        passInput.setPadding(inPad, inPad, inPad, inPad);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inLp.topMargin = (int) (18 * getResources().getDisplayMetrics().density);
        passInput.setLayoutParams(inLp);
        card.addView(passInput);

        final TextView timerMsg = new TextView(this);
        timerMsg.setTextColor(Color.parseColor("#FCA5A5"));
        timerMsg.setTextSize(12);
        timerMsg.setGravity(Gravity.CENTER);
        timerMsg.setVisibility(View.GONE);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.topMargin = (int) (10 * getResources().getDisplayMetrics().density);
        timerMsg.setLayoutParams(msgLp);
        card.addView(timerMsg);

        Button unlockBtn = new Button(this);
        unlockBtn.setText("MASUK");
        unlockBtn.setTextColor(Color.parseColor("#030916"));
        unlockBtn.setTypeface(null, Typeface.BOLD);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(Color.parseColor("#38BDF8"));
        btnBg.setCornerRadius(14 * getResources().getDisplayMetrics().density);
        unlockBtn.setBackground(btnBg);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = (int) (14 * getResources().getDisplayMetrics().density);
        unlockBtn.setLayoutParams(btnLp);
        card.addView(unlockBtn);

        int cardW = "landscape".equals(lockOrient)
            ? (int) (getResources().getDisplayMetrics().widthPixels * 0.72f)
            : (int) (getResources().getDisplayMetrics().widthPixels * 0.86f);
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.CENTER;
        lockOverlay.addView(card, cardLp);
        root.addView(lockOverlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        
        afterSplash[0] = new Runnable() {
            @Override
            public void run() {
                applyLockOrient.run();
                lockOverlay.setVisibility(View.VISIBLE);
                Runnable resize = new Runnable() {
                    @Override
                    public void run() {
                        int sw = getResources().getDisplayMetrics().widthPixels;
                        FrameLayout.LayoutParams clp = (FrameLayout.LayoutParams) card.getLayoutParams();
                        clp.width = (int) (sw * ("landscape".equals(lockOrient) ? 0.72f : 0.86f));
                        card.setLayoutParams(clp);
                    }
                };
                lockOverlay.post(resize);
                lockOverlay.postDelayed(resize, 400);
            }
        };
        

        final CountDownTimer[] exitTimer = new CountDownTimer[1];
        unlockBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String entered = passInput.getText() == null ? "" : passInput.getText().toString();
                if (requiredLockPass.equals(entered)) {
                    if (exitTimer[0] != null) exitTimer[0].cancel();
                    lockOverlay.setVisibility(View.GONE);
                    setRequestedOrientation(origOrientation);
                    hideSystemUI();
                    if (enterApp[0] != null) enterApp[0].run();
                } else {
                    timerMsg.setVisibility(View.VISIBLE);
                    if (exitTimer[0] == null) {
                        exitTimer[0] = new CountDownTimer(20000, 1000) {
                            @Override
                            public void onTick(long ms) {
                                timerMsg.setText("Kata sandi salah! Keluar paksa dalam " + (ms / 1000) + " dtk");
                            }
                            @Override
                            public void onFinish() {
                                finishAffinity();
                                System.exit(0);
                            }
                        }.start();
                    }
                }
            }
        });
        

        setContentView(root);
        hideSystemUI();
        
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQ && filePathCallback != null) {
            Uri[] results = null;
            if (resultCode == Activity.RESULT_OK && data != null) {
                String dataString = data.getDataString();
                if (dataString != null) {
                    results = new Uri[]{ Uri.parse(dataString) };
                }
            }
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void saveFile(final String base64Data, final String fileName, final String mimeType) {
            try {
                byte[] bytes = Base64.decode(base64Data, Base64.DEFAULT);
                Uri savedUri = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                    values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
                    values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    savedUri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                    if (savedUri != null) {
                        try (OutputStream out = getContentResolver().openOutputStream(savedUri)) {
                            out.write(bytes);
                        }
                    }
                } else {
                    File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                    if (!dir.exists()) dir.mkdirs();
                    File file = new File(dir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(bytes);
                    }
                    StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
                    savedUri = Uri.fromFile(file);
                }

                final Uri apkUri = savedUri;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (fileName != null && fileName.toLowerCase().endsWith(".apk") && apkUri != null) {
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !getPackageManager().canRequestPackageInstalls()) {
                                    Toast.makeText(MainActivity.this, "Izinkan pemasangan APK dari sumber ini, lalu ulangi Unduh.", Toast.LENGTH_LONG).show();
                                    Intent permIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()));
                                    permIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(permIntent);
                                    return;
                                }
                                Intent installIntent = new Intent(Intent.ACTION_VIEW);
                                installIntent.setDataAndType(apkUri, "application/vnd.android.package-archive");
                                installIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(installIntent);
                                return;
                            } catch (Exception installEx) {
                                Toast.makeText(MainActivity.this, "APK diunduh ke Download: " + fileName, Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "Berhasil mengunduh: " + fileName, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            } catch (final Exception e) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MainActivity.this, "Gagal menyimpan: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
