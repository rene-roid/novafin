import { icon } from '../kit.mjs'
import { rect, curtain, line, play } from '../lib.mjs'
const c = icon({ name: 'Aurora play', idea: 'A blue and violet aurora bends as it passes behind a big play of frosted glass.' })
const edge = x => 62 - .34 * (x - 54) - 7 * Math.sin((x - 47) / 14)
const st = [[0, '#A8FFF9'], [.1, '#11E9F4'], [.34, '#1B7DFB'], [.65, '#8E3BFF'], [1, '#C42EFF', 0]]
const cur = curtain(c, edge, 44, st)
c.bg(`${rect(c.linear([38, 14, 78, 94], [[0, '#35249A'], [.5, '#191660'], [1, '#2A2A92']]))}<g filter="${c.blur(4)}">${cur}</g><g filter="${c.blur(.9)}" opacity=".7">${cur}</g>
<path d="${line(edge)}" fill="none" stroke="#8CFBFF" stroke-width="1.4" opacity=".85" filter="${c.blur(.9)}"/>`)
const P = play(50.4, 54, 21.6, 13), up = x => edge(x) + 12
const pastel = curtain(c, up, 50, [[0, '#4FF0FF'], [.2, '#5CC8FF'], [.45, '#8F9CFF'], [.75, '#C79BFF', .8], [1, '#E8C4FF', 0]])
c.glass(P, { shift: [0, 7], bend: 16, depth: 2.6, tintOpacity: 0, glow: .5, glowColor: '#D0FAFF', glowSize: 1.6, shade: .18, shadeColor: '#4B1DCC', rim: .65, hi: 1, lo: .75,
  inside: `<rect width="108" height="108" fill="${c.linear([46, 26, 58, 84], [[0, '#FFFFFF', .96], [.36, '#E4F2FF', .84], [.7, '#8FD0FF', .6], [1, '#8FF4FF', .8]])}"/><g filter="${c.blur(1.8)}" opacity=".55">${pastel}</g>`,
  shadow: { color: '#08043F', opacity: .8, dy: 2.8, blur: 2.8 } })
c.mono(P)
export default c
