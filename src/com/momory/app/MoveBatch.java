package com.momory.app;
final class MoveBatch {
 static final int MAX=2000, DEFAULT=500;
 static int end(int cursor,int total,int limit){return cursor+Math.min(total-cursor,Math.max(1,Math.min(limit,MAX)));}
}
