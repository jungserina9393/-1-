// 스토어용 아이콘(512)과 대표 이미지(1024×500)를 만든다. 실행: node store/render.js
const { chromium } = require('playwright'), fs = require('fs'), path = require('path');
const root = path.join(__dirname, '..'), read = f => fs.readFileSync(path.join(root, f));
const font = read('app/src/main/res/font/song_myung.ttf').toString('base64');
(async () => {
  const b = await chromium.launch(), p = await b.newPage();
  await p.setViewportSize({ width: 512, height: 512 });
  // 어댑티브 아이콘은 108 가운데 72만 보인다.
  await p.setContent(`<body style="margin:0;background:#1D3833">${read('art/icon.svg').toString().replace('viewBox="0 0 108 108"', 'viewBox="14 14 80 80" width="512" height="512"')}</body>`);
  await p.screenshot({ path: path.join(__dirname, 'icon-512.png') });
  await p.setViewportSize({ width: 1024, height: 500 });
  await p.setContent(`<style>@font-face{font-family:S;src:url(data:font/ttf;base64,${font})}body{margin:0;background:#12211F;overflow:hidden;font-family:S;color:#EFE8D4;height:500px;position:relative}svg{position:absolute;right:56px;top:0;width:450px}h1{position:absolute;left:72px;top:118px;margin:0;font-size:104px;line-height:1.15;font-weight:400}p{position:absolute;left:76px;top:374px;margin:0;font-size:34px;color:#B3BFB3}i{position:absolute;left:0;right:0;top:457.500px;height:43px;background:#6B2F22;border-top:9px solid #8A3F2D;box-sizing:border-box}</style><i></i><h1>달밤<br>점방</h1><p>사주, 관상, 손금을 한자리에서</p>${read('art/teller.svg')}`);
  await p.evaluate(() => document.fonts.ready);
  await p.screenshot({ path: path.join(__dirname, 'feature-1024x500.png') });
  await b.close();
})();
