import struct, zlib, os

OUT = "src/main/resources/assets/abilitycraft/textures/gui/icons"
S = 32

def png(path, pixels):
    raw = b''
    for row in pixels:
        raw += b'\x00' + bytes(b for px in row for b in px)
    def chunk(tag, data):
        c = struct.pack('>I', len(data)) + tag + data
        return c + struct.pack('>I', zlib.crc32(tag + data) & 0xffffffff)
    ihdr = struct.pack('>IIBBBBB', S, S, 8, 6, 0, 0, 0)
    data = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', ihdr) + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b'')
    with open(path, 'wb') as f:
        f.write(data)

def blank():
    return [[(0,0,0,0)]*S for _ in range(S)]

def px(g, x, y, c):
    if 0 <= x < S and 0 <= y < S:
        g[y][x] = c

def rect(g, x0, y0, x1, y1, c):
    for y in range(y0, y1+1):
        for x in range(x0, x1+1):
            px(g, x, y, c)

def outline(g, c):
    for i in range(S):
        px(g, i, 0, c); px(g, i, S-1, c); px(g, 0, i, c); px(g, S-1, i, c)

def hl(c, f):
    return (min(255,int(c[0]*f)), min(255,int(c[1]*f)), min(255,int(c[2]*f)), 255)

def dark(c, f):
    return (int(c[0]*f), int(c[1]*f), int(c[2]*f), 255)

def shade(g, x0, y0, x1, y1, c):
    rect(g, x0, y0, x1, y1, dark(c, 0.55))
    rect(g, x0+1, y0+1, x1-1, y1-1, c)
    rect(g, x0+2, y0+2, x1-3, y1-3, dark(c, 0.8))

def save(name, g, base):
    outline(g, dark(base, 0.45))
    png(os.path.join(OUT, name + '.png'), g)
    print('wrote', name)

# STRIKE: fist + impact star (strong outlines for contrast)
c = (0xE8, 0xEC, 0xFF, 255)
o = dark(c, 0.35)
g = blank()
# fist: filled block with dark outline
rect(g, 3, 12, 13, 23, o)
rect(g, 4, 13, 12, 22, c)
rect(g, 5, 14, 11, 21, dark(c, 0.75))
# knuckle lines
rect(g, 5, 15, 11, 16, c)
rect(g, 5, 18, 11, 19, c)
# impact star: dark border, light fill
star = [(18,2),(18,3),(17,4),(19,4),(16,5),(20,5),(15,6),(21,6),
        (14,7),(22,7),(13,8),(23,8),(12,9),(24,9),(11,10),(25,10),
        (10,11),(26,11),(10,12),(26,12),(10,13),(26,13),(10,14),(26,14),
        (10,15),(26,15),(11,16),(25,16),(12,17),(24,17),(13,18),(23,18),
        (14,19),(22,19),(15,20),(21,20),(16,21),(20,21),(17,22),(19,22),(18,23)]
for (x, y) in star:
    px(g, x, y, o)
for (x, y) in [(12,11),(13,11),(14,11),(15,11),(21,11),(22,11),(23,11),(24,11),
               (12,12),(13,12),(14,12),(15,12),(21,12),(22,12),(23,12),(24,12),
               (12,13),(13,13),(14,13),(15,13),(21,13),(22,13),(23,13),(24,13),
               (12,14),(13,14),(14,14),(15,14),(21,14),(22,14),(23,14),(24,14),
               (17,9),(18,9),(19,9),(17,10),(18,10),(19,10),(17,11),(18,11),(19,11),
               (17,12),(18,12),(19,12),(17,13),(18,13),(19,13),(17,16),(18,16),(19,16)]:
    px(g, x, y, c)
for (x, y) in [(17,14),(18,14),(19,14),(17,15),(18,15),(19,15)]:
    px(g, x, y, o)
# shockwave arcs below
rect(g, 16, 25, 20, 26, o)
rect(g, 17, 25, 19, 25, c)
save('strike', g, c)

