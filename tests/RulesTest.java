package com.momory.app;
import java.time.LocalDate;
import java.util.*;
public class RulesTest {
 public static void main(String[] args){
  List<Rules.Event> e=Arrays.asList(new Rules.Event("결혼식","2025-04-12","2025-04-12"),new Rules.Event("대만","2025-07-01","2025-07-03"));
  eq("결혼식",Rules.category("DCIM/Camera/","a.jpg",LocalDate.parse("2025-04-12"),true,e));
  eq("대만",Rules.category("DCIM/Camera/","a.jpg",LocalDate.parse("2025-07-03"),true,e));
  eq("스크린샷",Rules.category("DCIM/Screenshots/","a.png",LocalDate.parse("2025-04-12"),true,e));
  eq(null,Rules.category("Pictures/PhotoFlow/대만/","a.jpg",LocalDate.parse("2025-07-02"),true,e));
  eq(null,Rules.category("Downloads/","a.jpg",LocalDate.parse("2025-04-12"),false,e));
  eq("a_b",Rules.safeName("a/b")); eq(true,Rules.food("pizza")); eq(false,Rules.food("car"));
  System.out.println("8 tests passed");
 }
 static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
}
