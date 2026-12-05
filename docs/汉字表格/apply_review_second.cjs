const fs = require('fs')
const path = require('path')

const inputFile = process.argv[2]
if (!inputFile) throw Error('用法：node apply_review_second.cjs <第二轮意见 Markdown>')
const dir = __dirname
const lines = fs.readFileSync(path.join(dir, '简繁非一一对应第一轮修订.tsv'), 'utf8').trimEnd().split(/\r?\n/)
const headers = lines.shift().split('\t')
const rows = lines.map(line => Object.fromEntries(line.split('\t').map((value, index) => [headers[index], value])))
const byCharacter = new Map(rows.map(row => [row['原字'], row]))
const reviewedThisRound = new Set()
const reviews = []
const split = value => value ? value.split('、').filter(Boolean) : []
const join = values => [...new Set(values)].join('、')

function removeTraditional(row, value, toVariant) {
  if (!split(row['繁体']).includes(value)) throw Error(`${row['原字']} 的繁体栏没有 ${value}`)
  row['繁体'] = join(split(row['繁体']).filter(item => item !== value))
  if (toVariant) row['异体'] = join([...split(row['异体']), value])
  if (!row['繁体']) throw Error(`${row['原字']} 移除后没有繁体字`)
}

for (const line of fs.readFileSync(inputFile, 'utf8').split(/\r?\n/)) {
  if (!line.startsWith('| ') || line.startsWith('| ---') || line.startsWith('| 原字')) continue
  const cells = line.slice(2, -2).split(' | ').map(value => value.trim().replaceAll('<br>', '\n'))
  if (cells.length !== 6) throw Error(`意见行格式错误：${line}`)
  const [character, decision, simplified, traditional, variant, note] = cells
  const row = byCharacter.get(character)
  if (!row) throw Error(`初筛清单没有 ${character}`)
  reviewedThisRound.add(character)
  row['简体'] = simplified
  row['繁体'] = traditional
  row['异体'] = variant
  row['第二轮意见'] = note.replace(/\s*\n\s*/g, '；').replaceAll('\t', ' ')
  row['审查状态'] = decision === '通过' ? '第二轮通过'
    : decision === '打回' ? '第二轮打回，已按意见修订' : '第二轮待审，保留意见'
  if (decision === '打回') {
    if (character === '坐') {
      removeTraditional(row, '座', false)
      const other = byCharacter.get('座')
      if (other && !reviewedThisRound.has('座')) {
        other['简体'] = '座'; other['繁体'] = '座'; other['异体'] = ''
        other['审查状态'] = '关联已处理（待抽查）'
        other['关联依据'] = '坐：坐和座不建立简繁关系'
      }
    } else if (character === '呆') {
      removeTraditional(row, '待', false)
    } else {
      const variantMatch = note.match(/^(.+?)(?:也是)?(?:\s*yiti|\s*異體|\s*是异体字|\s*认为是异体字)$/i)
      if (variantMatch) removeTraditional(row, variantMatch[1].trim(), true)
      else {
        const unwanted = note.match(/^(.+?)(?:\s*buyao|不要)$/i)
        if (!unwanted) throw Error(`${character} 的打回意见待人工解释：${note}`)
        removeTraditional(row, unwanted[1].trim(), false)
      }
    }
  }
  reviews.push({character, decision, note, simplified: row['简体'], traditional: row['繁体'], variant: row['异体']})
}

// 一个已处理字组的其他写法不再重复作为独立问题；只从同一简体组、且字形
// 本身确在该组的繁体或异体栏中的行继承。明确审核过的行永不被推断覆盖。
const authority = new Map()
for (const row of rows) {
  if (!row['审查状态'].includes('轮通过') && !row['审查状态'].includes('轮打回，已按意见修订')) continue
  const simplified = split(row['简体'])
  if (simplified.length !== 1) continue
  const key = simplified[0]
  const priority = (row['审查状态'].startsWith('第二轮') ? 2 : 0) + (row['原字'] === key ? 1 : 0)
  if (!authority.has(key) || authority.get(key).priority < priority)
    authority.set(key, {row, priority})
}
let linked = 0
for (const row of rows) {
  if (reviewedThisRound.has(row['原字']) || row['审查状态'].startsWith('第一轮')
      || row['审查状态'].startsWith('第二轮') || row['审查状态'].startsWith('关联已处理')) continue
  const sourceSimplified = split(row['原始简体候选'])
  if (sourceSimplified.length !== 1) continue
  const canonical = authority.get(sourceSimplified[0])?.row
  if (!canonical || canonical === row) continue
  if (![canonical['简体'], ...split(canonical['繁体']), ...split(canonical['异体'])].includes(row['原字'])) continue
  row['简体'] = canonical['简体']
  row['繁体'] = canonical['繁体']
  row['异体'] = canonical['异体']
  row['审查状态'] = '关联已处理（待抽查）'
  row['关联依据'] = canonical['原字']
  linked++
}

const columns = [...headers, '第二轮意见', '关联依据']
const output = path.join(dir, '简繁非一一对应第二轮修订.tsv')
fs.writeFileSync(output, [columns.join('\t'), ...rows.map(row => columns.map(key => row[key] || '').join('\t'))].join('\n') + '\n', 'utf8')
fs.writeFileSync(path.join(dir, '第二轮审核记录.json'), JSON.stringify({source: path.basename(inputFile), reviews}, null, 2) + '\n', 'utf8')
console.log(`第二轮意见 ${reviews.length} 条；通过 ${reviews.filter(x => x.decision === '通过').length}；打回 ${reviews.filter(x => x.decision === '打回').length}；关联处理 ${linked} 条`)
