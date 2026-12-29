import { icon, lens } from '../kit.mjs'
import { rect, dot, play } from '../lib.mjs'
const c = icon({ name: 'Pearl', idea: 'The dusk of the current icon, poured into a play on white.' })
c.bg(`${rect(c.linear([40, 12, 68, 98], [[0, '#FFFFFF'], [.6, '#F4F1FC'], [1, '#DDE2FA']]))}${dot(66, 78, 20, '#FFC2DC', `opacity=".7" filter="${c.blur(11)}"`)}`)
c.def(`<g id="dusk">${rect(c.linear([38, 28, 62, 86], [[0, '#2B1F8C'], [.35, '#7A3FD8'], [.62, '#FF4FA0'], [.82, '#FF8A7A'], [1, '#FFB46A']]))}<g filter="${c.blur(3)}"><path d="M-20,80C20,74 40,62 60,58S100,46 128,30V44C100,60 80,64 62,70S20,86 -20,92Z" fill="#FF9AD0" opacity=".7"/></g></g>`)
const P = play(50.4, 54, 21.4, 14, 8)
lens(c, P, { under: ['dusk'], bend: 40, depth: 2.7, lit: .35, out: .4, dark: 0, darkColor: '#3A0A8A', line: .6, outColor: '#FFF2E0', hi: .85, lo: .8, shadow: { color: '#8A3CB8', opacity: .45, dy: 3.4, blur: 3.4 } })
c.mono(P)
export default c
