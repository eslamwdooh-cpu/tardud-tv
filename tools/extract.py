#!/usr/bin/env python3
"""Extract the Tardud prototype's data.ts into a flat asset the Android app reads."""
import re, sys, os

src = open('/tmp/tardud-src/src/data.ts', encoding='utf-8').read()

TOK = re.compile(r"""
    (?P<str>'(?:[^'\\]|\\.)*'|"(?:[^"\\]|\\.)*")
  | (?P<num>-?\d+(?:\.\d+)?)
  | (?P<id>[A-Za-z_$][A-Za-z0-9_$]*)
  | (?P<punct>[\[\]{}():,;=<>|])
""", re.X)

def tokenize(s):
    out = []
    i = 0
    while i < len(s):
        m = TOK.match(s, i)
        if not m:
            i += 1
            continue
        i = m.end()
        if m.lastgroup == 'str':
            raw = m.group('str')[1:-1]
            raw = raw.replace("\\'", "'").replace('\\"', '"').replace('\\n', '\n')
            out.append(('str', raw))
        elif m.lastgroup == 'num':
            out.append(('num', float(m.group('num')) if '.' in m.group('num') else int(m.group('num'))))
        elif m.lastgroup == 'id':
            out.append(('id', m.group('id')))
        else:
            out.append(('p', m.group('punct')))
    return out

toks = tokenize(src)

def parse_value(i):
    k, v = toks[i]
    if k == 'p' and v == '{':
        d = {}
        i += 1
        while not (toks[i][0] == 'p' and toks[i][1] == '}'):
            kk, kv = toks[i]
            key = kv
            i += 1
            assert toks[i] == ('p', ':'), toks[i]
            i += 1
            val, i = parse_value(i)
            d[key] = val
            if toks[i] == ('p', ','):
                i += 1
        return d, i + 1
    if k == 'p' and v == '[':
        a = []
        i += 1
        while not (toks[i][0] == 'p' and toks[i][1] == ']'):
            val, i = parse_value(i)
            a.append(val)
            if toks[i] == ('p', ','):
                i += 1
        return a, i + 1
    if k == 'str':
        return v, i + 1
    if k == 'num':
        return v, i + 1
    if k == 'id':
        if toks[i + 1] == ('p', '('):
            args = []
            i += 2
            while not (toks[i][0] == 'p' and toks[i][1] == ')'):
                val, i = parse_value(i)
                args.append(val)
                if toks[i] == ('p', ','):
                    i += 1
            return ('call', v, args), i + 1
        return ('ref', v), i + 1
    raise SystemExit('bad token %r' % (toks[i],))

consts = {}
i = 0
while i < len(toks):
    k, v = toks[i]
    if k == 'id' and v == 'const':
        name = toks[i + 1][1]
        j = i + 2
        depth = 0
        while j < len(toks):
            kk, vv = toks[j]
            if kk == 'p' and vv in '[{(':
                depth += 1
            elif kk == 'p' and vv in ']})':
                depth -= 1
            elif kk == 'p' and vv == '=' and depth == 0:
                break
            j += 1
        if toks[j + 1][0] == 'p' and toks[j + 1][1] in '[{':
            val, j = parse_value(j + 1)
            consts[name] = val
            i = j
        else:
            i = j + 1
        continue
    i += 1

print('consts:', sorted(consts.keys()), file=sys.stderr)

def imgname(x):
    return x[1] if isinstance(x, tuple) else x

def grad(tone):
    m = re.findall(r'#([0-9A-Fa-f]{6})', tone)
    return m[0].upper(), m[1].upper()

S = '\x01'
lines = []

lines.append('CH')
for c in consts['CH']:
    a, b = grad(c['tone'])
    lines.append(S.join(str(x) for x in [
        c['n'], c['name'], c['grp'], imgname(c['img']), c['logo'], a, b, c['now'], c['next'],
        ('%.2f' % c['p']), ('1' if c.get('fav') else '0')]))

lines.append('ITEMS')
srcs = [('MAR', 'MOVIES_AR'), ('SAR', 'SERIES_AR'), ('MINT', 'MOVIES_INT'),
        ('MIN', 'MOVIES_IN'), ('STR', 'SERIES_TR'), ('SIN', 'SERIES_IN')]
for tag, name in srcs:
    for it in consts[name]:
        seasons = ','.join(str(x) for x in it.get('seasons', []))
        lines.append(S.join([
            tag, it['t'], it['g'], str(it['y']), it['len'], imgname(it['img']), it['r'],
            it['tag'], it['d'], it.get('badge', ''), seasons]))

lines.append('GROUPS')
lines.append(S.join(consts['GROUPS']))

lines.append('KEYS')
lines.append(S.join('ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي'.split(' ')))

lines.append('SETUP')
for f in consts['SETUP_FIELDS']:
    lines.append(S.join(f))

out = '\n'.join(lines) + '\n'
os.makedirs('/tmp/tardud-app/assets', exist_ok=True)
open('/tmp/tardud-app/assets/data.txt', 'w', encoding='utf-8').write(out)
print('wrote %d bytes, %d lines' % (len(out.encode()), len(lines)), file=sys.stderr)
print(out[:600], file=sys.stderr)
