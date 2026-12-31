package com.jykc.photoflow;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;

/** Local completed analysis snapshots, kept independently of the movement journal. */
final class RunHistory extends SQLiteOpenHelper {
 static class Run {
  long id,created,elapsed;int total,recommended,groups;String note;
  Run(Cursor c){id=c.getLong(0);created=c.getLong(1);elapsed=c.getLong(2);total=c.getInt(3);recommended=c.getInt(4);groups=c.getInt(5);note=c.getString(6);}
 }
 static class Member {
  String uri,name,path,group,reason,label;long size,time;boolean captured,other,review;
  Member(String u,String n,String p,long z,long t,boolean c,String g,String r,boolean o,boolean rv,String l){uri=u;name=n;path=p;size=z;time=t;captured=c;group=g;reason=r;other=o;review=rv;label=l;}
  Member(Cursor c){this(c.getString(0),c.getString(1),c.getString(2),c.getLong(3),c.getLong(4),c.getInt(5)==1,c.getString(6),c.getString(7),c.getInt(8)==1,c.getInt(9)==1,c.getString(10));}
 }
 static final String[] RUN={"id","created","elapsed","total","recommended","group_count","note"};
 static final String[] MEMBER={"uri","name","path","size","capture_time","captured","album","reason","other","review","label"};
 RunHistory(Context c){super(c,"analysis-history.db",null,1);}
 @Override public void onCreate(SQLiteDatabase db){
  db.execSQL("CREATE TABLE runs(id INTEGER PRIMARY KEY AUTOINCREMENT,created INTEGER NOT NULL,elapsed INTEGER NOT NULL,total INTEGER NOT NULL,recommended INTEGER NOT NULL,group_count INTEGER NOT NULL,note TEXT NOT NULL)");
  db.execSQL("CREATE TABLE members(run_id INTEGER NOT NULL,uri TEXT NOT NULL,name TEXT NOT NULL,path TEXT NOT NULL,size INTEGER NOT NULL,capture_time INTEGER NOT NULL,captured INTEGER NOT NULL,album TEXT NOT NULL,reason TEXT NOT NULL,other INTEGER NOT NULL,review INTEGER NOT NULL,label TEXT NOT NULL,PRIMARY KEY(run_id,uri),FOREIGN KEY(run_id) REFERENCES runs(id))");
 }
 @Override public void onUpgrade(SQLiteDatabase db,int from,int to){throw new IllegalStateException("Unsupported history schema");}
 long save(long created,long elapsed,int total,String note,List<Member> members){
  SQLiteDatabase db=getWritableDatabase();db.beginTransaction();try{
   HashSet<String> groups=new HashSet<>();for(Member m:members)groups.add(m.group);
   ContentValues r=new ContentValues();r.put("created",created);r.put("elapsed",elapsed);r.put("total",total);r.put("recommended",members.size());r.put("group_count",groups.size());r.put("note",note);
   long id=db.insertOrThrow("runs",null,r);
   SQLiteStatement insert=db.compileStatement("INSERT INTO members(run_id,uri,name,path,size,capture_time,captured,album,reason,other,review,label) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)");
   try{for(Member m:members){insert.clearBindings();insert.bindLong(1,id);insert.bindString(2,m.uri);insert.bindString(3,m.name);insert.bindString(4,m.path);insert.bindLong(5,m.size);insert.bindLong(6,m.time);insert.bindLong(7,m.captured?1:0);insert.bindString(8,m.group);insert.bindString(9,m.reason);insert.bindLong(10,m.other?1:0);insert.bindLong(11,m.review?1:0);insert.bindString(12,m.label);insert.executeInsert();}}finally{insert.close();}
   db.setTransactionSuccessful();return id;
  }finally{db.endTransaction();}
 }
 List<Run> list(){ArrayList<Run> out=new ArrayList<>();try(Cursor c=getReadableDatabase().query("runs",RUN,null,null,null,null,"id DESC")){while(c.moveToNext())out.add(new Run(c));}return out;}
 Run get(long id){try(Cursor c=getReadableDatabase().query("runs",RUN,"id=?",new String[]{""+id},null,null,null)){return c.moveToFirst()?new Run(c):null;}}
 List<Member> members(long id){ArrayList<Member> out=new ArrayList<>();try(Cursor c=getReadableDatabase().query("members",MEMBER,"run_id=?",new String[]{""+id},null,null,"capture_time DESC")){while(c.moveToNext())out.add(new Member(c));}return out;}
 void rename(long id,String old,String name){
  SQLiteDatabase db=getWritableDatabase();db.beginTransaction();try{
   // A renamed album must not merge with an unrelated (even fully moved) archived album.
   try(Cursor c=db.query("members",new String[]{"uri"},"run_id=? AND album=?",new String[]{""+id,name},null,null,null,"1")){if(!old.equals(name)&&c.moveToFirst())throw new IllegalArgumentException("이미 사용 중인 앨범 이름입니다.");}
   ContentValues v=new ContentValues();v.put("album",name);db.update("members",v,"run_id=? AND album=?",new String[]{""+id,old});db.setTransactionSuccessful();
  }finally{db.endTransaction();}
 }
}
