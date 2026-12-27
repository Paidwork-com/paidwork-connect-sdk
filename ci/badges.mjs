// README badges, kept in this repository so the page does not depend on another server.
//   node ci/badges.mjs          draws them again (after a new version)
//   node ci/badges.mjs --check  fails when a badge is missing or shows an old version (offline)
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';

const root = new URL('../', import.meta.url);
const read = (path) => readFileSync(new URL(path, root), 'utf8');
const version = (path, pattern) => {
  const found = read(path).match(pattern);
  if (!found) throw new Error(`No version in ${path}`);
  return `v${found[1]}`;
};

const blue = '007ec6';
const badges = {
  license: ['license', 'MIT', '97ca00'],
  'pub-dev': ['pub.dev', version('flutter/pubspec.yaml', /^version: (\S+)/m), blue, 'flutter'],
  jitpack: ['JitPack', version('android/build.gradle.kts', /^version = "(.+?)"/m), blue, 'android'],
  swift: ['Swift Package Manager', 'iOS 13+', 'F05138', 'swift'],
  unity: ['Unity', '2021.3+', '222222', 'unity'],
  npm: ['npm', `v${JSON.parse(read('js/package.json')).version}`, blue, 'npm'],
  packagist: ['Packagist', version('CHANGELOG.md', /^## (\d+\.\d+\.\d+)/m), blue, 'php'],
  pypi: ['PyPI', version('python/pyproject.toml', /^version = "(.+?)"/m), blue, 'python'],
  go: ['Go', 'reference', '00ADD8', 'go'],
  nuget: ['NuGet', version('dotnet/src/Paidwork.Connect.csproj', /<Version>(.+?)</), blue, 'nuget'],
  rubygems: ['RubyGems', version('ruby/paidwork-connect.gemspec', /s\.version = "(.+?)"/), blue, 'rubygems'],
};

const file = (name) => `.github/badges/${name}.svg`;
const title = ([label, message]) => `<title>${label}: ${message}</title>`;

if (process.argv.includes('--check')) {
  const readme = read('README.md');
  const problems = [];
  for (const [name, badge] of Object.entries(badges)) {
    let svg = '';
    try { svg = read(file(name)); } catch { /* reported below */ }
    if (!svg.includes(title(badge))) problems.push(`${file(name)} should show "${badge[0]}: ${badge[1]}"`);
    if (!readme.includes(`(${file(name)})`)) problems.push(`README.md does not use ${file(name)}`);
  }
  if (readme.includes('img.shields.io')) problems.push('README.md loads a badge from img.shields.io');
  if (problems.length) {
    console.error(`${problems.join('\n')}\nRun: node ci/badges.mjs`);
    process.exit(1);
  }
  console.log(`${Object.keys(badges).length} badges are current`);
} else {
  mkdirSync(new URL('.github/badges/', root), { recursive: true });
  await Promise.all(Object.entries(badges).map(async ([name, badge]) => {
    const [label, message, color, logo] = badge;
    const text = [label, message].map((part) => encodeURIComponent(part.replace(/-/g, '--').replace(/_/g, '__')));
    const url = `https://img.shields.io/badge/${text.join('-')}-${color}${logo ? `?logo=${logo}&logoColor=white` : ''}`;
    const answer = await fetch(url, { signal: AbortSignal.timeout(30000) });
    const svg = await answer.text();
    if (!answer.ok || !svg.includes(title(badge))) throw new Error(`${name}: unexpected answer ${answer.status} from ${url}`);
    writeFileSync(new URL(file(name), root), `${svg.trim()}\n`);
  }));
  console.log(`${Object.keys(badges).length} badges written`);
}
