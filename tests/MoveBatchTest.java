package com.jykc.photoflow;
public class MoveBatchTest {
 public static void main(String[] args){
  if(MoveBatch.end(0,647,MoveBatch.MAX)!=647)throw new AssertionError("647 images should be one approval");
  if(MoveBatch.end(0,2001,MoveBatch.MAX)!=2000||MoveBatch.end(2000,2001,MoveBatch.MAX)!=2001)throw new AssertionError("2000 bound");
  if(MoveBatch.end(0,647,323)!=323)throw new AssertionError("fallback");
  System.out.println("MoveBatchTest passed");
 }
}
