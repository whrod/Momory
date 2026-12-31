package com.momory.app;
import java.util.*;
/** Deterministic nested samples: endpoints then widest remaining interval. */
final class SamplePlan {
 static List<Integer> indices(int n,int limit){
  ArrayList<Integer> result=new ArrayList<>(); if(n<=0||limit<=0)return result;
  result.add(0); if(n==1||limit==1)return result; result.add(n-1);
  PriorityQueue<int[]> gaps=new PriorityQueue<>((a,b)->{int c=Integer.compare(b[1]-b[0],a[1]-a[0]);return c==0?Integer.compare(a[0],b[0]):c;});
  gaps.add(new int[]{0,n-1});
  while(result.size()<Math.min(n,limit)&&!gaps.isEmpty()){
   int[] g=gaps.remove();if(g[1]-g[0]<=1)continue;int mid=g[0]+(g[1]-g[0])/2;
   result.add(mid);gaps.add(new int[]{g[0],mid});gaps.add(new int[]{mid,g[1]});
  }return result;
 }
}
