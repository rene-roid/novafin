// Pasa los iconos de src/ a SVG y a imagen:
//   node build.mjs svg     [nombre…]   escribe svg/NN-nombre.svg y svg/NN-nombre-mono.svg
//   node build.mjs preview [nombre…]   además out/NN-nombre-preview.png, con recortes, tamaño real y monocromo
import { execFile } from 'node:child_process'
import { promisify } from 'node:util'
import { mkdirSync, readdirSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath, pathToFileURL } from 'node:url'

const DIR = dirname(fileURLToPath(import.meta.url))

// ---------- salida ----------
const exec = promisify(execFile)
const run = (bin, args) => exec(bin, args, { encoding: 'buffer', maxBuffer: 1e9, env: { ...process.env, MAGICK_THREAD_LIMIT: '1' } }).then(r => r.stdout)
const o = join(DIR, 'out')
const png = async (svg, name, px) => { writeFileSync(`${o}/${name}.svg`, svg); await run('rsvg-convert', ['-w', px, '-h', px, '-o', `${o}/${name}.png`, `${o}/${name}.svg`]) }
export const load = async names => {
  const files = readdirSync(join(DIR, 'src')).filter(f => f.endsWith('.mjs')).sort()
  const pick = names.length ? files.filter(f => names.some(x => f.replace('.mjs', '') === x || f.startsWith(x + '-'))) : files
  return Promise.all(pick.map(async f => ({ file: f.replace('.mjs', ''), icon: (await import(pathToFileURL(join(DIR, 'src', f)))).default })))
}
// recortes de máscara: Android enseña los 72 centrales de los 108. P: 648 para ir probando, 1296 para la lámina
export const crops = async (file, icon, P = 648) => {
  const big = P * 72 / 108, F = `${o}/${file}`
  mkdirSync(o, { recursive: true })
  // fondo y figura por separado, como los juntará el lanzador
  await Promise.all([png(icon.svg({ figura: false }), `${file}-fondo`, P), png(icon.svg({ fondo: false }), `${file}-figura`, P), png(icon.monoSvg('#fff'), `${file}-mono108`, P)])
  const crop = ['-gravity', 'center', '-crop', `${big}x${big}+0+0`, '+repage']
  const mk = { circulo: `circle ${big / 2 - .5},${big / 2 - .5} ${big / 2 - .5},0`, cuadrado: `roundrectangle 0,0 ${big - 1},${big - 1} ${big * .235},${big * .235}` }
  const cut = d => ['-alpha', 'set', '(', '-size', `${big}x${big}`, 'xc:none', '-fill', 'white', '-draw', d, ')', '-compose', 'DstIn', '-composite', '-depth', '8', '-define', 'png:compression-level=2']
  await Promise.all([
    ...Object.entries(mk).map(([k, d]) => run('magick', [`${F}-fondo.png`, `${F}-figura.png`, '-composite', ...crop, ...cut(d), `${F}-${k}.png`])),
    ...[['monoclaro', '#D7E3F8', '#1B3A6B'], ['monooscuro', '#22324A', '#C3D7FA']].map(([k, back, front]) =>
      run('magick', ['-size', `${P}x${P}`, `xc:${back}`, '(', `${F}-mono108.png`, '-channel', 'RGB', '-fill', front, '-colorize', '100', '+channel', ')', '-composite', ...crop, ...cut(mk.circulo), `${F}-${k}.png`])),
  ])
  const [w, h, x, y] = (await run('magick', [`${F}-mono108.png`, '-alpha', 'extract', '-threshold', '45%', '-format', '%@', 'info:'])).toString().split(/[x+]/).map(Number)
  return { bbox: [x, y, x + w, y + h].map(v => +(v * 108 / P).toFixed(1)) }
}
const cmd = process.argv[1] === fileURLToPath(import.meta.url) && process.argv[2]
const one = async ({ file, icon }) => {
  writeFileSync(join(DIR, 'svg', `${file}.svg`), icon.svg())
  writeFileSync(join(DIR, 'svg', `${file}-mono.svg`), icon.monoSvg())
  if (cmd !== 'preview') return
  const { bbox } = await crops(file, icon), f = k => `${o}/${file}-${k}.png`
  const at = (k, px, x, y) => ['(', f(k), '-filter', 'Lanczos', '-resize', `${px}x${px}`, ')', '-geometry', `+${x}+${y}`, '-composite']
  // izquierda: grande en cuadrado y círculo; derecha: 48 px reales ×1 y ×3 sobre claro y oscuro, y monocromo
  const zoom = (x, y) => ['(', f('circulo'), '-filter', 'Lanczos', '-resize', '48x48', '-filter', 'point', '-resize', '144x144', ')', '-geometry', `+${x}+${y}`, '-composite']
  await run('magick', ['-size', '1500x560', 'xc:#F2F2F7', '-fill', '#101014', '-draw', 'rectangle 1040,280 1500,560', '-fill', '#8E8E93', '-draw', 'rectangle 520,0 1040,560',
    ...at('cuadrado', 480, 20, 40), ...at('circulo', 480, 540, 40),
    ...at('circulo', 48, 1060, 116), ...zoom(1130, 68), ...at('monoclaro', 170, 1300, 55),
    ...at('circulo', 48, 1060, 396), ...zoom(1130, 348), ...at('monooscuro', 170, 1300, 335), '-depth', '8', `${o}/${file}-preview.png`])
  console.log(`${file}: ${o}/${file}-preview.png  silueta mono ${bbox.join(' ')} (zona segura 21…87)`)
}
if (cmd) {
  for (const d of ['svg', 'out']) mkdirSync(join(DIR, d), { recursive: true })
  const todo = await load(process.argv.slice(3))
  await Promise.all([1, 2, 3, 4, 5, 6, 7, 8].map(async () => { while (todo.length) await one(todo.shift()) }))
}
