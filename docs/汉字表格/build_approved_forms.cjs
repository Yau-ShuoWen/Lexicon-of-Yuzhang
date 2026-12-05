const fs = require('fs')
const path = require('path')

const lines = fs.readFileSync(path.join(__dirname, '简繁非一一对应第二轮修订.tsv'), 'utf8').trimEnd().split(/\r?\n/)
const headings = lines.shift().split('\t')
const rows = lines.map(line => Object.fromEntries(line.split('\t').map((value, index) => [headings[index], value])))
const approved = rows.filter(row => /轮通过$|轮打回，已按意见修订$/.test(row['审查状态']))
const content = [
  '# 两轮明确审核处理的简体、繁体、异体三栏；原字<TAB>简体<TAB>繁体<TAB>异体',
  '# 包含通过项和按明确打回意见修订的项；待审、关联待抽查不进入运行字表。',
  ...approved.map(row => [row['原字'], row['简体'], row['繁体'], row['异体']].join('\t')),
].join('\n') + '\n'
const target = path.join(__dirname, '../../src/main/resources/text/sctc/reviewed-forms.tsv')
fs.writeFileSync(target, content, 'utf8')
console.log(`已明确处理 ${approved.length} 条 -> ${target}`)
