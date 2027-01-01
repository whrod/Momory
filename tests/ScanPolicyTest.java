package com.momory.app;
import java.util.*;
public class ScanPolicyTest {
 public static void main(String[] args) {
  List<EventNaming.Evidence> ok=Collections.nCopies(24,new EventNaming.Evidence("ordinary:0.16;food:0.13"));
  List<EventNaming.Evidence> failed=Collections.nCopies(24,new EventNaming.Evidence());
  if(ScanPolicy.first(200)!=24||ScanPolicy.max(200,false)!=40||ScanPolicy.max(200,true)!=100)throw new AssertionError("inference budget");
  if(ScanPolicy.max(12,false)!=12||ScanPolicy.expand(24,false,true,ok))throw new AssertionError("small event");
  if(!ScanPolicy.expand(200,false,true,ok)||ScanPolicy.expand(200,false,false,ok)||ScanPolicy.expand(200,false,true,failed))throw new AssertionError("expansion gate");
  if(ScanPolicy.expand(200,false,true,Collections.nCopies(40,ok.get(0))))throw new AssertionError("default cap");
  for(int n=1;n<=1000;n++){List<Integer> a=SamplePlan.indices(n,ScanPolicy.first(n)),b=SamplePlan.indices(n,ScanPolicy.max(n,false));if(b.size()>40||!b.subList(0,a.size()).equals(a)||new HashSet<>(b).size()!=b.size())throw new AssertionError("nested plan");}
  ScanCacheEntry c=new ScanCacheEntry(123,456);
  if(!c.matches(123,456)||c.matches(124,456)||c.matches(123,457)||c.gpsKnown||c.evidence!=null)throw new AssertionError("cache metadata");
  System.out.println("ScanPolicyTest passed (1,000 sample-size cases, default bound, deep bound, failed inference, stable event)");
 }
}
