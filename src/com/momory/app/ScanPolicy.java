package com.momory.app;
import java.util.Collection;
/** Explicit inference budget. The photo list and GPS grouping are never truncated. */
final class ScanPolicy {
 static int first(int n){return Math.min(n,24);}
 static int max(int n,boolean deep){return Math.min(n,deep?100:40);}
 static boolean expand(int n,boolean deep,boolean uncertain,Collection<EventNaming.Evidence> evidence){
  if(!uncertain||max(n,deep)<=evidence.size())return false;
  // If every initial inference failed, do not retry the same broken pipeline on more photos.
  for(EventNaming.Evidence e:evidence)if(!e.top().isEmpty())return true;
  return false;
 }
}
