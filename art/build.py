"""art/*.svg -> 안드로이드 벡터 (path와 circle만 쓴다). 실행: python3 art/build.py"""
import re, pathlib
root = pathlib.Path(__file__).parent.parent
def conv(src, dst, dp):
    s = (root / 'art' / src).read_text()
    w, h = re.search(r'viewBox="0 0 (\S+) (\S+)"', s).groups()
    out = [f'<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="{dp}dp" android:height="{int(dp*float(h)/float(w))}dp" android:viewportWidth="{w}" android:viewportHeight="{h}">']
    for tag, attrs in re.findall(r'<(path|circle) ([^>]*)/>', s):
        a = dict(re.findall(r'(\w+)="([^"]*)"', attrs))
        d = a.get('d')
        if tag == 'circle':
            x, y, r = (float(a[k]) for k in ('cx', 'cy', 'r'))
            d = f'M{x-r:g} {y:g} a{r:g} {r:g} 0 1 0 {2*r:g} 0 a{r:g} {r:g} 0 1 0 {-2*r:g} 0 Z'
        out.append(f'    <path android:fillColor="{a["fill"]}" android:pathData="{d}"/>')
    (root / 'app/src/main/res/drawable' / dst).write_text('\n'.join(out + ['</vector>', '']))
conv('teller.svg', 'teller.xml', 360)
conv('icon.svg', 'ic_launcher_foreground.xml', 108)
