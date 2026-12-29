import { icon, rrect } from '../kit.mjs'
import { rect, dot, play } from '../lib.mjs'
const c = icon({ name: 'Screen', idea: 'A television of green glass, switched on, with a play on the picture.' })
c.bg(`${rect(c.linear([34, 12, 76, 98], [[0, '#C8F53C'], [.5, '#4CD964'], [1, '#0AA88A']]))}${dot(40, 34, 20, '#F2FFA0', `opacity=".8" filter="${c.blur(10)}"`)}`)
const o = { bend: 16, depth: 2.6, tintOpacity: 0, glow: .45, glowColor: '#E8FFF0', shade: 0, hi: 1, lo: .7, rim: .65, shadow: { color: '#04604A', opacity: .55, dy: 2.4, blur: 2.8 } }
c.glass(rrect(40, 72, 28, 6.6, 3.3), { ...o, depth: 1.4, inside: `<rect width="108" height="108" fill="#0A6A5C" opacity=".85"/>` })
c.glass(rrect(24.5, 32, 59, 38, 9.5), { ...o, inside: `<rect width="108" height="108" fill="${c.linear([34, 32, 74, 72], [[0, '#12907A', .9], [1, '#06403F', .95]])}"/><g filter="${c.blur(.5)}"><path d="${rrect(28.6, 36, 50.8, 30, 6)}" fill="${c.linear([30, 36, 78, 68], [[0, '#043C4C'], [.5, '#06806A'], [1, '#2CD68A']])}"/></g>${dot(54, 51, 15, '#7CFFB0', `opacity=".6" filter="${c.blur(6)}"`)}` })
c.glass(play(52.4, 51, 8.6, 5.6), { over: [], bend: 8, depth: 1.7, tintOpacity: 0, glow: .5, shade: 0, inside: `<rect width="108" height="108" fill="${c.linear([48, 42, 58, 62], [[0, '#FFFFFF'], [1, '#D2FFC8']])}"/>`, shadow: { color: '#5CFF9A', opacity: .8, dy: 0, blur: 3 } })
const d = play(52.2, 51, 11, 0).match(/ d="([^"]+)"/)[1]
c.mono(`<path fill-rule="evenodd" d="${rrect(24.5, 32, 59, 38, 9.5)}${d}"/><path d="${rrect(40, 73, 28, 5.6, 2.8)}"/>`)
export default c
