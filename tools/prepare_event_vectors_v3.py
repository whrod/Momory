import onnxruntime as ort, numpy as np, json
from tokenizers import Tokenizer
from onnx.utils import extract_model
from pathlib import Path
prompts={
'birthday':['birthday party with a decorated birthday cake and lit candles','people celebrating a birthday with balloons and cake'],
'wedding':['wedding ceremony with a bride in white gown and groom','wedding reception with bride groom guests wedding flowers'],
'studio':['professional wedding studio portrait of a bride and groom posing against a backdrop','pre-wedding fashion photoshoot of a dressed-up couple in studio'],
'couple':['two people on a romantic date taking a couple portrait','a loving couple spending time together on a date'],
'gathering':['group of friends smiling and posing together at a social gathering','a group of people having fun at a reunion or party'],
'family':['family group portrait of several generations at a family gathering','relatives gathered together for a family celebration'],
'dining':['people sharing a restaurant meal around a dinner table','group dinner at a restaurant with many dishes and glasses'],
'drinks':['people enjoying drinks at a bar with whiskey bottles and glasses','friends at a bar or pub having cocktails together'],
'cafe':['a cafe interior with coffee cups and desserts','people spending time at a coffee shop'],
'food':['close-up photo of prepared food on a plate','a meal or drink photographed alone on a table'],
'travel':['tourists sightseeing at a landmark on a vacation','travel photo at a tourist attraction, historical building or iconic landmark'],
'resort':['tropical island resort with turquoise ocean beach and palm trees','overwater villas at a luxury tropical beach vacation'],
'beach':['sandy beach and sea with people enjoying a seaside outing','a photo of coastal ocean waves and beach'],
'pool':['people swimming at a resort swimming pool','outdoor hotel swimming pool and sun loungers'],
'hotel':['hotel room interior and hotel lobby on a vacation','a bedroom in a hotel with travel luggage'],
'airport':['airport terminal, boarding gate and airplane travel','luggage and airplanes at the airport'],
'mountain':['hiking on a mountain trail or climbing a mountain','outdoor hikers in the mountains and hiking gear'],
'camping':['camping with tents and campfire outdoors','people at a campsite next to tents and outdoor gear'],
'golf':['golf course and people playing golf','golfers swinging clubs on a green field'],
'sports':['sports stadium or arena with spectators watching a match','people attending a live sporting event'],
'workout':['people exercising in a gym or doing fitness training','gym workout with weights and exercise machines'],
'concert':['live music concert with stage lights and crowd','people attending a performance on stage with performers'],
'exhibition':['people in an art museum gallery viewing artwork','museum exhibition with paintings sculpture and exhibits'],
'park':['park picnic with people outdoors on a grassy lawn','people strolling in a park with trees and flowers'],
'amusement':['theme park amusement rides and visitors','amusement park with roller coaster and Ferris wheel'],
'shopping':['people shopping in a department store or shopping mall','boutique shopping with storefronts and merchandise'],
'drive':['road trip in a car with scenic road through countryside','people taking a trip by car'],
'nightview':['night cityscape with glowing skyline and street lights','city at night with illuminated buildings and skyline'],
'graduation':['graduation ceremony with graduates wearing cap and gown','people holding graduation certificates and flowers at commencement'],
'pet':['a pet dog or cat in an everyday photo','a pet animal photographed at home'],
'document':['a photo of a paper document receipt or printed text','photograph of receipt or form with writing'],
'ordinary':['casual everyday snapshot or selfie at home','ordinary daily life photo of people or objects'],
'scenery':['ordinary landscape photograph without people','outdoor scenery of a street or buildings'],
'product':['a photo of an object or product alone','close-up image of an item or merchandise'],
'screenshot':['a screenshot of a smartphone or computer interface','digital screenshot of text messages application screen'],
}
extract_model('model.onnx','text.onnx',['input_ids','attention_mask'],['text_embeds'])
tok=Tokenizer.from_file('tokenizer.json');tok.enable_padding(length=77,pad_id=49407,pad_token='<|endoftext|>');tok.enable_truncation(max_length=77)
opt=ort.SessionOptions();opt.intra_op_num_threads=2
s=ort.InferenceSession('text.onnx',sess_options=opt,providers=['CPUExecutionProvider'])
out={}
for k,ls in prompts.items():
 enc=tok.encode_batch(ls)
 ids=np.array([x.ids for x in enc],np.int64);mask=np.array([x.attention_mask for x in enc],np.int64)
 v=s.run(None,{'input_ids':ids,'attention_mask':mask})[0].mean(axis=0);v/=np.linalg.norm(v);out[k]=v.tolist()
Path('event_vectors.json').write_text(json.dumps(out,separators=(',',':')))
print('Classes',len(out),'dimensions',len(next(iter(out.values()))))
