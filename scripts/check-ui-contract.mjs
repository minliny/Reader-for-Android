#!/usr/bin/env node

import crypto from 'node:crypto'
import fs from 'node:fs'
import path from 'node:path'
import { execFileSync } from 'node:child_process'
import { fileURLToPath } from 'node:url'

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const failures = []
const notes = []

const EXPECTED_READER_UI_COMMIT =
  '00797043d3f992946fe196b23e62ef1e1fc5bb3c'
const EXPECTED_GENERATED_PACKAGE = 'com.reader.core.theme'
const GENERATED_NAMES = [
  'ReaderThemeTokens.kt',
  'ReaderDesignMetrics.kt',
  'ReaderIconRegistry.kt',
]
const EXPECTED_PAPER_IDS = [
  'day',
  'warm',
  'night',
  'warmNight',
  'paper',
  'green',
  'paperNight',
  'greenNight',
]
const REQUIRED_PAPER_FIELDS = [
  'order',
  'paperStart',
  'paperEnd',
  'ink',
  'chromeMeta',
  'statusBackground',
  'statusForeground',
  'swatch',
  'selection',
  'paperBack',
  'turnShadow',
  'paperTexture',
  'sourcePaperLighting',
]
const REQUIRED_SEMANTIC_SLOTS = [
  'background',
  'surface',
  'elevated',
  'field',
  'panel',
  'primaryText',
  'secondaryText',
  'mutedText',
  'accent',
  'accentFill',
  'onAccent',
  'accentTint',
  'divider',
  'outline',
  'progressTrack',
  'mutedFill',
  'danger',
  'dangerTint',
  'success',
  'warning',
  'shadow',
  'scrim',
  'coverPlaceholder',
  'messageSurface',
  'messageText',
  'messageBorder',
  'noticeSurface',
  'noticeText',
  'messageSoftSurface',
  'messageSoftText',
  'press',
  'segmentTrack',
  'segmentTrackTopShade',
  'segmentTrackBorder',
  'segmentTrackBevel',
  'segmentThumb',
  'segmentThumbBorder',
  'segmentThumbShadow',
]
const REQUIRED_PRIMITIVES = [
  'ReaderButton',
  'ReaderCard',
  'ReaderSearchField',
  'ReaderTextField',
  'ReaderToggleRow',
  'ReaderSegmentedControl',
  'ReaderChoiceRow',
  'ReaderTopBar',
  'ReaderFloatingBottomBar',
  'ReaderSheetShell',
  'ReaderDialogShell',
  'ReaderBookRow',
  'ReaderNoCover',
  'ReaderAdaptiveShell',
  'ReaderPageScaffold',
  'ReaderBoundedOverlay',
]
const EXPECTED_DESTINATIONS = new Map([
  ['Search', 'search'],
  ['Sources', 'source-management'],
  ['Settings', 'settings'],
  ['Detail', 'book-detail'],
  ['Read', 'reading'],
  ['Downloads', 'downloads'],
])
const EXPECTED_MAIN_DESTINATIONS = ['Shelf', 'Settings']
const BLOCKED_L0_ROUTES = ['rss', 'discover', 'sync', 'webdav']
const COLOR_ADAPTERS = new Set([
  'app/src/main/kotlin/io/reader/rebuild/design/ReaderTheme.kt',
])
const RAW_RADIUS_ADAPTERS = new Set([
  'app/src/main/kotlin/io/reader/rebuild/design/ReaderUILocalMetrics.kt',
])
const DIALOG_ADAPTERS = new Set([
  'app/src/main/kotlin/io/reader/rebuild/design/ReaderMessageContent.kt',
  'app/src/main/kotlin/io/reader/rebuild/design/ReaderSurfacePrimitives.kt',
])
const SOURCE_EXTENSIONS = new Set([
  '.kt',
  '.java',
  '.kts',
  '.py',
  '.sh',
  '.xml',
  '.js',
  '.mjs',
  '.html',
  '.md',
  '.svg',
  '.json',
  '.sql',
])
const SKIP_DIRECTORIES = new Set([
  '.artifacts',
  '.build',
  '.git',
  '.gradle',
  '.idea',
  '.kotlin',
  'build',
  'node_modules',
])

