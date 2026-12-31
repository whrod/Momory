package com.jykc.photoflow;
import java.time.*;
import java.util.*;
public class EventEngineTest {
 static EventEngine.Point p(String id,String time,double lat,double lon){LocalDateTime d=LocalDateTime.parse(time);return new EventEngine.Point(id,d.atZone(ZoneOffset.UTC).toInstant().toEpochMilli(),d.toLocalDate(),lat,lon,"DCIM/Camera/");}
 static void ok(boolean v,String msg){if(!v)throw new AssertionError(msg);}
 public static void main(String[] args){
  ArrayList<EventEngine.Point> x=new ArrayList<>();
  x.add(p("seoul","2026-10-31T09:00",37.55,127.1));
  x.add(p("1","2026-11-01T09:00",4.17,73.50));x.add(p("2","2026-11-01T10:00",4.18,73.51));
  x.add(p("3","2026-11-02T09:00",Double.NaN,Double.NaN));x.add(p("4","2026-11-03T08:00",4.20,73.52));x.add(p("5","2026-11-02T13:00",4.18,73.50));
  x.add(p("6","2026-11-03T09:00",4.18,73.50));x.add(p("local","2026-11-05T12:00",37.55,127.10));
  List<EventEngine.Cluster> c=EventEngine.cluster(x);EventEngine.Cluster trip=c.stream().filter(a->a.trip).findFirst().orElseThrow(()->new AssertionError("trip missing"));
  ok(trip.items.size()==6,"multi-day trip with missing GPS should contain six photos");
  ok(trip.start().equals(LocalDate.parse("2026-11-01"))&&trip.end().equals(LocalDate.parse("2026-11-03")),"trip dates");
  Set<String> ids=new HashSet<>();for(EventEngine.Cluster a:c)for(EventEngine.Point p:a.items)ok(ids.add(p.id),"no duplicate membership");ok(ids.size()==8,"all photos retained");
  ok(EventEngine.semanticKind(Arrays.asList("birthday","gathering","food"),8).equals("birthday"),"birthday + gathering");
  ok(EventEngine.semanticKind(Arrays.asList("studio","studio","wedding"),12).equals("studio"),"studio");
  ok(EventEngine.semanticKind(Arrays.asList("gathering","gathering","food"),9).equals("gathering"),"gathering");
  ok(EventEngine.semanticKind(Arrays.asList("food","ordinary","ordinary"),5).equals(""),"ordinary not event");
  List<EventEngine.Cluster> local=EventEngine.cluster(Arrays.asList(p("a","2026-12-01T09:00",37.55,127.1),p("b","2026-12-01T15:00",37.55,127.1)));
  ok(local.size()==2,"time gap should split distinct sessions");
  ok(Math.abs(EventEngine.km(0,0,0,1)-111.19)<1,"distance");
  System.out.println("Event grouping assertions passed (GPS trip, missing GPS, time separation, birthday, studio, meeting, no duplicate).");
 }
}
