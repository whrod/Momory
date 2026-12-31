package com.jykc.photoflow;
public class AnalysisMatchTest {
 static void ok(boolean v,String msg){if(!v)throw new AssertionError(msg);}
 static boolean match(String name,String path,long size,long time){return AnalysisMatch.sameSource("photo.jpg","DCIM/Camera/",42,1000,true,name,path,size,time,true);}
 public static void main(String[] args){
  ok(match("photo.jpg","DCIM/Camera/",42,1000),"unmoved remains in active results");
  ok(!match("photo.jpg","DCIM/몰디브 여행/",42,1000),"successful move omitted");
  ok(match("photo.jpg","DCIM/Camera/",42,1000),"failed or cancelled move remains");
  ok(!match("photo.jpg","DCIM/Other/",42,1000),"external change is not offered");
  ok(match("photo.jpg","DCIM/Camera/",42,1000),"restored original becomes eligible");
  ok(!match("different.jpg","DCIM/Camera/",42,1000),"identity name mismatch");
  ok(!match("photo.jpg","DCIM/Camera/",43,1000),"changed file size");
  ok(!match("photo.jpg","DCIM/Camera/",42,2000),"capture mismatch");
  ok(AnalysisMatch.sameSource("photo.jpg","DCIM/Camera/",0,1000,false,"photo.jpg","DCIM/Camera/",42,2000,false),"unknown size and saved date tolerated");
  System.out.println("9 analysis reconciliation tests passed");
 }
}
