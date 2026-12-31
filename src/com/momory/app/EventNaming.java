package com.momory.app;
import java.time.*;
import java.util.*;

/** Converts several independent image cues plus location and time into conservative album names. */
public final class EventNaming {
 public static class Evidence {
  public final LinkedHashMap<String,Float> scores=new LinkedHashMap<>();
  public Evidence(){}
  public Evidence(String packed){if(packed!=null)for(String p:packed.split(";")){int colon=p.indexOf(':');if(colon>0)try{scores.put(p.substring(0,colon),Float.parseFloat(p.substring(colon+1)));}catch(Exception ignored){}}}
  public String pack(){StringBuilder b=new StringBuilder();for(Map.Entry<String,Float> e:scores.entrySet()){if(b.length()>0)b.append(';');b.append(e.getKey()).append(':').append(String.format(Locale.ROOT,"%.4f",e.getValue()));}return b.toString();}
  public String top(){return scores.isEmpty()?"":scores.keySet().iterator().next();}
  public float topScore(){return scores.isEmpty()?-1:scores.values().iterator().next();}
  public float score(String k){return scores.getOrDefault(k,-1f);}
  public float cue(String k){float s=score(k),top=topScore();if(s<.105f||top<.105f)return 0;float gap=top-s;if(gap<.0001)return 1;return gap<=.014f?.65f:gap<=.028f?.30f:0;}
  public float margin(){if(scores.size()<2)return Float.POSITIVE_INFINITY;Iterator<Float> it=scores.values().iterator();return it.next()-it.next();}
  public boolean strong(String k){return top().equals(k)&&topScore()>=.13f&&margin()>=.008f;}
 }
 public static final class Result {
  public final String name,kind,reason;public final boolean review;
  Result(String n,String k,String r,boolean q){name=n;kind=k;reason=r;review=q;}
 }
 static final String[][] ACTIVITIES={
  {"dining","식사 모임"},{"drinks","술자리"},{"cafe","카페 방문"},{"mountain","등산"},{"camping","캠핑"},{"golf","골프"},{"sports","스포츠 관람"},{"concert","공연 관람"},{"exhibition","전시 관람"},{"amusement","놀이공원 나들이"},{"park","공원 나들이"},{"shopping","쇼핑"},{"drive","드라이브"},{"beach","해변 나들이"},{"pool","수영"},{"hotel","호텔 스테이"},{"nightview","야경 나들이"},{"workout","운동"},{"travel","관광"},{"resort","휴양"},{"airport","공항 이동"}
 };
 public static String label(String k){for(String[] a:ACTIVITIES)if(a[0].equals(k))return a[1];switch(k){case "birthday":return "생일";case "wedding":return "결혼식";case "studio":return "웨딩 스튜디오";case "gathering":return "사람 모임";case "family":return "가족 모임";case "couple":return "데이트";case "food":return "음식";case "document":return "문서";case "scenery":return "풍경";case "graduation":return "졸업식";case "ordinary":return "일상";case "pet":return "반려동물";case "product":return "제품";case "screenshot":return "스크린샷";default:return "";}}
 static float votes(List<Evidence> ev,String k){float s=0;for(Evidence e:ev)s+=e.cue(k);return s;}
 static int strong(List<Evidence> ev,String k){int s=0;for(Evidence e:ev)if(e.strong(k))s++;return s;}
 static boolean supported(List<Evidence> e,String k,float ratio,int min){return strong(e,k)>=min&&votes(e,k)>=Math.max(min,ratio*e.size());}
 static String place(String loc,String activity){return loc.isEmpty()?activity:loc+" "+activity;}
 static String timeLabel(long time){int h=Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).getHour();return h<6?"새벽":h<11?"오전":h<15?"점심":h<18?"오후":h<22?"저녁":"밤";}
 public static Result name(EventEngine.Cluster c,List<Evidence> all,String loc){
  ArrayList<Evidence> ev=new ArrayList<>();for(Evidence e:all)if(e.topScore()>=.105f)ev.add(e);
  int n=c.items.size(),m=ev.size();String reason="촬영 기간"+(c.gpsCount()>0?" · GPS":"")+(m>0?" · 이미지 "+m+"장":"");
  if(c.trip){String type="여행";if(m>0&&votes(ev,"resort")+votes(ev,"pool")>=Math.max(2,m*.24f))type="휴양 여행";return new Result(place(loc,type),"travel",reason,loc.isEmpty());}
  if(m==0)return null;
  float food=votes(ev,"food"),people=votes(ev,"gathering")+votes(ev,"family")+votes(ev,"couple")+votes(ev,"dining")+votes(ev,"drinks");
  // Specific occasion before general food or activities. One strong cake/photo plus corroboration can name a birthday.
  if(strong(ev,"birthday")>=2||strong(ev,"birthday")>=1&&people>=1)return new Result(place(loc,"생일 모임"),"birthday",reason+" · 케이크/파티",false);
  if(supported(ev,"studio",.12f,2)&&votes(ev,"studio")>=votes(ev,"wedding")*.85f)return new Result(place(loc,"웨딩 스튜디오"),"studio",reason+" · 스튜디오 촬영",false);
  if(supported(ev,"wedding",.12f,2))return new Result(place(loc,"결혼식"),"wedding",reason+" · 예식 장면",false);
  if(supported(ev,"graduation",.12f,2))return new Result(place(loc,"졸업식"),"graduation",reason,false);
  // Strong activity cues can name an outing even if much of the album is food, people or scenery.
  String best=null, title=null;float bestScore=0,secondScore=0;for(String[] e:ACTIVITIES){String k=e[0];float v=votes(ev,k);float threshold=Math.max(1.6f,m*.13f);if(strong(ev,k)>=2&&v>=threshold){if(v>bestScore){secondScore=bestScore;best=k;title=e[1];bestScore=v;}else secondScore=Math.max(secondScore,v);}}
  if(supported(ev,"family",.20f,2)&&votes(ev,"family")>=votes(ev,"gathering")*.9f)return new Result(place(loc,"가족 모임"),"family",reason,false);
  if(supported(ev,"gathering",.18f,2)||strong(ev,"gathering")>=1&&people>=3&&food>=1){String name=(best!=null&&(best.equals("dining")||best.equals("drinks")||best.equals("cafe")))?(best.equals("drinks")?"술자리 모임":best.equals("cafe")?"카페 모임":"식사 모임"):"모임";if(c.start().getMonthValue()==12&&c.start().getDayOfMonth()>=20&&c.start().equals(c.end()))name="연말 "+name;return new Result(place(loc,name),"gathering",reason,false);}
  if(supported(ev,"couple",.25f,2)){String name=best!=null&&best.equals("cafe")?"카페 데이트":best!=null&&best.equals("dining")?"식사 데이트":"데이트";return new Result(place(loc,name),"couple",reason,true);}
  if(best!=null&&n>=3){String kind=(Arrays.asList("travel","resort","beach","pool","hotel","airport","mountain","amusement","park","nightview","drive").contains(best))?"outing":best;
   // Ordinary meals are not events without people, time or restaurant evidence.
   if((best.equals("dining")||best.equals("drinks")||best.equals("cafe"))&&people<1.5f&&n<4)return null;
   return new Result(place(loc,title),kind,reason+" · "+label(best),m<4||bestScore<m*.25f||secondScore>=bestScore*.8f);
  }
  if(n>=5&&food>=Math.max(3,m*.45f)&&people>=1.3f)return new Result(place(loc,timeLabel(c.first())+" 식사 모임"),"dining",reason,true);
  if(n>=6&&c.gpsCount()>=2&&!loc.isEmpty()&&votes(ev,"scenery")>=Math.max(2,m*.45f)&&c.last()-c.first()>15*60*1000L)return new Result(loc+" "+timeLabel(c.first())+" 풍경 나들이","outing",reason,true);
  return null;
 }
 public static String other(Evidence e){if(e.topScore()<.12f||e.margin()<.008f)return "";String a=e.top();if(a.equals("food"))return "음식";if(a.equals("document")||a.equals("screenshot"))return "문서 · 기록";if(a.equals("pet"))return "반려동물";return "";}
}
