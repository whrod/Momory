package com.jykc.photoflow;
import android.app.Activity;
import android.widget.LinearLayout;
// Offline APK intentionally contains no ad SDK or fake ad.
final class ProgressAds {
 static String description(Activity a){return "오프라인 빌드 · 광고 미포함";}
 static void configure(Activity a){new android.app.AlertDialog.Builder(a).setTitle("광고 설정").setMessage("이 APK에는 광고 SDK가 포함되지 않았습니다. 광고 탑재 빌드는 별도 Gradle 프로젝트에서 제작합니다.").setPositiveButton("확인",null).show();}
 static void show(Activity a,LinearLayout root){}
 static void clear(){}
 static void pause(){}
 static void resume(){}
}
