package com.jykc.photoflow;
import android.content.Context;
import android.graphics.Bitmap;
import org.tensorflow.lite.Interpreter;
import java.io.*;
import java.nio.*;
import java.util.*;
final class LocalAI implements AutoCloseable {
 final Interpreter model; final List<String> labels=new ArrayList<>();
 LocalAI(Context c) throws IOException {
  byte[] b; try(InputStream in=c.getAssets().open("mobilenet.tflite")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);b=out.toByteArray();}
  ByteBuffer modelBytes=ByteBuffer.allocateDirect(b.length).order(ByteOrder.nativeOrder());modelBytes.put(b).rewind();
  model=new Interpreter(modelBytes,new Interpreter.Options().setNumThreads(2));
  try(BufferedReader rd=new BufferedReader(new InputStreamReader(c.getAssets().open("labels.txt")))){String s;while((s=rd.readLine())!=null)labels.add(s);}
 }
 static class Guess {String label; float score; Guess(String l,float s){label=l;score=s;}}
 Guess classify(Bitmap original){
  Bitmap b=Bitmap.createScaledBitmap(original,224,224,true);int[] pixels=new int[224*224];b.getPixels(pixels,0,224,0,0,224,224);if(b!=original)b.recycle();
  ByteBuffer in=ByteBuffer.allocateDirect(224*224*3).order(ByteOrder.nativeOrder());for(int p:pixels){in.put((byte)(p>>16));in.put((byte)(p>>8));in.put((byte)p);}in.rewind();
  int count=model.getOutputTensor(0).shape()[1];byte[][] out=new byte[1][count];model.run(in,out);
  int best=0;for(int i=1;i<count;i++)if((out[0][i]&255)>(out[0][best]&255))best=i;
  int idx=labels.size()==count?best:best-1;return new Guess(idx>=0&&idx<labels.size()?labels.get(idx):"unknown",(out[0][best]&255)/255f);
 }
 public void close(){model.close();}
}
