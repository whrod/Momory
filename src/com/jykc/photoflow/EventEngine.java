package com.jykc.photoflow;

import java.time.*;
import java.util.*;

/** Pure event grouping. No media mutation or network. */
public final class EventEngine {
 static final double HOUR=3600000.0;
 public static class Point {
  public final String id; public final long time; public final LocalDate day; public final double lat,lon; public final String path;
  public Point(String id,long t,LocalDate day,double lat,double lon,String path){this.id=id;time=t;this.day=day;this.lat=lat;this.lon=lon;this.path=path;}
  public boolean gps(){return Double.isFinite(lat)&&Double.isFinite(lon)&&Math.abs(lat)<=90&&Math.abs(lon)<=180&&!(lat==0&&lon==0);}
 }
 public static class Cluster {
  public final ArrayList<Point> items=new ArrayList<>();public String place="",reason="",kind="";public boolean trip=false;public double lat=Double.NaN,lon=Double.NaN;
  public long first(){return items.get(0).time;} public long last(){return items.get(items.size()-1).time;}
  public LocalDate start(){return items.get(0).day;} public LocalDate end(){return items.get(items.size()-1).day;}
  public int gpsCount(){int n=0;for(Point p:items)if(p.gps())n++;return n;}
  void center(){double a=0,b=0,c=0;int n=0;for(Point p:items)if(p.gps()){a+=p.lat;b+=Math.cos(Math.toRadians(p.lon));c+=Math.sin(Math.toRadians(p.lon));n++;}if(n>0){lat=a/n;lon=Math.toDegrees(Math.atan2(c,b));}}
 }
 public static double km(double a,double b,double c,double d){double x=Math.toRadians(c-a),y=Math.toRadians(d-b);double h=Math.sin(x/2)*Math.sin(x/2)+Math.cos(Math.toRadians(a))*Math.cos(Math.toRadians(c))*Math.sin(y/2)*Math.sin(y/2);return 6371*2*Math.asin(Math.sqrt(Math.max(0,Math.min(1,h))));}
 /** Infer usual region using number of distinct days, not image volume. */
 static double[] home(List<Point> points){
  Map<String,Set<LocalDate>> dates=new HashMap<>();Map<String,double[]> sums=new HashMap<>();
  for(Point p:points)if(p.gps()){String key=Math.floor(p.lat*2)+":"+Math.floor(p.lon*2);dates.computeIfAbsent(key,k->new HashSet<>()).add(p.day);double[] a=sums.computeIfAbsent(key,k->new double[3]);a[0]+=p.lat;a[1]+=p.lon;a[2]++;}
  String best=null;int max=0;for(Map.Entry<String,Set<LocalDate>> e:dates.entrySet())if(e.getValue().size()>max){max=e.getValue().size();best=e.getKey();}
  if(best!=null&&max>=7){double[] a=sums.get(best);return new double[]{a[0]/a[2],a[1]/a[2]};}
  // User's initial region (Seoul metro); no address, and only used when insufficient history.
  return new double[]{37.55,127.05};
 }
 static boolean foreign(Point p){return p.gps()&&!(p.lat>=33.0&&p.lat<=39.0&&p.lon>=124.5&&p.lon<=132.0);}
 static boolean away(Point p,double[] home){return p.gps()&&(foreign(p)||km(home[0],home[1],p.lat,p.lon)>75);}
 public static List<Cluster> cluster(List<Point> input){
  ArrayList<Point> sorted=new ArrayList<>(input);sorted.removeIf(p->p.day==null||p.time<=0);sorted.sort(Comparator.comparingLong(p->p.time));
  double[] h=home(sorted);ArrayList<Cluster> trips=new ArrayList<>();Cluster current=null;Point previous=null;
  for(Point p:sorted){if(!p.gps())continue;if(!away(p,h)){current=null;previous=null;continue;}
   if(current==null||previous==null||p.time-previous.time>40*HOUR||km(previous.lat,previous.lon,p.lat,p.lon)>180||p.time-current.first()>14*24*HOUR){
     current=new Cluster();current.trip=true;trips.add(current);
   }
   current.items.add(p);previous=p;
  }
  HashSet<String> used=new HashSet<>();ArrayList<Cluster> result=new ArrayList<>();
  for(Cluster c:trips){if(c.items.size()<2)continue;c.center();long first=c.first(),last=c.last();ArrayList<Point> included=new ArrayList<>();
    for(Point p:sorted){if(used.contains(p.id))continue;if(p.time>=first-2*HOUR&&p.time<=last+2*HOUR&&(!p.gps()||away(p,h)&&km(c.lat,c.lon,p.lat,p.lon)<180))included.add(p);}
    if(included.size()<4)continue;c.items.clear();c.items.addAll(included);c.center();c.reason="촬영 기간 · 위치";c.kind="travel";result.add(c);for(Point p:c.items)used.add(p.id);
  }
  Cluster session=null;Point prev=null,lastGps=null;for(Point p:sorted){if(used.contains(p.id))continue;
   boolean split=session==null||prev==null||p.time-prev.time>3.5*HOUR||p.time-session.first()>12*HOUR||(!p.day.equals(prev.day)&&p.time-prev.time>2*HOUR)||(p.gps()&&lastGps!=null&&(km(p.lat,p.lon,lastGps.lat,lastGps.lon)>35||(p.time-lastGps.time>45*60000L&&km(p.lat,p.lon,lastGps.lat,lastGps.lon)>4.0)));
   if(split){session=new Cluster();result.add(session);lastGps=null;}
   session.items.add(p);prev=p;if(p.gps())lastGps=p;
  }
  for(Cluster c:result)if(!c.trip){c.center();c.reason=c.gpsCount()>0?"촬영 시간 · 위치 · 사진":"촬영 시간 · 사진";}
  result.sort(Comparator.comparingLong(Cluster::last).reversed());return result;
 }
 public static String dateLabel(Cluster c){return c.start().toString()+(c.start().equals(c.end())?"":" ~ "+c.end().toString().substring(5));}
 /** Group classification from independent image predictions; uncertainty is preserved. */
 public static String semanticKind(List<String> tags,int count){
  Map<String,Integer> n=new HashMap<>();for(String s:tags)if(s!=null&&!s.isEmpty())n.put(s,n.getOrDefault(s,0)+1);
  int sample=tags.size();
  if(n.getOrDefault("birthday",0)>=2||(n.getOrDefault("birthday",0)==1&&n.getOrDefault("gathering",0)>=1)||(sample==1&&count<=3&&n.getOrDefault("birthday",0)==1))return "birthday";
  if(n.getOrDefault("studio",0)>=2&&n.getOrDefault("studio",0)>=n.getOrDefault("wedding",0))return "studio";
  if(n.getOrDefault("wedding",0)>=2)return "wedding";
  if(n.getOrDefault("gathering",0)>=2&&n.getOrDefault("gathering",0)>=Math.max(2,sample/3))return "gathering";
  if(n.getOrDefault("travel",0)+n.getOrDefault("resort",0)>=Math.max(2,(sample+1)/2))return "outing";
  return "";
 }
}
