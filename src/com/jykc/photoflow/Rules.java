package com.jykc.photoflow;
import java.time.LocalDate;
import java.util.*;
public final class Rules {
 public static class Event {
  public final String name; public final LocalDate start,end;
  public Event(String n,String s,String e){name=n;start=LocalDate.parse(s);end=LocalDate.parse(e);if(end.isBefore(start))throw new IllegalArgumentException("날짜 범위 오류");}
  public boolean matches(LocalDate d){return d!=null&&!d.isBefore(start)&&!d.isAfter(end);}
 }
 public static String safeName(String s){return s.trim().replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]","_").replaceAll("^\\.+","_");}
 public static String category(String path,String name,LocalDate date,boolean capture,List<Event> events){
  String p=(path+"/"+name).toLowerCase(Locale.ROOT);
  if(p.contains("pictures/photoflow/"))return null;
  if(p.contains("screenshot")||p.contains("스크린샷")||p.contains("스크린샷"))return "스크린샷";
  if(capture)for(int i=events.size()-1;i>=0;i--)if(events.get(i).matches(date))return events.get(i).name;
  return null;
 }
 public static boolean food(String label){String s=label.toLowerCase(Locale.ROOT);return s.matches(".*(pizza|cheeseburger|hotdog|burrito|ice cream|carbonara|guacamole|pretzel|bagel|espresso|consomme|trifle|chocolate sauce|meat loaf|potpie|mashed potato).*");}
}
