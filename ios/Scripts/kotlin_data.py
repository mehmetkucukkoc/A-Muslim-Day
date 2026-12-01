"""A tiny reader for the data literals in the Android Kotlin sources.

It understands what the catalogs are written with: strings (with escapes and simple $templates),
numbers, true/false/null, dotted names (R.string.x), calls Name(args, name = value), listOf(...),
mapOf(a to b, ...), setOf(...), and `when (x) { "a" -> expr ... else -> expr }`.
Calls become {"_call": Name, "args": [...], "kw": {...}}, names become {"_name": "a.b.c"},
`when` becomes {"_when": {"a": expr, ..., "else": expr}}.
"""
import re

TOKEN = re.compile(r'''
    (?P<ws>\s+|//[^\n]*|/\*.*?\*/)
  | (?P<str3>"""(?:.|\n)*?""")
  | (?P<str>"(?:\\.|[^"\\])*")
  | (?P<chr>'(?:\\.|[^'\\])')
  | (?P<num>-?\d+(?:\.\d+)?[fLd]?)
  | (?P<arrow>->)
  | (?P<name>[A-Za-z_][A-Za-z0-9_]*(?:\.[A-Za-z_][A-Za-z0-9_]*)*)
  | (?P<op>[(){}\[\],=+:?<>*!&|])
''', re.X | re.S)


def tokenize(src):
    out = []
    pos = 0
    while pos < len(src):
        m = TOKEN.match(src, pos)
        if not m:
            pos += 1
            continue
        pos = m.end()
        kind = m.lastgroup
        if kind == "ws":
            continue
        out.append((kind, m.group()))
    return out


ESC = {"n": "\n", "t": "\t", "\\": "\\", '"': '"', "'": "'", "$": "$", "r": "\r", "b": "\b"}


def unquote(s):
    if s.startswith('"""'):
        return s[3:-3]
    body = s[1:-1]
    out = []
    i = 0
    while i < len(body):
        c = body[i]
        if c == "\\" and i + 1 < len(body):
            n = body[i + 1]
            if n == "u":
                out.append(chr(int(body[i + 2:i + 6], 16)))
                i += 6
                continue
            out.append(ESC.get(n, n))
            i += 2
            continue
        out.append(c)
        i += 1
    return "".join(out)


class Parser:
    def __init__(self, tokens):
        self.t = tokens
        self.i = 0

    def peek(self, k=0):
        j = self.i + k
        return self.t[j] if j < len(self.t) else (None, None)

    def take(self, value=None):
        tok = self.t[self.i]
        if value is not None and tok[1] != value:
            raise SyntaxError(f"expected {value!r} got {tok!r} at {self.i}: {self.t[max(0,self.i-8):self.i+4]}")
        self.i += 1
        return tok

    def expr(self):
        left = self.primary()
        while True:
            k, v = self.peek()
            if v == "+":
                self.take()
                right = self.primary()
                if isinstance(left, str) and isinstance(right, str):
                    left = left + right
                elif isinstance(left, list) and isinstance(right, list):
                    left = left + right
                else:
                    left = {"_plus": [left, right]}
            elif k == "name" and v == "to":
                self.take()
                left = {"_pair": [left, self.primary()]}
            elif v == "?" and self.peek(1)[1] == ":":
                self.take(); self.take()
                right = self.primary()
                left = left if left is not None else right
            else:
                return left

    def args(self):
        args, kw = [], {}
        self.take("(")
        while self.peek()[1] != ")":
            if self.peek()[0] == "name" and self.peek(1)[1] == "=" and self.peek(2)[1] != "=":
                key = self.take()[1]
                self.take("=")
                kw[key] = self.expr()
            else:
                args.append(self.expr())
            if self.peek()[1] == ",":
                self.take()
        self.take(")")
        return args, kw

    def primary(self):
        k, v = self.peek()
        if k in ("str", "str3"):
            self.take()
            return unquote(v)
        if k == "chr":
            self.take()
            return unquote('"' + v[1:-1] + '"')
        if k == "num":
            self.take()
            v = v.rstrip("fLd")
            return float(v) if "." in v else int(v)
        if v == "(":
            self.take()
            e = self.expr()
            self.take(")")
            return e
        if k == "name":
            self.take()
            if v in ("true", "false"):
                return v == "true"
            if v == "null":
                return None
            if v == "when":
                if self.peek()[1] == "(":
                    self.take("("); self.expr(); self.take(")")
                self.take("{")
                branches = {}
                while self.peek()[1] != "}":
                    keys = [self.expr()]
                    while self.peek()[1] == ",":
                        self.take(); keys.append(self.expr())
                    self.take("->")
                    val = self.expr()
                    for key in keys:
                        branches["else" if isinstance(key, dict) and key.get("_name") == "else" else str(key)] = val
                self.take("}")
                return {"_when": branches}
            if self.peek()[1] == "<":  # generic type args: listOf<String>(...)
                depth = 0
                while True:
                    _, tv = self.take()
                    depth += tv == "<"
                    depth -= tv == ">"
                    if depth == 0:
                        break
            if self.peek()[1] == "(":
                args, kw = self.args()
                base = v.split(".")[-1]
                if base in ("listOf", "mutableListOf", "arrayOf", "setOf", "mutableSetOf", "listOfNotNull"):
                    return args
                if base in ("mapOf", "mutableMapOf", "hashMapOf", "linkedMapOf"):
                    return {str(p["_pair"][0]): p["_pair"][1] for p in args}
                return {"_call": v, "args": args, "kw": kw}
            return {"_name": v}
        raise SyntaxError(f"unexpected {k} {v!r} at {self.i}: {self.t[max(0,self.i-8):self.i+4]}")


def find_value(src, start_pattern):
    """Parses the expression that follows the first match of start_pattern (a regex ending at '=')."""
    m = re.search(start_pattern, src)
    if not m:
        raise KeyError(start_pattern)
    toks = tokenize(src[m.end():])
    p = Parser(toks)
    return p.expr()


def find_body(src, start_pattern):
    """Returns the source of a { ... } block following the match."""
    m = re.search(start_pattern, src)
    i = src.index("{", m.end() - 1)
    depth = 0
    for j in range(i, len(src)):
        if src[j] == "{":
            depth += 1
        elif src[j] == "}":
            depth -= 1
            if depth == 0:
                return src[i + 1:j]
    raise ValueError("unbalanced")
