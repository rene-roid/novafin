// Shapes and light shared by several icons.
import { polar, smooth } from './kit.mjs'
const f = v => v.toFixed(2)

// play with barely curved sides and round corners; w is the corner diameter. An SVG fragment, for c.glass, lens and c.mono
export const play = (x, y, R, w, bow = 9) => {
  const v = [0, 120, 240].map(a => polar(x, y, R, a).map(f).join()), B = R * bow
  return `<path d="M${v[0]}A${f(B)},${f(B)} 0 0 1 ${v[1]}A${f(B)},${f(B)} 0 0 1 ${v[2]}A${f(B)},${f(B)} 0 0 1 ${v[0]}Z" fill="#fff" stroke="#fff" stroke-width="${w}" stroke-linejoin="round"/>`
}
// aurora curtain hanging upwards from the line edge(x)
export const curtain = (c, edge, H, stops, { skew = -9, step = 1.2, seed = 0 } = {}) => {
  const g = c.linear([0, 0, 0, -H], stops)
  let s = ''
  for (let x = -16; x < 124; x += step) {
    const k = .8 + .22 * Math.sin(.27 * x + seed) + .1 * Math.cos(x * .73 + seed) + .1 * Math.sin(x * .17 + seed * 2)
    s += `<path transform="translate(${f(x)} ${f(edge(x))}) skewX(${skew}) scale(1 ${f(k)})" d="M-1.1 0H1.1V${-H}H-1.1Z" opacity="${f(Math.min(1, .2 + .5 * k))}" fill="${g}"/>`
  }
  return s
}
export const line = edge => smooth(Array.from({ length: 29 }, (_, i) => [5 * i - 16, edge(5 * i - 16)]))
export const rect = fill => `<rect x="-20" y="-20" width="148" height="148" fill="${fill}"/>`
export const dot = (x, y, r, fill, extra = '') => `<circle cx="${x}" cy="${y}" r="${r}" fill="${fill}" ${extra}/>`
