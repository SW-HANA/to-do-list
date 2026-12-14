// public 是 Capacitor 的网页输入目录。只在 app/index.html 中维护源码。
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const source = path.resolve(root, '..', 'app', 'index.html');
const publicDir = path.resolve(root, 'public');
const destination = path.resolve(publicDir, 'index.html');

if (!fs.existsSync(source)) {
  console.error('找不到源文件：' + source);
  process.exit(1);
}
const { version } = require('../package.json');
const html = fs.readFileSync(source, 'utf8');
const appVersion = html.match(/const APP_VER\s*=\s*['"]([^'"]+)['"]/);
if (!appVersion || appVersion[1] !== version) {
  throw new Error('APP_VER 与 package.json 版本不一致');
}

fs.mkdirSync(publicDir, { recursive: true });
fs.copyFileSync(source, destination);

const size = fs.statSync(destination).size;
console.log('已同步 ' + path.relative(root, destination) + '  ' + (size / 1024).toFixed(1) + ' KB');
