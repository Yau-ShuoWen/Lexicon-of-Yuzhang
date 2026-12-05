const fs = require('fs')
const path = require('path')

const sourcePath = process.argv[2]
if (!sourcePath) throw Error('用法：node apply_review_round.cjs <导出的意见 Markdown>')
const dir = __dirname
const input = fs.readFileSync(path.join(dir, '简繁非一一对应初筛.tsv'), 'utf8').trimEnd().split(/\r?\n/)
const headers = input.shift().split('\t')
const rows = input.map(line => Object.fromEntries(line.split('\t').map((value, index) => [headers[index], value])))
const byCharacter = new Map(rows.map(row => [row['原字'], row]))
const reviews = []

function split(value) { return value ? value.split('、').filter(Boolean) : [] }
function join(values) { return [...new Set(values)].join('、') }
function removeTraditional(row, character, toVariant) {
  const traditional = split(row['繁体'])
  if (!traditional.includes(character)) throw Error(`${row['原字']} 的繁体栏没有 ${character}`)
  row['繁体'] = join(traditional.filter(value => value !== character))
  if (toVariant) row['异体'] = join([...split(row['异体']), character])
}

for (const line of fs.readFileSync(sourcePath, 'utf8').split(/\r?\n/)) {
  if (!line.startsWith('| ') || line.startsWith('| ---') || line.startsWith('| 原字')) continue
  const cells = line.slice(2, -2).split(' | ').map(value => value.trim().replaceAll('<br>', '\n'))
  if (cells.length !== 6) throw Error(`意见行格式错误：${line}`)
  const [character, decision, simplified, traditional, variant, note] = cells
  const row = byCharacter.get(character)
  if (!row) throw Error(`初筛清单没有 ${character}`)
  row['简体'] = simplified
  row['繁体'] = traditional
  row['异体'] = variant
  row['审查状态'] = decision === '通过' ? '第一轮通过' : decision === '打回' ? '第一轮打回，已按意见修订' : '第一轮待审，保留意见'
  row['第一轮意见'] = note.replace(/\s*\n\s*/g, '；').replaceAll('\t', ' ')
  if (decision === '打回') {
    if (character === '里') {
      removeTraditional(row, '哩', false)
      row['异体'] = join([...split(row['异体']), '裏'])
    } else {
      const variantMatch = note.match(/^(.+?)(?:\s*yiti|\s*異體|\s*是异体字|\s*认为是异体字)$/i)
      if (variantMatch) removeTraditional(row, variantMatch[1].trim(), true)
      else {
        const unwanted = note.match(/^(.+?)不要(?:繁體|對應)?$/) || note.match(/^繁体不要(.+)$/)
        if (!unwanted) throw Error(`${character} 的打回意见待人工解释：${note}`)
        removeTraditional(row, unwanted[1].trim(), false)
      }
    }
    if (!row['繁体']) throw Error(`${character} 移除后没有繁体字，须人工复核`)
  }
  reviews.push({character, decision, note, simplified: row['简体'], traditional: row['繁体'], variant: row['异体']})
}

for (const row of rows) {
  row['第一轮意见'] ||= ''
  row['审查状态'] ||= '第一轮未审'
}
const columns = [...headers, '第一轮意见']
const output = path.join(dir, '简繁非一一对应第一轮修订.tsv')
fs.writeFileSync(output, [columns.join('\t'), ...rows.map(row => columns.map(key => row[key] || '').join('\t'))].join('\n') + '\n', 'utf8')
fs.writeFileSync(path.join(dir, '第一轮审核记录.json'), JSON.stringify({source: path.basename(sourcePath), reviews}, null, 2) + '\n', 'utf8')
console.log(`意见 ${reviews.length} 条；通过 ${reviews.filter(x => x.decision === '通过').length}；打回 ${reviews.filter(x => x.decision === '打回').length}；待审 ${reviews.filter(x => x.decision === '待审').length}`)
