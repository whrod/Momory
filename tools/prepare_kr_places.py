import zipfile,re,sys
with zipfile.ZipFile(sys.argv[1]) as f:
    for line in f.read('KR.txt').decode().splitlines():
        a=line.split('\t')
        if a[7] not in ('ADM2','ADM3','ADM4','PRK','MUS','STDM','ZOO','TMPL','PAL','MALL','AIRP','AMTH'): continue
        ko=[x for x in a[3].split(',') if re.fullmatch(r'[가-힣0-9 ·()\-]+',x)]
        if ko: print('\t'.join([a[4],a[5],a[7],ko[0]]))
