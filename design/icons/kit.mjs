// Kit de cristal para los iconos: cada src/NN-nombre.mjs exporta un icono y esto lo convierte en SVG.

const n = x => +(+x).toFixed(3)

// ---------- formas (devuelven datos de path, en unidades del lienzo de 108) ----------
export const circle = (x, y, r) => `M${n(x - r)},${n(y)}a${n(r)},${n(r)} 0 1,0 ${n(2 * r)},0a${n(r)},${n(r)} 0 1,0 ${n(-2 * r)},0Z`
export const ellipse = (x, y, rx, ry) => `M${n(x - rx)},${n(y)}a${n(rx)},${n(ry)} 0 1,0 ${n(2 * rx)},0a${n(rx)},${n(ry)} 0 1,0 ${n(-2 * rx)},0Z`
export const rrect = (x, y, w, h, r) => { r = Math.min(r, w / 2, h / 2); return `M${n(x + r)},${n(y)}h${n(w - 2 * r)}a${n(r)},${n(r)} 0 0 1 ${n(r)},${n(r)}v${n(h - 2 * r)}a${n(r)},${n(r)} 0 0 1 ${n(-r)},${n(r)}h${n(-(w - 2 * r))}a${n(r)},${n(r)} 0 0 1 ${n(-r)},${n(-r)}v${n(-(h - 2 * r))}a${n(r)},${n(r)} 0 0 1 ${n(r)},${n(-r)}Z` }
// polígono con las esquinas redondeadas: puntos [x, y] o [x, y, radio]
export const poly = (pts, r = 3) => pts.map((p, i) => {
  const a = pts[(i + pts.length - 1) % pts.length], b = pts[(i + 1) % pts.length]
  const u = [a[0] - p[0], a[1] - p[1]], v = [b[0] - p[0], b[1] - p[1]], lu = Math.hypot(...u), lv = Math.hypot(...v)
  const ang = Math.acos((u[0] * v[0] + u[1] * v[1]) / lu / lv), R = p[2] ?? r
  const d = Math.min(R / Math.tan(ang / 2), lu / 2, lv / 2), rr = d * Math.tan(ang / 2)
  const sweep = u[0] * v[1] - u[1] * v[0] < 0 ? 1 : 0
  return `${i ? 'L' : 'M'}${n(p[0] + u[0] / lu * d)},${n(p[1] + u[1] / lu * d)}A${n(rr)},${n(rr)} 0 0 ${sweep} ${n(p[0] + v[0] / lv * d)},${n(p[1] + v[1] / lv * d)}`
}).join('') + 'Z'
// curva suave que pasa por los puntos (Catmull-Rom)
export const smooth = (pts, closed = false) => {
  const at = i => closed ? pts[(i + pts.length) % pts.length] : pts[Math.max(0, Math.min(pts.length - 1, i))]
  let d = `M${n(pts[0][0])},${n(pts[0][1])}`
  for (let i = 0; i < pts.length - (closed ? 0 : 1); i++) {
    const [a, b, c, e] = [at(i - 1), at(i), at(i + 1), at(i + 2)]
    d += `C${n(b[0] + (c[0] - a[0]) / 6)},${n(b[1] + (c[1] - a[1]) / 6)} ${n(c[0] - (e[0] - b[0]) / 6)},${n(c[1] - (e[1] - b[1]) / 6)} ${n(c[0])},${n(c[1])}`
  }
  return d + (closed ? 'Z' : '')
}
export const polar = (x, y, r, deg) => [x + r * Math.cos(deg * Math.PI / 180), y + r * Math.sin(deg * Math.PI / 180)]

