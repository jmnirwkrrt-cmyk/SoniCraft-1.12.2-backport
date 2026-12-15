from pathlib import Path
import zipfile,hashlib
r=Path(__file__).resolve().parent;base=r.parent/'p48/release/sonicraft-legacy-1.12.2-0.1.27-p48-population.jar';out=r/'release/SoniCraft_P49_SOURCE.zip'
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
 for name in ['README.md','README_RU.md','LICENSE.MD']:z.write(r/name,name)
 z.write(base,'baseline/P48.jar');z.writestr('baseline/SHA256.txt',hashlib.sha256(base.read_bytes()).hexdigest()+'  P48.jar\n')
 for f in r.rglob('*'):
  rel=f.relative_to(r)
  if not f.is_file():continue
  if rel.parts[0] in ['src','assets'] or len(rel.parts)==1 and f.suffix in ['.java','.py','.md','.MD','.sh','.json']:z.write(f,'p49/'+rel.as_posix())
 with zipfile.ZipFile(base) as b:
  for n in b.namelist():
   if n.startswith('META-INF/sonicraft-') and not n.endswith('/'):z.writestr('embedded-source/'+n[9:],b.read(n))
with zipfile.ZipFile(out) as z:assert z.testzip() is None
print(out.name,out.stat().st_size)
