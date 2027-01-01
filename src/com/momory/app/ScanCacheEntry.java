package com.momory.app;
/** Cached information is valid only for the same MediaStore ID, modification time and size. */
final class ScanCacheEntry {
 final long modified,size;
 boolean gpsKnown;
 double lat=Double.NaN,lon=Double.NaN;
 String evidence;
 ScanCacheEntry(long modified,long size){this.modified=modified;this.size=size;}
 boolean matches(long modified,long size){return this.modified==modified&&this.size==size;}
}
