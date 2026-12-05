const fs = require('fs')
const path = require('path')

const root = path.resolve(__dirname, '../../src/main/resources/text/sctc')
const source = path.resolve(__dirname, '../../../../GonnyuGeneralIME/resources/regions/lancong/dictionaries/chars.tsv')
const output = path.join(__dirname, '简繁非一一对应初筛.tsv')

function opencc(name) {
  const result = new Map()
  for (const line of fs.readFileSync(path.join(root, name), 'utf8').split(/\r?\n/)) {
    if (!line || line.startsWith('#')) continue
    const [key, ...values] = line.trim().split(/\s+/)
    result.set(key, values)
  }
  return result
}

function unihan(name) {
  const result = new Map()
  for (const line of fs.readFileSync(path.join(root, name), 'utf8').split(/\r?\n/)) {
    if (!line || line.startsWith('#')) continue
    const [key, , values] = line.split('\t')
    result.set(String.fromCodePoint(parseInt(key.slice(2), 16)), values.split(' ').map(value =>
      String.fromCodePoint(parseInt(value.split('<')[0].slice(2), 16))))
  }
  return result
}

function reverse(source) {
  const result = new Map()
  for (const [key, values] of source)
    for (const value of values) result.set(value, [...new Set([...(result.get(value) || []), key])])
  return result
}

const st = opencc('opencc-st-characters.txt')
const ts = opencc('opencc-ts-characters.txt')
const tw = opencc('opencc-tw-variants.txt')
const us = unihan('unihan-simplifiedvariant.txt')
const ut = unihan('unihan-traditionalvariant.txt')
const reverseSt = reverse(st)
const reverseUt = reverse(ut)
const unique = values => [...new Set(values)]

function lookup(character) {
  const simplified = unique(ts.get(character) || us.get(character)
    || ((st.has(character) || ut.has(character)) ? [character]
      : reverseSt.get(character) || reverseUt.get(character) || [character]))
  const traditional = unique(simplified.flatMap(sc => (st.get(sc) || ut.get(sc) || [sc])
    .flatMap(tc => tw.get(tc) || [tc])))
  return {simplified, traditional}
}

function equal(left, right) {
  return left.length === right.length && left.every((value, index) => value === right[index])
}

function oneToOne(forms) {
  if (forms.simplified.length !== 1 || forms.traditional.length !== 1) return false
  return [lookup(forms.simplified[0]), lookup(forms.traditional[0])].every(other =>
    equal(other.simplified, forms.simplified) && equal(other.traditional, forms.traditional))
}

// 人工粗筛的词典政策候选；未列入者仍保留在完整清单中等待复核。
const meaningSplit = new Set([...'丑云仆余台发后咸奸尽干征复斗系只里钟面蒙没借历卷卜舍叶松冲凄别卤叹团坛'].map(x => x))
const rareSimplifiedInterference = new Set(['线', '彩', '闲'])
const primaryPolicy = new Set([...'岩伙帘绿'].map(x => x))
const variantPilot = new Set(['战', '𢧐', '説'])
const reviewed = new Map([
  ['线', ['线', '線', '缐、綫', '主简体明确；綫的字形归类仍待核']],
  ['彩', ['彩', '彩、綵', '䌽', '主简体明确；彩／綵用法仍待核']],
  ['闲', ['闲', '閒、閑', '𫔮', '主简体明确；繁体主字形仍待核']],
  ['战', ['战', '戰', '𢧐', '后端试点，待运行验证']]
])

function category(character, forms) {
  const reverseExtra = unique(forms.traditional.flatMap(tc => lookup(tc).simplified))
    .filter(sc => !forms.simplified.includes(sc))
  if (variantPilot.has(character)) return '试点异体入口／主对应'
  if (meaningSplit.has(character)) return '优先保留分义'
  if (rareSimplifiedInterference.has(character)) return '生僻简体干扰主对应'
  if (forms.simplified.length === 1 && [...character].length === 1
      && character.codePointAt(0) <= 0xffff && reverseExtra.length
      && reverseExtra.every(sc => sc.codePointAt(0) > 0xffff
        || (sc.codePointAt(0) >= 0x3400 && sc.codePointAt(0) <= 0x4dbf)))
    return '疑似生僻简体干扰'
  if (primaryPolicy.has(character)) return '词典主对应待定'
  if (forms.simplified.length === 1 && forms.traditional.length === 1) return '疑似字形异体干扰'
  if (forms.simplified.length > 1) return '简体多候选待核'
  if (forms.traditional.includes(forms.simplified[0])) return '同形字兼作繁体待核'
  if (forms.traditional.every(tc => equal(lookup(tc).simplified, forms.simplified)))
    return '繁体字形异体候选'
  return '多繁体／分义待核'
}

const characters = unique(fs.readFileSync(source, 'utf8').split(/\r?\n/)
  .map(line => line.split('\t')[0]).filter(value => [...value].length === 1))
const rows = []
for (const character of characters) {
  const forms = lookup(character)
  if (oneToOne(forms)) continue
  const reverseExtra = unique(forms.traditional.flatMap(tc => lookup(tc).simplified))
    .filter(sc => !forms.simplified.includes(sc))
  const decision = reviewed.get(character) || (forms.simplified.length === 1
    ? [forms.simplified[0], forms.traditional.join('、'),
      category(character, forms) === '疑似生僻简体干扰' ? reverseExtra.join('、') : '',
      category(character, forms) === '疑似生僻简体干扰'
        ? '异体为初筛候选，未核定' : '暂定简繁；异体未核']
    : ['', '', '', '简体候选未决，暂不指定三项'])
  rows.push([character, ...decision,
    forms.simplified.join('、'), forms.traditional.join('、'),
    reverseExtra.join('、'),
    category(character, forms), forms.simplified.length > 1 ? '简体多候选'
      : forms.traditional.length > 1 ? '繁体多候选' : '反向不一致'])
}
fs.writeFileSync(output, ['原字\t简体\t繁体\t异体\t审查状态\t原始简体候选\t原始繁体候选\t反向额外简体\t粗筛\t触发原因',
  ...rows.map(row => row.join('\t'))].join('\n') + '\n', 'utf8')
console.log(`源单字 ${characters.length}；简繁非一一对应 ${rows.length}；输出 ${output}`)
