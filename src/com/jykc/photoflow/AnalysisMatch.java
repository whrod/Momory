package com.jykc.photoflow;
import java.util.Objects;
/** Verify original membership against live metadata without image inference. */
public final class AnalysisMatch {
 public static boolean sameSource(String originalName,String originalPath,long originalSize,long originalTime,boolean originalCaptured,String liveName,String livePath,long liveSize,long liveTime,boolean liveCaptured){
  return Objects.equals(originalName,liveName)&&Objects.equals(originalPath,livePath)
    &&(originalSize<=0||liveSize<=0||originalSize==liveSize)
    &&(!originalCaptured||!liveCaptured||originalTime<=0||liveTime<=0||originalTime==liveTime);
 }
}