// ---------- icono ----------
export function icon({ name, idea }) {
  const defs = [], layers = []
  let bg = '', mono = '', ids = 0
  const id = p => `${p}${++ids}`
  const c = {
    name, idea,
    // degradado: linear([x1,y1,x2,y2], [[pos, color, opacidad?], …]) → url(#…) para usar en fill/stroke
    linear([x1, y1, x2, y2], stops) { const i = id('l'); defs.push(`<linearGradient id="${i}" gradientUnits="userSpaceOnUse" x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}">${st(stops)}</linearGradient>`); return `url(#${i})` },
    radial([x, y, r, fx = x, fy = y], stops) { const i = id('r'); defs.push(`<radialGradient id="${i}" gradientUnits="userSpaceOnUse" cx="${x}" cy="${y}" r="${r}" fx="${fx}" fy="${fy}">${st(stops)}</radialGradient>`); return `url(#${i})` },
    // desenfoque: <g filter="${c.blur(4)}">
    blur(s) { const i = id('b'); defs.push(`<filter id="${i}" filterUnits="userSpaceOnUse" x="-30" y="-30" width="168" height="168" color-interpolation-filters="sRGB"><feGaussianBlur stdDeviation="${s}"/></filter>`); return `url(#${i})` },
    clip(d, rule = 'nonzero') { const i = id('c'); defs.push(`<clipPath id="${i}"><path d="${d}" clip-rule="${rule}"/></clipPath>`); return `url(#${i})` },
    mask(svg) { const i = id('k'); defs.push(`<mask id="${i}" maskUnits="userSpaceOnUse" x="-10" y="-10" width="128" height="128">${svg}</mask>`); return `url(#${i})` },
    def(svg) { defs.push(svg) },
    // fondo opaco, a sangre en los 108
    bg(svg) { bg += svg },
    // capa de figura normal, sin cristal. Devuelve su id
    add(svg) { const i = id('capa'); layers.push({ i, svg: `<g id="${i}">${svg}</g>` }); return i },
    // cristal: refracta de verdad lo que tiene debajo (fondo + capas anteriores)
    //   shape  datos de path (con huecos: rule 'evenodd') o un fragmento SVG blanco (vale con stroke)
    glass(shape, o = {}) {
      const { rule = 'nonzero', zoom = 1.12, at = [54, 54], shift = [0, 0], frost = 0, bend = 12, depth = 3, disp = .08,
        tint = '#fff', tintOpacity = .12, hi = .95, lo = .55, rim = .7, light = [1, 1], glow = .3, glowColor = '#fff', glowSize = 2.2,
        shade = .12, shadeColor = '#000', edge = 0, edgeColor = '#000', shadow = {}, over, inside = '', opacity = 1 } = o
      const s = shape.trim().startsWith('<') ? shape : `<path d="${shape}" fill="#fff" fill-rule="${rule}"/>`
      const m = id('m'), f = id('g'), i = id('cristal'), e = n(depth * .8)
      const ch = (k, r) => `<feDisplacementMap in="SourceGraphic" in2="map" scale="${n(bend * k)}" xChannelSelector="R" yChannelSelector="G" result="d${r}"/><feColorMatrix in="d${r}" values="${[0, 1, 2].map(q => q === r ? [0, 1, 2].map(z => z === r ? 1 : 0).join(' ') + ' 0 0' : '0 0 0 0 0').join(' ')} 0 0 0 1 0" result="c${r}"/>`
      const flood = (col, op, inn, res) => `<feFlood flood-color="${col}" flood-opacity="${n(op)}"/><feComposite operator="in" in2="${inn}" result="${res}"/>`
      defs.push(`<mask id="${m}" maskUnits="userSpaceOnUse" x="0" y="0" width="108" height="108">${s}</mask>`)
      defs.push(`<filter id="${f}" filterUnits="userSpaceOnUse" x="0" y="0" width="108" height="108" color-interpolation-filters="sRGB">
<feColorMatrix in="SourceGraphic" values="0 0 0 1 0 0 0 0 1 0 0 0 0 1 0 0 0 0 0 1"/><feGaussianBlur stdDeviation="${n(depth)}" result="h"/>
<feOffset in="h" dx="${-e}" result="xa"/><feOffset in="h" dx="${e}"/><feColorMatrix values="-1 0 0 0 1 -1 0 0 0 1 -1 0 0 0 1 0 0 0 0 1" result="xb"/><feComposite in="xa" in2="xb" operator="arithmetic" k1="0" k2=".5" k3=".5" k4="0"/><feColorMatrix values="1 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 1" result="mx"/>
<feOffset in="h" dy="${-e}" result="ya"/><feOffset in="h" dy="${e}"/><feColorMatrix values="-1 0 0 0 1 -1 0 0 0 1 -1 0 0 0 1 0 0 0 0 1" result="yb"/><feComposite in="ya" in2="yb" operator="arithmetic" k1="0" k2=".5" k3=".5" k4="0"/><feColorMatrix values="0 0 0 0 0 1 0 0 0 0 0 0 0 0 0 0 0 0 0 1" result="my"/>
<feComposite in="mx" in2="my" operator="arithmetic" k1="0" k2="1" k3="1" k4="0" result="map"/>
${ch(1 - disp, 0)}${ch(1, 1)}${ch(1 + disp, 2)}
<feComposite in="c0" in2="c1" operator="arithmetic" k1="0" k2="1" k3="1" k4="0"/><feComposite in2="c2" operator="arithmetic" k1="0" k2="1" k3="1" k4="0"/><feGaussianBlur stdDeviation=".14"/><feComposite operator="in" in2="SourceAlpha" result="lente"/>
<feGaussianBlur in="SourceAlpha" stdDeviation="${glowSize}" result="ab"/><feComposite in="SourceAlpha" in2="ab" operator="out" result="borde"/>${flood(glowColor, glow * 2, 'borde', 'brillo')}
<feOffset in="ab" dx="${n(-light[0] * 1.2)}" dy="${n(-light[1] * 1.8)}" result="abo"/><feComposite in="SourceAlpha" in2="abo" operator="out" result="bajo"/>${flood(shadeColor, shade * 1.6, 'bajo', 'sombra')}
<feOffset in="SourceAlpha" dx="${n(light[0] * rim)}" dy="${n(light[1] * rim)}" result="o1"/><feComposite in="SourceAlpha" in2="o1" operator="out"/><feGaussianBlur stdDeviation=".12" result="f1"/>${flood('#fff', hi, 'f1', 'canto1')}
<feOffset in="SourceAlpha" dx="${n(-light[0] * rim * .8)}" dy="${n(-light[1] * rim * .8)}" result="o2"/><feComposite in="SourceAlpha" in2="o2" operator="out"/><feGaussianBlur stdDeviation=".12" result="f2"/>${flood('#fff', lo, 'f2', 'canto2')}
${edge ? `<feGaussianBlur in="SourceAlpha" stdDeviation=".45" result="fa"/><feComposite in="SourceAlpha" in2="fa" operator="out" result="fb"/>${flood(edgeColor, edge * 2, 'fb', 'filo')}` : ''}
<feMerge><feMergeNode in="lente"/><feMergeNode in="sombra"/><feMergeNode in="brillo"/>${edge ? '<feMergeNode in="filo"/>' : ''}<feMergeNode in="canto2"/><feMergeNode in="canto1"/></feMerge><feComposite operator="in" in2="SourceAlpha"/></filter>`)
      let sh = ''
      if (shadow) {
        const { color = '#000', opacity: so = .3, dy = 2, dx = 0, blur = 2.5 } = shadow, sf = id('s')
        defs.push(`<filter id="${sf}" filterUnits="userSpaceOnUse" x="-10" y="-10" width="128" height="128" color-interpolation-filters="sRGB"><feGaussianBlur in="SourceAlpha" stdDeviation="${blur}"/><feOffset dx="${dx}" dy="${dy}" result="q"/><feFlood flood-color="${color}" flood-opacity="${so}"/><feComposite operator="in" in2="q"/></filter>`)
        sh = `<g filter="url(#${sf})">${s}</g>`
      }
      const under = ['fondo', ...(over ?? layers.map(l => l.i))].map(u => `<use href="#${u}"/>`).join('')
      const back = `<g transform="translate(${n(at[0] + shift[0])} ${n(at[1] + shift[1])}) scale(${zoom}) translate(${-at[0]} ${-at[1]})">${under}</g>`
      layers.push({ i, svg: `<g id="${i}"${opacity < 1 ? ` opacity="${opacity}"` : ''}>${sh}<g filter="url(#${f})"><g mask="url(#${m})">${frost ? `<g filter="${c.blur(frost)}">${back}</g>` : back}<rect width="108" height="108" fill="${tint}" fill-opacity="${tintOpacity}"/>${inside}</g></g></g>` })
      return i
    },
    // versión monocroma: solo path/circle/rect/ellipse blancos, con opacity si hace falta; ni filtros ni máscaras
    mono(svg) { mono += svg },
    svg({ fondo = true, figura = true } = {}) {
      // con use: la figura siempre necesita el fondo definido, aunque no se pinte
      return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="108" height="108">\n<title>${name}</title>\n<defs>\n${defs.join('\n')}\n${fondo ? '' : `<g id="fondo">${bg}</g>`}</defs>\n${fondo ? `<g id="fondo">${bg}</g>` : ''}\n${figura ? `<g id="figura" style="isolation:isolate">\n${layers.map(l => l.svg).join('\n')}\n</g>` : ''}\n</svg>\n`
    },
    monoSvg(color = '#fff') { return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="108" height="108">\n<title>${name} (monocromo)</title>\n<g fill="${color}">${mono}</g>\n</svg>\n` },
  }
  return c
}
const st = stops => stops.map(([o, col, op]) => `<stop offset="${o}" stop-color="${col}"${op == null ? '' : ` stop-opacity="${op}"`}/>`).join('')

