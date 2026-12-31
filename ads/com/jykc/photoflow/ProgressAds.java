package com.jykc.photoflow;
import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.widget.LinearLayout;
import com.google.android.gms.ads.*;
import com.google.android.ump.*;
final class ProgressAds {
 private static AdView banner;
 private static int generation;
 private static boolean initialized;
 private static boolean consentReady;
 private static final String PREF="progress_ads";
 private static boolean enabled(Activity a){return a.getSharedPreferences(PREF,0).getBoolean("enabled",false);}
 static String description(Activity a){return enabled(a)?"켜짐 · 분석·이동 화면 하단":"꺼짐 · 광고 데이터 설정";}
 static void configure(Activity a){
  if(enabled(a)){
   new AlertDialog.Builder(a).setTitle("작업 중 광고").setItems(new String[]{"광고 끄기","광고 개인정보 옵션"},(d,w)->{
    if(w==0){a.getSharedPreferences(PREF,0).edit().putBoolean("enabled",false).apply();clear();}
    else {ConsentInformation info=UserMessagingPlatform.getConsentInformation(a);if(info.getPrivacyOptionsRequirementStatus()==ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED)UserMessagingPlatform.showPrivacyOptionsForm(a,err->{});else new AlertDialog.Builder(a).setMessage("현재 별도 개인정보 옵션이 요구되지 않습니다.").setPositiveButton("확인",null).show();}
   }).show();return;
  }
  new AlertDialog.Builder(a).setTitle("작업 중 광고 허용").setMessage("AI 분석 및 사진 이동 중 하단 배너를 표시합니다. Google 광고 SDK는 인터넷을 사용하고 기기·광고 관련 정보를 처리할 수 있습니다. 사진, 파일명, 촬영 위치는 광고 SDK로 전달하지 않습니다. 광고 없이도 모든 기능을 사용할 수 있습니다.").setNegativeButton("취소",null).setPositiveButton("허용",(d,w)->{
   a.getSharedPreferences(PREF,0).edit().putBoolean("enabled",true).apply();refreshConsent(a);
  }).show();
 }
 private static void refreshConsent(Activity a){
  ConsentInformation info=UserMessagingPlatform.getConsentInformation(a);
  info.requestConsentInfoUpdate(a,new ConsentRequestParameters.Builder().build(),()->{
   if(a.isFinishing())return;
   UserMessagingPlatform.loadAndShowConsentFormIfRequired(a,error->{consentReady=info.canRequestAds();});
  },error->{consentReady=info.canRequestAds();});
 }
 static void show(Activity a,LinearLayout root){
  if(!enabled(a))return;
  int token=++generation;
  ConsentInformation info=UserMessagingPlatform.getConsentInformation(a);
  if(!consentReady){
   // Do not display a consent form over a running photo operation.
   info.requestConsentInfoUpdate(a,new ConsentRequestParameters.Builder().build(),()->{
    consentReady=info.canRequestAds(); if(consentReady)load(a,root,token);
   },error->{consentReady=info.canRequestAds();if(consentReady)load(a,root,token);});
  }else if(info.canRequestAds())load(a,root,token);
 }
 private static void load(Activity a,LinearLayout root,int token){
  if(token!=generation||a.isFinishing()||!enabled(a))return;
  if(!initialized){initialized=true;MobileAds.initialize(a,ignored->{});}
  root.post(()->{if(token!=generation||!root.isAttachedToWindow()||!enabled(a))return;
   int width=(int)((root.getWidth()-root.getPaddingLeft()-root.getPaddingRight())/a.getResources().getDisplayMetrics().density);
   if(width<200)return;
   AdView ad=new AdView(a);banner=ad;ad.setAdUnitId(BuildConfig.AD_BANNER_ID);ad.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(a,width));
   ad.setVisibility(View.GONE);ad.setAdListener(new AdListener(){@Override public void onAdLoaded(){if(banner==ad)ad.setVisibility(View.VISIBLE);}@Override public void onAdFailedToLoad(LoadAdError e){if(banner==ad)ad.setVisibility(View.GONE);}});
   root.addView(ad,new LinearLayout.LayoutParams(-1,-2));ad.loadAd(new AdRequest.Builder().build());
  });
 }
 static void clear(){generation++;if(banner!=null){banner.destroy();banner=null;}}
 static void pause(){if(banner!=null)banner.pause();}
 static void resume(){if(banner!=null)banner.resume();}
}
