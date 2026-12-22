import re, sys
# rmmethod.py file name1 name2 ... : xóa phương thức (kể cả annotation phía trước) theo tên
f = sys.argv[1]; names = sys.argv[2:]
s = open(f).read()
for n in names:
    while True:
        m = re.search(r'(\n[ \t]*(@[\w.]+(\([^)]*\))?\s*)*)[ \t]*(public|protected|private)[^;{=]*?\b' + n + r'\s*\(', s)
        if not m: break
        i = s.index('{', m.end()); depth = 0; j = i
        # bỏ qua trường hợp là khai báo trừu tượng
        semi = s.find(';', m.end())
        if semi != -1 and semi < i:
            s = s[:m.start()] + s[semi + 1:]; continue
        while True:
            c = s[j]
            if c == '{': depth += 1
            elif c == '}':
                depth -= 1
                if depth == 0: break
            j += 1
        s = s[:m.start()] + s[j + 1:]
open(f, 'w').write(s)