const fail = (message) => failures.push(message)
const read = (file) => fs.readFileSync(file, 'utf8')
const sha256 = (buffer) =>
  crypto.createHash('sha256').update(buffer).digest('hex')
const relative = (file) => path.relative(root, file).split(path.sep).join('/')
const escapeRegExp = (value) =>
  value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
const sameValues = (left, right) =>
  JSON.stringify([...left].sort()) === JSON.stringify([...right].sort())
const lineAt = (text, offset) => text.slice(0, offset).split('\n').length

function walk(directory) {
  if (!fs.existsSync(directory)) return []
  const files = []
  for (const entry of fs.readdirSync(directory, { withFileTypes: true })) {
    if (SKIP_DIRECTORIES.has(entry.name)) continue
    const absolute = path.join(directory, entry.name)
    if (entry.isDirectory()) files.push(...walk(absolute))
    else if (entry.isFile()) files.push(absolute)
  }
  return files
}

function bracedBody(text, marker) {
  const markerIndex = text.indexOf(marker)
  if (markerIndex < 0) return null
  const open = text.indexOf('{', markerIndex)
  if (open < 0) return null
  let depth = 0
  for (let index = open; index < text.length; index += 1) {
    if (text[index] === '{') depth += 1
    if (text[index] === '}') {
      depth -= 1
      if (depth === 0) return text.slice(open + 1, index)
    }
  }
  return null
}

function runCheck(name, check) {
  try {
    check()
  } catch (error) {
    fail(`${name} check could not complete: ${error.message}`)
  }
}

const mainKotlin = path.join(root, 'app/src/main/kotlin')
const designDir = path.join(mainKotlin, 'io/reader/rebuild/design')
const generatedDir = path.join(designDir, 'generated')
const mainKotlinFiles = walk(mainKotlin)
const mainKotlinWithoutGenerated = mainKotlinFiles.filter(
  (file) => !file.startsWith(generatedDir + path.sep),
)

let readerUiDir = null

function resolveReaderUi() {
  const explicit = process.env.READER_UI_DIR
  if (explicit) {
    readerUiDir = path.resolve(explicit)
    if (!fs.existsSync(readerUiDir)) {
      fail(`Reader-UI checkout not found: ${readerUiDir}`)
      readerUiDir = null
    }
    return
  }
  const candidates = [
    path.resolve(root, '../../Reader-UI'),
    path.resolve(root, '../Reader-UI'),
    path.resolve(root, 'Reader-UI'),
  ]
  readerUiDir = candidates.find((candidate) => fs.existsSync(candidate)) ?? null
  if (readerUiDir == null) {
    fail(
      `Reader-UI checkout not found; set READER_UI_DIR (tried ${candidates.join(', ')})`,
    )
  }
}

