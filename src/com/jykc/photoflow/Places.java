package com.jykc.photoflow;
import android.content.Context;
import java.util.*;
import java.io.*;
final class Places {
 static class City{double lat,lon;String code,name;long pop;City(String[] a){lat=Double.parseDouble(a[0]);lon=Double.parseDouble(a[1]);code=a[2];name=a[3];pop=Long.parseLong(a[4]);}}
 static class Local{double lat,lon;String kind,name;Local(String[] a){lat=Double.parseDouble(a[0]);lon=Double.parseDouble(a[1]);kind=a[2];name=a[3];}}
 final ArrayList<Local> local=new ArrayList<>(); final ArrayList<City> cities=new ArrayList<>();final HashMap<String,String> cache=new HashMap<>();
 Places(Context c)throws IOException{try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getAssets().open("cities.tsv"),"UTF-8"))){String s;while((s=r.readLine())!=null){try{cities.add(new City(s.split("\t")));}catch(Exception ignored){}}}try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getAssets().open("kr_places.tsv"),"UTF-8"))){String s;while((s=r.readLine())!=null)try{local.add(new Local(s.split("\t")));}catch(Exception ignored){}}catch(Exception ignored){}}
 String nearby(double a,double b,String activity){if(!Double.isFinite(a)||!Double.isFinite(b)||a<33||a>39||b<124.5||b>132)return "";
  Local district=null,landmark=null;double d=2.3,poi=.32;
  for(Local x:local){if(Math.abs(x.lat-a)>.045||Math.abs(x.lon-b)>.06)continue;double dist=EventEngine.km(a,b,x.lat,x.lon);
   boolean admin=x.kind.equals("ADM3")||x.kind.equals("ADM4");
   if(admin&&dist<d){district=x;d=dist;}
   boolean match=(x.kind.equals("PRK")&&(activity.contains("공원")||activity.contains("나들이")))||(x.kind.equals("MUS")&&activity.contains("전시"))||(x.kind.equals("STDM")&&activity.contains("스포츠"))||(x.kind.equals("AMTH")&&activity.contains("공연"))||(x.kind.equals("AIRP")&&activity.contains("공항"))||(x.kind.equals("MALL")&&activity.contains("쇼핑"));
   if(match&&dist<poi){landmark=x;poi=dist;}
  }
  if(landmark!=null)return landmark.name+" 인근";
  if(district==null)return "";String n=district.name;
  return n.replaceAll("([가-힣]+)[0-9]+가[0-9]+동$","$1동").replaceAll("([가-힣]+)[0-9]+동$","$1동");
 }
 String find(double a,double b){if(!Double.isFinite(a)||!Double.isFinite(b))return "";
  if(a>-1.5&&a<8.0&&b>72.0&&b<74.0)return "몰디브";
  if(a>21.8&&a<25.4&&b>119.7&&b<122.2){if(a>24.85)return "타이베이";if(a<23.1)return "대만 남부";return "대만";}
  if(a>33.0&&a<34.1&&b>125.7&&b<127.3)return "제주";
  if(a>37.9&&a<38.65&&b>128.15&&b<129.1)return "속초·고성";
  if(a>37.6&&a<38.0&&b>128.5&&b<129.1)return "강릉";
  String key=Math.round(a*20)+":"+Math.round(b*20);if(cache.containsKey(key))return cache.get(key);
  City best=null;double distance=Double.MAX_VALUE;for(City c:cities){if(Math.abs(c.lat-a)>1.8)continue;double lonDelta=Math.abs(c.lon-b);lonDelta=Math.min(lonDelta,360-lonDelta);if(lonDelta>4.0)continue;double k=EventEngine.km(a,b,c.lat,c.lon);if(k<distance){distance=k;best=c;}}
  String result=best!=null&&distance<110?best.name:"";
  if(best!=null&&distance<110){Map<String,String> aliases=new HashMap<>();aliases.put("Seoul","서울");aliases.put("Busan","부산");aliases.put("Incheon","인천");aliases.put("Bangkok","방콕");aliases.put("Tokyo","도쿄");aliases.put("Osaka","오사카");aliases.put("Kyoto","교토");aliases.put("Singapore","싱가포르");aliases.put("Paris","파리");aliases.put("New York City","뉴욕");aliases.put("Da Nang","다낭");aliases.put("Hong Kong","홍콩");result=aliases.getOrDefault(result,result);}
  cache.put(key,result);return result;
 }
}
