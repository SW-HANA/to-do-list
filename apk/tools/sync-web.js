/* 把 ../app/index.html 复制到 public/ —— 打包前必跑，保证 APK 里是最新的网页 */
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const src = path.resolve(root, '..', 'app', 'index.html');
const destDir = path.resolve(root, 'public');
const dest = path.resolve(destDir, 'index.html');

if (!fs.existsSync(src)) {
  console.error('找不到源文件：' + src);
  process.exit(1);
}
fs.mkdirSync(destDir, { recursive: true });
fs.copyFileSync(src, dest);

const size = fs.statSync(dest).size;
console.log('已同步 ' + path.relative(root, dest) + '  ' + (size / 1024).toFixed(1) + ' KB');
