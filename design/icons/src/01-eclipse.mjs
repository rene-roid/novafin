import { icon, circle } from '../kit.mjs'
import { rect, dot } from '../lib.mjs'
const c = icon({ name: 'Eclipse', idea: "Today's icon in thick glass: the dark disc bends the dusk light it is covering." })
const S = [56.4, 51.8, 28.6], D = [52, 55.4, 26.2]
c.bg(`${rect(c.linear([26, 10, 82, 100], [[0, '#2B1F8C'], [.5, '#7A3FC4'], [1, '#FF7EA8']]))}
${dot(66, 42, 34, '#FF9A6A', `opacity=".9" filter="${c.blur(11)}"`)}${dot(...S, '#FFD9A0', `filter="${c.blur(4.5)}"`)}`)
c.add(dot(...S, '#FFE3B0', `filter="${c.blur(1.2)}"`) + dot(...S, c.linear([40, 70, 78, 32], [[0, '#FFC98A'], [.5, '#FFF3D6'], [1, '#FFFFFF']])))
c.glass(circle(...D), { zoom: 1.1, bend: 26, depth: 3.4, disp: .1, tintOpacity: 0, hi: .55, lo: .95, rim: .6, glow: .35, glowColor: '#C9A2FF', glowSize: 2.4, shade: 0,
  inside: `<circle cx="${D[0]}" cy="${D[1]}" r="${D[2] - 1.6}" fill="${c.linear([68, 36, 36, 76], [[0, '#1A1258', .97], [.45, '#2A1A86', .95], [.8, '#5B35C8', .88], [1, '#B25CE8', .8]])}" filter="${c.blur(1.3)}"/>`,
  shadow: { color: '#7A1E6A', opacity: .5, dy: 1.4, blur: 2 } })
c.mono(`<g transform="translate(-3.4 1.6) translate(54 54) scale(.94) translate(-54 -54)"><path d="M41.5,28.9A28.6,28.6 0 1 1 66.8,78.4A28.4,28.4 0 0 0 41.5,28.9Z"/><circle cx="48.6" cy="57.2" r="22.4" opacity=".45"/></g>`)
export default c