function checkReaderUiProvenance() {
  resolveReaderUi()
  if (readerUiDir == null) return

  const pinsFile = path.join(root, 'pins.json')
  const pins = JSON.parse(read(pinsFile))
  if (pins.ui !== EXPECTED_READER_UI_COMMIT) {
    fail(
      `pins.json UI revision ${pins.ui} does not match ${EXPECTED_READER_UI_COMMIT}`,
    )
  }

  const commit = execFileSync('git', ['-C', readerUiDir, 'rev-parse', 'HEAD'], {
    encoding: 'utf8',
  }).trim()
  if (commit !== EXPECTED_READER_UI_COMMIT) {
    fail(
      `Reader-UI commit ${commit} does not match ${EXPECTED_READER_UI_COMMIT}`,
    )
    return
  }

  const dirty = execFileSync(
    'git',
    [
      '-C',
      readerUiDir,
      'status',
      '--porcelain',
      '--',
      'theme/registry.json',
      'theme/design-metrics.json',
      'theme/icon-registry.json',
      'theme/generated/android',
    ],
    { encoding: 'utf8' },
  ).trim()
  if (dirty) {
    fail(
      `Reader-UI generated contract inputs are dirty: ${dirty.replaceAll('\n', '; ')}`,
    )
  }

  const sourceGeneratedDir = path.join(readerUiDir, 'theme/generated/android')
  for (const name of GENERATED_NAMES) {
    const source = path.join(sourceGeneratedDir, name)
    const target = path.join(generatedDir, name)
    if (!fs.existsSync(source)) {
      fail(`missing Reader-UI generated source: ${name}`)
      continue
    }
    if (!fs.existsSync(target)) {
      fail(`missing app generated source: ${relative(target)}`)
      continue
    }
    const sourceBytes = fs.readFileSync(source)
    const targetBytes = fs.readFileSync(target)
    if (!sourceBytes.equals(targetBytes)) {
      fail(`generated source is stale: ${relative(target)}`)
    }
    const text = targetBytes.toString('utf8')
    if (!text.startsWith('// GENERATED FILE')) {
      fail(`generated source lacks GENERATED header: ${relative(target)}`)
    }
    if (!/^package\s+com\.reader\.core\.theme\s*$/m.test(text)) {
      fail(
        `generated source has wrong package (expected ${EXPECTED_GENERATED_PACKAGE}): ${relative(target)}`,
      )
    }
    const input = text.match(/^\/\/ Input:\s+(\S+)\s+([0-9a-f]{64})\s*$/m)
    if (!input) {
      fail(`generated source lacks source provenance: ${relative(target)}`)
      continue
    }
    const inputFile = path.resolve(readerUiDir, input[1])
    if (!inputFile.startsWith(path.resolve(readerUiDir) + path.sep)) {
      fail(`generated provenance escapes Reader-UI root: ${relative(target)}`)
      continue
    }
    if (!fs.existsSync(inputFile)) {
      fail(`generated provenance input missing: ${input[1]}`)
      continue
    }
    const actualHash = sha256(fs.readFileSync(inputFile))
    if (actualHash !== input[2]) {
      fail(`generated provenance hash mismatch: ${relative(target)}`)
    }
  }
  notes.push(`Reader-UI ${commit} clean at pinned Android generated contract`)
}

function checkPaperPalettes() {
  const file = path.join(generatedDir, 'ReaderThemeTokens.kt')
  const text = read(file)
  const objectStart = text.indexOf('public object ReaderPaperThemes')
  const listStart =
    objectStart < 0 ? -1 : text.indexOf('listOf(', objectStart)
  const listEnd =
    listStart < 0 ? -1 : text.indexOf('\n    )\n    public fun byId', listStart)
  if (objectStart < 0 || listStart < 0 || listEnd < 0) {
    fail('ReaderPaperThemes palette table is not readable')
    return
  }
  const table = text.slice(listStart, listEnd)
  const bodies = [
    ...table.matchAll(/ReaderPaperPalette\(\s*([\s\S]*?)\n\s*\),/g),
  ].map((match) => match[1])
  if (bodies.length !== EXPECTED_PAPER_IDS.length) {
    fail(
      `paper palette count ${bodies.length} does not match ${EXPECTED_PAPER_IDS.length}`,
    )
  }

  const ids = []
  bodies.forEach((body, index) => {
    const id = body.match(/\bid\s*=\s*"([^"]+)"/)?.[1]
    const order = body.match(/\border\s*=\s*(\d+)/)?.[1]
    if (!id) fail(`paper palette ${index + 1} lacks id`)
    else ids.push(id)
    if (order !== String(index)) {
      fail(`paper palette ${id ?? index + 1} order is ${order ?? 'missing'}, expected ${index}`)
    }
    for (const field of REQUIRED_PAPER_FIELDS) {
      if (!new RegExp(`\\b${escapeRegExp(field)}\\s*=`).test(body)) {
        fail(`paper palette ${id ?? index + 1} lacks ${field}`)
      }
    }
  })
  if (ids.join('\u0000') !== EXPECTED_PAPER_IDS.join('\u0000')) {
    fail(`paper palette ids changed: ${ids.join(', ')}`)
  }
  notes.push(`${ids.length} ordered paper palettes`)
}

