import onnx, onnxruntime as ort, numpy as np, json
from tokenizers import Tokenizer
from onnx.utils import extract_model
from pathlib import Path
# Multiple descriptions per class to reduce reliance on one word.
prompts={
 'birthday':['a birthday party with a birthday cake and candles','people celebrating a birthday with balloons and a cake'],
 'wedding':['a wedding ceremony with a bride in a white wedding gown and groom','a wedding reception with bride groom guests and wedding flowers'],
 'studio':['a professional indoor photo studio portrait of a bride and groom posing together','a formal wedding pre-wedding studio photoshoot with a couple posing against a backdrop'],
 'gathering':['a group of friends posing together at a party or gathering','a social gathering with several people at a dinner party'],
 'travel':['tourists sightseeing at a landmark on a vacation','a scenic holiday destination with tourist attractions and travel photography'],
 'resort':['a tropical island resort with turquoise ocean beach and palm trees','overwater villas at a tropical beach vacation resort'],
 'food':['a close-up photograph of food served on a plate','a meal or drink photographed on a restaurant table'],
 'document':['a photo of a paper document receipt or printed text','a picture of a receipt or paper form with writing'],
 'ordinary':['a casual everyday snapshot or selfie at home','ordinary street or daily life photo of people or objects'],
 'scenery':['a landscape photograph of scenery without people','an outdoor view of a landscape or city street'],
 'shopping':['shopping products clothes bags and store merchandise','a photograph of an object or product on display'],
 'pet':['a pet dog or cat in an everyday photo','an animal photographed in everyday life']
}
extract_model('model.onnx','vision.onnx',['pixel_values'],['image_embeds'])
extract_model('model.onnx','text.onnx',['input_ids','attention_mask'],['text_embeds'])
tok=Tokenizer.from_file('tokenizer.json')
tok.enable_padding(length=77,pad_id=49407,pad_token='<|endoftext|>')
tok.enable_truncation(max_length=77)
p=[x for a in prompts.values() for x in a]
enc=tok.encode_batch(p)
ids=np.array([x.ids for x in enc],np.int64); mask=np.array([x.attention_mask for x in enc],np.int64)
opt=ort.SessionOptions();opt.intra_op_num_threads=2
s=ort.InferenceSession('text.onnx',sess_options=opt,providers=['CPUExecutionProvider'])
v=s.run(None,{'input_ids':ids,'attention_mask':mask})[0]
print('text',v.shape)
out={}; i=0
for k,ls in prompts.items():
 a=v[i:i+len(ls)].mean(axis=0); a/=np.linalg.norm(a);out[k]=a.tolist();i+=len(ls)
Path('event_vectors.json').write_text(json.dumps(out,separators=(',',':')))
vsession=ort.InferenceSession('vision.onnx',sess_options=opt,providers=['CPUExecutionProvider'])
z=vsession.run(None,{'pixel_values':np.zeros((1,3,224,224),np.float32)})[0]
print('vision',z.shape,'norm',np.linalg.norm(z))
import zipfile
with zipfile.ZipFile('cities.zip') as f:
 rows=[]
 for line in f.read('cities15000.txt').decode().splitlines():
  a=line.split('\t')
  # Keep local Korean alternates where available.
  korean=next((x for x in a[3].split(',') if x and all(('가'<=c<='힣') or c in ' -' for c in x)),None)
  name=korean if korean else a[1]
  rows.append('\t'.join([a[4],a[5],a[8],name.replace('\t',' '),a[14]]))
 Path('cities.tsv').write_text('\n'.join(rows),encoding='utf-8')
print('cities',len(rows))
