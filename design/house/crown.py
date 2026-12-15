import math
# Flower crown in Mochi's 200-unit space: a vine over the top of the head, leaves, five flowers.
def vine(t): return (50+100*t, 58-88*t+88*t*t)
def ang(t): return math.degrees(math.atan2(-88+176*t, 100))
FLOWERS = [  # t, petal radius, petal distance, petal colour, petal edge, centre colour, turn
  (0.12, 5.0, 5.4, '#FFD66B', '#E8A93A', '#F08A3C', 8),
  (0.31, 5.6, 6.0, '#FFFFFF', '#F2B8CC', '#FFC93D', -10),
  (0.50, 7.0, 7.6, '#FF8FB1', '#E8668F', '#FFD66B', 0),
  (0.69, 5.6, 6.0, '#FFFFFF', '#F2B8CC', '#FFC93D', 14),
  (0.88, 5.0, 5.4, '#FFD66B', '#E8A93A', '#F08A3C', -6),
]
LEAVES = [(0.02, 0), (0.215, 8.5), (0.405, 9), (0.595, 9), (0.785, 8.5), (0.98, 0)]
def flower_pts():
    out=[]
    for t,pr,pd,pc,pe,cc,turn in FLOWERS:
        x,y=vine(t); y-=2.5
        petals=[(x+pd*math.cos(math.radians(-90+turn+72*i)), y+pd*math.sin(math.radians(-90+turn+72*i))) for i in range(5)]
        out.append((x,y,pr,pc,pe,cc,petals))
    return out
def leaf_pts():
    out=[]
    for t,off in LEAVES:
        x,y=vine(t); a=ang(t)
        # leaves peek out from between the flowers, pointing away from the head
        nx,ny=math.sin(math.radians(a)),-math.cos(math.radians(a))
        if off==0:  # the two ends: along the vine, outwards
            d=-1 if t<0.5 else 1
            out.append((x+d*4*math.cos(math.radians(a)), y+d*4*math.sin(math.radians(a))+2, a))
        else:
            out.append((x+nx*off, y+ny*off, a+90))
    return out
def svg():
    s=['<path d="M50 58Q100 14 150 58" stroke="#4FA872" stroke-width="3.4" fill="none" stroke-linecap="round"/>']
    for i,(x,y,a) in enumerate(leaf_pts()):
        tip = 0
        s.append(f'<ellipse cx="{x:.1f}" cy="{y:.1f}" rx="7.2" ry="3.3" transform="rotate({a+tip:.1f} {x:.1f} {y:.1f})" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/>')
    for x,y,pr,pc,pe,cc,petals in flower_pts():
        for px,py in petals:
            s.append(f'<circle cx="{px:.1f}" cy="{py:.1f}" r="{pr}" fill="{pc}" stroke="{pe}" stroke-width="1.3"/>')
        s.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{pr*0.62:.1f}" fill="{cc}"/>')
        s.append(f'<circle cx="{x-pr*0.18:.1f}" cy="{y-pr*0.2:.1f}" r="{pr*0.2:.1f}" fill="#FFFFFF" opacity="0.7"/>')
    return ''.join(s)
def kotlin():
    L=[]
    for i,(x,y,a) in enumerate(leaf_pts()):
        tip = 0
        L.append(f'floatArrayOf({x:.1f}f, {y:.1f}f, {a+tip:.1f}f)')
    F=[]
    for x,y,pr,pc,pe,cc,petals in flower_pts():
        pts=', '.join(f'{px:.1f}f, {py:.1f}f' for px,py in petals)
        F.append(f'Flower({x:.1f}f, {y:.1f}f, {pr}f, "{pc}", "{pe}", "{cc}", floatArrayOf({pts}))')
    return L,F
if __name__=='__main__':
    print(svg()); L,F=kotlin(); print('\n'.join(L)); print('\n'.join(F))