function checkSemanticTheme() {
  const themeFile = path.join(designDir, 'ReaderTheme.kt')
  const theme = read(themeFile)
  const colors = bracedBody(theme, 'internal class ReaderColors(')
  if (colors == null) {
    fail('ReaderColors semantic adapter is not readable')
    return
  }
  const slots = [
    ...colors.matchAll(/^\s*val\s+([A-Za-z][A-Za-z0-9_]*)\s*=/gm),
  ].map((match) => match[1])
  for (const slot of REQUIRED_SEMANTIC_SLOTS) {
    if (!slots.includes(slot)) fail(`missing semantic color slot: ${slot}`)
  }
  if (!colors.includes('ReaderThemeTokens.argb(')) {
    fail('ReaderColors must resolve colors through generated ReaderThemeTokens')
  }

  const tokens = read(path.join(generatedDir, 'ReaderThemeTokens.kt'))
  const roleBody = bracedBody(tokens, 'public enum class ReaderAppRole(')
  if (roleBody == null) {
    fail('ReaderAppRole generated enum is not readable')
  } else {
    const roles = new Set(
      [...roleBody.matchAll(/^\s*([A-Z][A-Z0-9_]*)\s*\(/gm)].map(
        (match) => match[1],
      ),
    )
    for (const match of colors.matchAll(/ReaderAppRole\.([A-Z][A-Z0-9_]*)/g)) {
      if (!roles.has(match[1])) {
        fail(`ReaderColors references unknown generated role: ${match[1]}`)
      }
    }
  }

  const typography = read(path.join(designDir, 'ReaderTypography.kt'))
  if (
    !typography.includes('PlatformTextStyle(includeFontPadding = false)')
  ) {
    fail('ReaderTypography must disable Android font padding')
  }
  if (!typography.includes('LineHeightStyle(')) {
    fail('ReaderTypography must define LineHeightStyle')
  }
  notes.push(`${slots.length} semantic color slots; parser typography closed`)
}

function checkBusinessTokenBoundary() {
  let references = 0
  for (const file of mainKotlinWithoutGenerated) {
    const rel = relative(file)
    if (rel.startsWith('app/src/main/kotlin/io/reader/rebuild/design/')) continue
    const text = read(file)
    for (const pattern of [/\bReaderAppRole\b/g, /\bReaderThemeTokens\s*\./g]) {
      for (const match of text.matchAll(pattern)) {
        references += 1
        fail(
          `business source references generated colors directly: ${rel}:${lineAt(text, match.index)}`,
        )
      }
    }
  }
  if (references === 0) notes.push('0 business references to generated color roles')
}

function checkHardcodedVisuals() {
  let colors = 0
  let radii = 0
  const colorPatterns = [
    /\bColor\s*\(\s*0x[0-9A-Fa-f]{6,8}/g,
    /\bColor\.(?!Transparent\b)(?:White|Black|Red|Green|Blue|Yellow|Cyan|Magenta|Gray|LightGray|DarkGray)\b/g,
    /\bColor\.(?:rgb|argb|hsv)\s*\(/g,
    /\b(?:android\.graphics\.)?Color\.parseColor\s*\(\s*"/g,
  ]
  const radiusPattern =
    /\b(?:RoundedCornerShape|AbsoluteRoundedCornerShape|CutCornerShape)\s*\([^)\n]*\b\d+(?:\.\d+)?(?:\.dp|f)?\b/g

  for (const file of mainKotlinWithoutGenerated) {
    const rel = relative(file)
    const text = read(file)
    if (!COLOR_ADAPTERS.has(rel)) {
      for (const pattern of colorPatterns) {
        for (const match of text.matchAll(pattern)) {
          colors += 1
          fail(`hardcoded color outside theme adapter: ${rel}:${lineAt(text, match.index)}`)
        }
      }
    }
    if (!RAW_RADIUS_ADAPTERS.has(rel)) {
      for (const match of text.matchAll(radiusPattern)) {
        radii += 1
        fail(`raw corner radius outside registered metrics: ${rel}:${lineAt(text, match.index)}`)
      }
    }
  }
  if (colors === 0) notes.push('0 hardcoded colors')
  if (radii === 0) notes.push('0 raw corner radii at callsites')
}

function checkPrimitives() {
  const designFiles = mainKotlinWithoutGenerated.filter(
    (file) =>
      file.startsWith(designDir + path.sep) &&
      path.dirname(file) !== generatedDir,
  )
  const designText = designFiles.map(read).join('\n')
  let found = 0
  for (const name of REQUIRED_PRIMITIVES) {
    const declaration = new RegExp(
      `\\bfun\\s+(?:<[^>\\n]+>\\s*)?${escapeRegExp(name)}\\s*\\(`,
    )
    if (!declaration.test(designText)) {
      fail(`missing shared primitive: ${name} (searched design/**/*.kt)`)
    } else {
      found += 1
    }
  }
  if (found === REQUIRED_PRIMITIVES.length) {
    notes.push(`${found} shared primitives`)
  }

  const layout = read(path.join(designDir, 'ReaderLayoutPrimitives.kt'))
  if (
    !/boundedOverlay\s*:\s*@Composable\s*\(\)\s*->\s*Unit/.test(layout)
  ) {
    fail('ReaderPageScaffold must expose a boundedOverlay slot')
  }
  if (!/overlayState\.showsPassiveOverlay/.test(layout)) {
    fail('ReaderPageScaffold must gate passive overlays through ReaderOverlayState')
  }
  if (!/clipToBounds\(\)[\s\S]{0,320}boundedOverlay\(\)/.test(layout)) {
    fail('ReaderPageScaffold must paint boundedOverlay inside a clipped container')
  }
  const overlay = read(path.join(designDir, 'ReaderOverlayPrimitives.kt'))
  if (
    !overlay.includes('foregroundOccupied') ||
    !overlay.includes('passiveVisible && !foregroundOccupied')
  ) {
    fail('ReaderOverlayState must yield passive overlays to foreground occupancy')
  }
}

function checkMessageAdapters() {
  const contentFile = path.join(designDir, 'ReaderMessageContent.kt')
  const overlayFile = path.join(designDir, 'ReaderMessageOverlay.kt')
  const toastFile = path.join(designDir, 'TransientToastState.kt')
  const adapters = [
    {
      name: 'page-state',
      files: [contentFile],
      required: [
        'ReaderPageState(',
        'PageState.Loading',
        'PageState.Empty',
        'PageState.Failure',
        'retainedContent',
      ],
    },
    {
      name: 'transient-toast',
      files: [toastFile, overlayFile],
      required: [
        'internal class TransientToastState',
        'fun present(',
        'fun remaining(',
        'fun expire(',
        'fun hide(',
        'internal fun ReaderMessageOverlay(',
        'private fun TransientToast(',
      ],
    },
    {
      name: 'confirmation',
      files: [contentFile],
      required: [
        'ReaderConfirmationState',
        'internal fun ReaderConfirmation(',
        'generation',
        'ownerForeground',
      ],
    },
    {
      name: 'recovery',
      files: [overlayFile],
      required: [
        'RecoveryNoticeState(',
        'RecoveryAction(',
        'private fun RecoveryNotice(',
        'verticalScroll',
        'pointerInput',
        'generation',
      ],
    },
    {
      name: 'task-progress',
      files: [contentFile],
      required: [
        'ReaderTaskProgressState',
        'internal fun ReaderTaskProgress(',
        'completed',
        'failed',
        'inProgress',
        'unexecuted',
      ],
    },
  ]

  for (const adapter of adapters) {
    const text = adapter.files.map(read).join('\n')
    for (const token of adapter.required) {
      if (!text.includes(token)) {
        fail(`message adapter ${adapter.name} missing contract token: ${token}`)
      }
    }
  }
  notes.push(`${adapters.length} message adapters`)
}

function checkMessageBypasses() {
  for (const file of mainKotlinWithoutGenerated) {
    const rel = relative(file)
    const text = read(file)
    if (!DIALOG_ADAPTERS.has(rel)) {
      const lines = []
      for (const pattern of [
        /import\s+[\w.]*\.AlertDialog\b/g,
        /\bAlertDialog\s*\(/g,
      ]) {
        for (const match of text.matchAll(pattern)) {
          lines.push(lineAt(text, match.index))
        }
      }
      if (lines.length > 0) {
        fail(
          `raw AlertDialog bypass outside message adapter: ${rel}:${[...new Set(lines)].join(',')}`,
        )
      }
    }
    if (
      /import\s+android\.widget\.Toast\b/.test(text) ||
      /\bToast\s*\.\s*makeText\s*\(/.test(text)
    ) {
      fail(`raw system Toast bypass outside message adapter: ${rel}`)
    }
  }
}

function checkL0Routes() {
  const appFile = path.join(
    mainKotlin,
    'io/reader/rebuild/features/shell/ReaderApp.kt',
  )
  const navigationFile = path.join(
    mainKotlin,
    'io/reader/rebuild/features/shell/ReaderBottomNavigation.kt',
  )
  const destinations = bracedBody(read(appFile), 'internal sealed interface Destination')
  if (destinations == null) {
    fail('typed Destination route manifest is not readable')
    return
  }
  const variants = [
    ...destinations.matchAll(
      /^\s*(?:data\s+)?(?:object|class)\s+([A-Za-z][A-Za-z0-9_]*)\b/gm,
    ),
  ].map((match) => match[1])
  if (!sameValues(variants, [...EXPECTED_DESTINATIONS.keys()])) {
    fail(`typed Destination route manifest changed: ${variants.join(', ')}`)
  }

  const mainDestinations =
    bracedBody(read(navigationFile), 'internal enum class MainDestination')
  const mainVariants =
    mainDestinations == null
      ? []
      : [
          ...mainDestinations.matchAll(/\b([A-Z][A-Za-z0-9_]*)\b/g),
        ].map((match) => match[1])
  if (!sameValues(mainVariants, EXPECTED_MAIN_DESTINATIONS)) {
    fail(`main destination manifest changed: ${mainVariants.join(', ')}`)
  }

  const routes = ['bookshelf']
  for (const variant of variants) {
    const route = EXPECTED_DESTINATIONS.get(variant)
    if (route) routes.push(route)
  }
  for (const blocked of BLOCKED_L0_ROUTES) {
    if (routes.includes(blocked) || new RegExp(`\\b${blocked}\\b`, 'i').test(destinations)) {
      fail(`blocked L0 route is present in typed navigation: ${blocked}`)
    }
  }
  if (variants.length === EXPECTED_DESTINATIONS.size) {
    notes.push(
      `${routes.length} L0 routes (typed Destination + bookshelf root); blocked ${BLOCKED_L0_ROUTES.length} surfaces absent`,
    )
  }
}

function checkFileSizes() {
  let checked = 0
  let longest = { lines: 0, file: '' }
  for (const file of walk(root)) {
    if (!SOURCE_EXTENSIONS.has(path.extname(file))) continue
    const parts = relative(file).split('/')
    if (parts.includes('generated')) continue
    let text
    try {
      text = read(file)
    } catch {
      continue
    }
    const lines = text === '' ? 0 : text.split(/\r?\n/).length - (text.endsWith('\n') ? 1 : 0)
    checked += 1
    if (lines > longest.lines) longest = { lines, file: relative(file) }
    if (lines > 800) {
      fail(`non-generated source exceeds 800 lines (${lines}): ${relative(file)}`)
    }
  }
  notes.push(
    `${checked} non-generated files <= 800 lines; longest ${longest.lines} (${longest.file})`,
  )
}

runCheck('Reader-UI provenance', checkReaderUiProvenance)
runCheck('paper palette', checkPaperPalettes)
runCheck('semantic theme', checkSemanticTheme)
runCheck('business token boundary', checkBusinessTokenBoundary)
runCheck('hardcoded visuals', checkHardcodedVisuals)
runCheck('primitives', checkPrimitives)
runCheck('message adapters', checkMessageAdapters)
runCheck('message bypasses', checkMessageBypasses)
runCheck('L0 routes', checkL0Routes)
runCheck('file sizes', checkFileSizes)

if (failures.length > 0) {
  console.error(`UI contract failed: ${failures.length} failure(s)`)
  for (const failure of failures) console.error(`- FAIL: ${failure}`)
  process.exit(1)
}

console.log(
  'UI contract OK: ' +
    `${GENERATED_NAMES.length} generated files, ` +
    `${EXPECTED_PAPER_IDS.length} paper palettes, ` +
    `${REQUIRED_SEMANTIC_SLOTS.length} semantic slots, ` +
    `${REQUIRED_PRIMITIVES.length} shared primitives, ` +
    '5 message adapters, 7 L0 routes; ' +
    notes.join('; '),
)