// ---------- cristal grueso: dobla hacia fuera, para símbolos grandes sobre un fondo con luz ----------
export const lens = (c, shape, o = {}) => {
  const { bend = 26, depth = 4, disp = .1, zoom = 1, at = [54, 54], shift = [0, 0], under = ['fondo'], frost = 0, inside = '',
    lit = 1.6, litColor = '#fff', out = 1.6, outColor = '#fff', dark = .5, darkColor = '#00108A', line = .55, hi = 1, lo = .7, shadow } = o
  lens.n = (lens.n ?? 0) + 1
  const k = `z${lens.n}`, e = (depth * .8).toFixed(2), H = `<rect x="-20" y="-20" width="148" height="148" fill="#fff" fill-opacity=".5"/>`
  const box = 'filterUnits="userSpaceOnUse" x="-20" y="-20" width="148" height="148" color-interpolation-filters="sRGB"'
  const ch = r => `<feDisplacementMap in="src" in2="map" scale="${(-bend * (1 + (r - 1) * disp)).toFixed(2)}" xChannelSelector="R" yChannelSelector="G"/><feColorMatrix values="${[0, 1, 2].map(q => [0, 1, 2].map(z => z === r && q === r ? 1 : 0).join(' ') + ' 0 0').join(' ')} 0 0 0 0 1" result="c${r}"/>`
  const slope = (dx, dy, r) => `<feOffset in="h" dx="${-dx * e}" dy="${-dy * e}" result="${r}a"/><feOffset in="h" dx="${dx * e}" dy="${dy * e}"/><feColorMatrix values="-1 0 0 0 1 -1 0 0 0 1 -1 0 0 0 1 0 0 0 0 1" result="${r}b"/><feComposite in="${r}a" in2="${r}b" operator="arithmetic" k2=".5" k3=".5"/><feColorMatrix values="${dx ? '1 0 0 0 0 0 0 0 0 0' : '0 0 0 0 0 1 0 0 0 0'} 0 0 0 0 0 0 0 0 0 1" result="${r}"/>`
  const face = (kx, ky, g, col, amt, res) => `<feColorMatrix in="map" values="0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 ${kx * 3.4} ${ky * 3.4} 0 0 ${-(kx + ky) * 1.7}"/><feComponentTransfer result="${res}t"><feFuncA type="gamma" exponent="${g}" amplitude="${amt}"/></feComponentTransfer><feFlood flood-color="${col}"/><feComposite operator="in" in2="${res}t" result="${res}"/>`
  const rim = (d, op, res) => `<feOffset in="sh" dx="${d}" dy="${d}" result="${res}o"/><feComposite in="sh" in2="${res}o" operator="out"/><feGaussianBlur stdDeviation=".13" result="${res}g"/><feFlood flood-color="#fff" flood-opacity="${op}"/><feComposite operator="in" in2="${res}g" result="${res}"/>`
  c.def(`<mask id="${k}m" maskUnits="userSpaceOnUse" x="-20" y="-20" width="148" height="148">${H}${shape}</mask>
<filter id="${k}f" ${box}><feColorMatrix in="SourceGraphic" values="0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 2.008 -1.008" result="sh"/><feColorMatrix in="SourceGraphic" values="1 0 0 0 0 0 1 0 0 0 0 0 1 0 0 0 0 0 0 1" result="src"/>
<feColorMatrix in="sh" values="0 0 0 1 0 0 0 0 1 0 0 0 0 1 0 0 0 0 0 1"/><feGaussianBlur stdDeviation="${depth}" result="h"/>${slope(1, 0, 'mx')}${slope(0, 1, 'my')}<feComposite in="mx" in2="my" operator="arithmetic" k2="1" k3="1" result="map"/>
${[0, 1, 2].map(ch).join('')}<feComposite in="c0" in2="c1" operator="arithmetic" k2="1" k3="1"/><feComposite in2="c2" operator="arithmetic" k2="1" k3="1"/><feGaussianBlur stdDeviation=".16" result="lente"/>
${face(-.7, -.9, 1.2, darkColor, dark, 'dk')}${face(.8, 1, 1.9, litColor, lit, 'lt')}${face(-.9, -.8, 2.6, outColor, out, 'ot')}${rim(line, hi, 'r1')}${rim(-line * .85, lo, 'r2')}
<feMerge><feMergeNode in="lente"/><feMergeNode in="dk"/><feMergeNode in="lt"/><feMergeNode in="ot"/><feMergeNode in="r2"/><feMergeNode in="r1"/></feMerge><feComposite operator="in" in2="sh"/></filter>`)
  let s = ''
  if (shadow) { const { color, opacity, dy = 3, blur = 3 } = shadow; s = `<g filter="${c.blur(blur)}" opacity="${opacity}"><g transform="translate(0 ${dy})">${shape.replaceAll('#fff', color)}</g></g>` }
  const back = `<g transform="translate(${at[0] + shift[0]} ${at[1] + shift[1]}) scale(${zoom}) translate(${-at[0]} ${-at[1]})">${under.map(u => `<use href="#${u}"/>`).join('')}</g>`
  return c.add(`${s}<g filter="url(#${k}f)"><g mask="url(#${k}m)">${frost ? `<g filter="${c.blur(frost)}">${back}</g>` : back}${inside}</g></g>`)
}
