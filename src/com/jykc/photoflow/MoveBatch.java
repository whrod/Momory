package com.jykc.photoflow;
final class MoveBatch {
 static final int MAX=2000;
 static int end(int cursor,int total,int limit){return cursor+Math.min(total-cursor,Math.max(1,Math.min(limit,MAX)));}
}
