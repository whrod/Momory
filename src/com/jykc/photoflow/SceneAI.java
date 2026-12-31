package com.jykc.photoflow;
import android.content.Context;
import android.graphics.Bitmap;
import ai.onnxruntime.*;
import java.io.*;
import java.nio.FloatBuffer;
import java.util.*;
import org.json.*;
/** TinyCLIP image tower, precomputed text embeddings. No online service. */
final class SceneAI implements AutoCloseable {
 final OrtEnvironment env; final OrtSession session; final LinkedHashMap<String,float[]> vectors=new LinkedHashMap<>();
 SceneAI(Context c)throws Exception{
  env=OrtEnvironment.getEnvironment();try(OrtSession.SessionOptions opt=new OrtSession.SessionOptions()){
   opt.setIntraOpNumThreads(2);opt.setInterOpNumThreads(1);session=env.createSession(bytes(c,"event_vision.onnx"),opt);
  }
  JSONObject json=new JSONObject(new String(bytes(c,"event_vectors.json"),java.nio.charset.StandardCharsets.UTF_8));Iterator<String> keys=json.keys();while(keys.hasNext()){String k=keys.next();JSONArray a=json.getJSONArray(k);float[] v=new float[a.length()];for(int i=0;i<v.length;i++)v[i]=(float)a.getDouble(i);vectors.put(k,v);}
 }
 static byte[] bytes(Context c,String name)throws IOException{try(InputStream in=c.getAssets().open(name);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return out.toByteArray();}}
 EventNaming.Evidence classify(Bitmap original)throws Exception{
  int w=original.getWidth(),h=original.getHeight(),s=Math.min(w,h);Bitmap crop=Bitmap.createBitmap(original,(w-s)/2,(h-s)/2,s,s);Bitmap b=Bitmap.createScaledBitmap(crop,224,224,true);int[] p=new int[224*224];b.getPixels(p,0,224,0,0,224,224);if(b!=crop&&b!=original)b.recycle();if(crop!=original)crop.recycle();
  float[] data=new float[p.length*3];float[] mean={0.48145466f,0.4578275f,0.40821073f},std={0.26862954f,0.26130258f,0.27577711f};for(int i=0;i<p.length;i++){for(int k=0;k<3;k++)data[k*p.length+i]=(((p[i]>>(16-8*k))&255)/255f-mean[k])/std[k];}
  try(OnnxTensor input=OnnxTensor.createTensor(env,FloatBuffer.wrap(data),new long[]{1,3,224,224});OrtSession.Result result=session.run(Collections.singletonMap("pixel_values",input))){
   float[] embedding=((float[][])result.get(0).getValue())[0];ArrayList<Map.Entry<String,Float>> ranks=new ArrayList<>();
   for(Map.Entry<String,float[]> e:vectors.entrySet()){float score=0;for(int i=0;i<embedding.length;i++)score+=embedding[i]*e.getValue()[i];ranks.add(new AbstractMap.SimpleEntry<>(e.getKey(),score));}
   ranks.sort((a,z)->Float.compare(z.getValue(),a.getValue()));EventNaming.Evidence evidence=new EventNaming.Evidence();
   for(int i=0;i<Math.min(6,ranks.size());i++)evidence.scores.put(ranks.get(i).getKey(),ranks.get(i).getValue());
   return evidence;
  }
 }
 public void close()throws Exception{session.close();}
}
