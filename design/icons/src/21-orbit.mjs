import { icon, lens, circle, ellipse } from '../kit.mjs'

const c = icon({ name: 'Orbit', idea: 'A tilted belt of light passes behind a glass planet and reappears across its face.' })
const pane = (fill, opacity = 1) => `<rect x="-20" y="-20" width="148" height="148" fill="${fill}" opacity="${opacity}"/>`
const path = (d, fill = '#fff') => `<path d="${d}" fill="${fill}" fill-rule="evenodd"/>`
const wash = (x, y, r, color, strength = 1) => pane(c.radial([x, y, r], [[0, color, strength], [1, color, 0]]))
const silk = (d, color, blur, opacity = 1) => `<g filter="${c.blur(blur)}" opacity="${opacity}">${path(d, color)}</g>`
const lin = (points, ...colors) => c.linear(points, colors.map((color, i) => [i / (colors.length - 1), color]))

const beam = 'M-10 77C21 73 35 60 51 59S74 56 119 17L122 35C101 54 84 63 58 67S14 92 -10 87Z'
c.bg(pane(lin([31, 16, 73, 94], '#211368', '#090e40')) +
  wash(55, 53, 41, '#4134ff') + silk(beam, '#008bff', 7, .8) + silk(beam, '#00fbe3', 1.4, .72) + silk('M-8 81Q24 65 54 62T120 22L120 26Q79 67 54 65T-8 84Z', '#8affef', 1, .64))

const globe = circle(54, 54, 22)
const belt = 'M22 54C22 45 39 42 54 42S86 45 86 54S69 67 54 67S22 63 22 54Z' + ellipse(54, 52.3, 26, 6.7)
const tilt = d => `<g transform="rotate(-28 54 54)">${path(d)}</g>`
const ring = tilt(belt)
const enamel = pane(lin([54, 28, 54, 67], '#ab74ff', '#ffd6fb', '#83ffff'), .78)
const back = lens(c, ring, { inside: enamel, bend: 14, depth: 1.4, lit: .75, out: .7, dark: .2 })
lens(c, path(globe), {
  bend: 42, depth: 2.45, disp: .025, zoom: 1.08, shift: [0, -7],
  lit: .69, out: .7, outColor: '#76fdff', darkColor: '#160869', dark: .38, line: .6,
  shadow: { color: '#160869', opacity: .63, dy: 2.5, blur: 2.6 },
  inside: pane(c.linear([48, 30, 61, 77], [[0, '#f4edff', .92], [.36, '#987cff', .51], [.66, '#16c9ff', .28], [1, '#007aff', .75]]))
})
c.add(`<g transform="rotate(-28 54 54)" clip-path="${c.clip(globe)}"><path d="M25 57Q54 73 83 57" fill="none" stroke="#04108c" stroke-width="8" opacity=".8" filter="${c.blur(2)}"/></g>`)
c.add(`<g transform="rotate(-28 54 54)" clip-path="${c.clip('M20 53H88V70H20Z')}"><use transform="rotate(28 54 54)" href="#${back}"/></g>`)
c.mono(tilt(belt) + tilt('M32 54A22 22 0 0 1 76 54Q54 59 32 54Z M36 67Q54 72 72 67A22 22 0 0 1 36 67Z'))
export default c
