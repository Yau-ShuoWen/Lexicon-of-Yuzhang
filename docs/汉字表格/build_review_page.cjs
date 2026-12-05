const fs = require('fs')
const path = require('path')

const dir = __dirname
const sourceName = process.argv[2] || '简繁非一一对应初筛.tsv'
const outputName = process.argv[3] || '简繁审核.html'
const lines = fs.readFileSync(path.join(dir, sourceName), 'utf8').trimEnd().split(/\r?\n/)
const headers = lines.shift().split('\t')
const data = lines.map(line => Object.fromEntries(line.split('\t').map((value, index) => [headers[index], value])))
const template = fs.readFileSync(path.join(dir, '简繁审核模板.html'), 'utf8')
const json = JSON.stringify(data).replaceAll('<', '\\u003c')
const output = path.join(dir, outputName)
const round = outputName === '简繁审核.html' ? 1 : outputName === '简繁审核第二轮.html' ? 2 : 3
const storageKey = `yuzong-sc-tc-variant-review-v${round}`
fs.writeFileSync(output, template.replace('/* REVIEW_DATA */ []', json)
  .replace('/* REVIEW_SOURCE */ "简繁非一一对应初筛.tsv"', JSON.stringify(sourceName))
  .replace('yuzong-sc-tc-variant-review-v1', storageKey), 'utf8')
console.log(`审核页：${output}；${data.length} 条`)