# PUSH: arrow from fist pushing outward
c = (0xFF, 0x5A, 0x5A, 255)
g = blank()
shade(g, 4, 12, 10, 20, c)
# arrow
rect(g, 13, 14, 22, 18, c)
rect(g, 23, 12, 25, 20, c)
rect(g, 26, 14, 28, 18, c)
# speed lines
rect(g, 13, 8, 20, 9, hl(c, 0.8))
rect(g, 13, 23, 20, 24, hl(c, 0.8))
save('push', g, c)

# PULL: arrow pointing inward to a core
c = (0xB0, 0x6A, 0xE0, 255)
g = blank()
# center orb
shade(g, 12, 12, 19, 19, c)
# inward arrows (left and right)
rect(g, 2, 14, 6, 17, c); px(g, 7, 13, c); px(g, 7, 14, c); px(g, 7, 15, c); px(g, 7, 16, c); px(g, 7, 17, c); px(g, 7, 18, c)
rect(g, 25, 14, 29, 17, c); px(g, 24, 13, c); px(g, 24, 14, c); px(g, 24, 15, c); px(g, 24, 16, c); px(g, 24, 17, c); px(g, 24, 18, c)
# up and down arrows
rect(g, 14, 2, 17, 6, c); px(g, 13, 7, c); px(g, 14, 7, c); px(g, 15, 7, c); px(g, 16, 7, c); px(g, 17, 7, c); px(g, 18, 7, c)
rect(g, 14, 25, 17, 29, c); px(g, 13, 24, c); px(g, 14, 24, c); px(g, 15, 24, c); px(g, 16, 24, c); px(g, 17, 24, c); px(g, 18, 24, c)
save('pull', g, c)

# SELF: shield/person silhouette
c = (0x66, 0xE0, 0xA0, 255)
g = blank()
# head
rect(g, 13, 4, 18, 9, c)
# body
rect(g, 11, 11, 20, 20, c)
rect(g, 13, 21, 18, 27, c)
# aura ring
px(g, 8, 6, hl(c, 0.8)); px(g, 23, 6, hl(c, 0.8))
px(g, 6, 13, hl(c, 0.8)); px(g, 25, 13, hl(c, 0.8))
px(g, 6, 20, hl(c, 0.8)); px(g, 25, 20, hl(c, 0.8))
px(g, 8, 26, hl(c, 0.8)); px(g, 23, 26, hl(c, 0.8))
save('self', g, c)

# ZONE: circle area with radial mark
c = (0xE0, 0x5A, 0xBE, 255)
g = blank()
# ring
ring = [
 (12,2),(19,2),(9,4),(22,4),(7,7),(24,7),(5,9),(26,9),(4,12),(27,12),
 (4,19),(27,19),(5,22),(26,22),(7,24),(24,24),(9,26),(22,26),(12,29),(19,29),
 (2,12),(2,19),(29,12),(29,19),(3,9),(3,22),(28,9),(28,22),
 (5,7),(26,7),(5,24),(26,24),(9,3),(22,3),(9,28),(22,28),
]
for (x, y) in ring:
    px(g, x, y, c)
px(g, 3, 10, c); px(g, 3, 21, c); px(g, 28, 10, c); px(g, 28, 21, c)
px(g, 10, 3, c); px(g, 21, 3, c); px(g, 10, 28, c); px(g, 21, 28, c)
# inner target
shade(g, 12, 12, 19, 19, c)
save('zone', g, c)

# SPACE: portal (square frame with inner glow)
c = (0x7A, 0x6A, 0xFF, 255)
g = blank()
shade(g, 3, 3, 28, 28, c)
rect(g, 6, 6, 25, 25, dark(c, 0.5))
rect(g, 9, 9, 22, 22, c)
rect(g, 12, 12, 19, 19, dark(c, 0.5))
rect(g, 14, 14, 17, 17, hl(c, 1.2))
# corner ticks outside
px(g, 1, 1, c); px(g, 30, 1, c); px(g, 1, 30, c); px(g, 30, 30, c)
save('space', g, c)
