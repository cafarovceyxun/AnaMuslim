import sys,json,sqlite3
sys.path.insert(0,'/Users/macbook/Desktop/AnaMuslim/tools/muheymin-tr')
from lib import *
db=sys.argv[1]
H={h['id']:h for h in load()['hadiths']};rev=(OUT/'reviewed.txt').read_text().split()
c=sqlite3.connect(db);n=0
for name in rev:
  for i,r in parse((OUT/'tr'/f'{name}.txt').read_text()).items():
    h=H[i];src=r.get('src') or (source_auto(h['source']) or h['source'])
    n+=c.execute("update hadiths set text_az=?, source=?, note=? where id=?",(r['text'],src,r.get('note') or h['note'],i)).rowcount
c.commit();c.execute('pragma wal_checkpoint(truncate)');print('yenilənən',n)
