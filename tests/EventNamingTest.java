package com.jykc.photoflow;
import java.util.*;
import java.time.*;
public class EventNamingTest {
 static EventEngine.Cluster cluster(int n,boolean trip){EventEngine.Cluster c=new EventEngine.Cluster();c.trip=trip;LocalDate d=LocalDate.parse("2026-08-15");for(int i=0;i<n;i++)c.items.add(new EventEngine.Point("p"+i,d.atTime(14,0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()+i*180000,d,37.54,127.06,"DCIM/Camera/"));return c;}
 static EventNaming.Evidence e(String tag){EventNaming.Evidence x=new EventNaming.Evidence();x.scores.put(tag,.24f);return x;}
 static List<EventNaming.Evidence> evidence(String...names){List<EventNaming.Evidence> result=new ArrayList<>();for(String k:names)result.add(e(k));return result;}
 static void ok(boolean c,String m){if(!c)throw new AssertionError(m);}
 public static void main(String[] args){
  EventNaming.Result b=EventNaming.name(cluster(15,false),evidence("birthday","food","gathering","food","ordinary"),"성수동");ok(b!=null&&b.name.equals("성수동 생일 모임"),"birthday should win over food");
  EventNaming.Result t=EventNaming.name(cluster(52,true),evidence("food","resort","food","pool","ordinary","resort"),"몰디브");ok(t!=null&&t.name.equals("몰디브 휴양 여행"),"travel should win over food");
  EventNaming.Result cafe=EventNaming.name(cluster(10,false),evidence("cafe","cafe","food","ordinary","cafe","food"),"성수동");ok(cafe!=null&&cafe.name.equals("성수동 카페 방문"),"location + activity");
  EventNaming.Result stadium=EventNaming.name(cluster(14,false),evidence("sports","sports","ordinary","food","sports","scenery"),"잠실");ok(stadium!=null&&stadium.name.equals("잠실 스포츠 관람"),"sports");
  ok(EventNaming.name(cluster(25,false),evidence("ordinary","ordinary","product","document","ordinary"),"서울")==null,"no arbitrary photo bundle");
  ok(EventNaming.name(cluster(12,false),evidence("food","food","food","food"),"서울")==null,"food alone not event");
  ok(EventNaming.other(e("food")).equals("음식"),"food category");
  EventNaming.Evidence packed=new EventNaming.Evidence("birthday:0.2400;gathering:0.2300;food:0.1200");ok(packed.top().equals("birthday")&&packed.cue("gathering")>.5f,"secondary cues");
  System.out.println("8 event naming tests passed");
 }
}
