package com.momory.app;
import java.util.*;
public class SamplePlanTest{
 public static void main(String[] args){for(int n:new int[]{0,1,2,23,24,25,99,100,1000}){
 List<Integer> a=SamplePlan.indices(n,24),b=SamplePlan.indices(n,100);
 if(a.size()!=Math.min(n,24)||b.size()!=Math.min(n,100)||!b.subList(0,a.size()).equals(a)||new HashSet<>(b).size()!=b.size())throw new AssertionError("sample plan "+n);
 for(int i:b)if(i<0||i>=n)throw new AssertionError("bounds");}
 if(MoveBatch.end(0,647,MoveBatch.DEFAULT)!=500)throw new AssertionError("default batch");
 EventNaming.Evidence near=new EventNaming.Evidence("food:0.2400;document:0.2380");
 if(near.strong("food")||!EventNaming.other(near).isEmpty())throw new AssertionError("ambiguous label");
 System.out.println("SamplePlanTest passed");}
}
