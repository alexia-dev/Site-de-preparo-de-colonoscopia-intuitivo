const { chromium } = require('playwright');const assert=require('node:assert/strict');const {pathToFileURL}=require('node:url');const path=require('node:path');
(async()=>{const browser=await chromium.launch({headless:true});try{const page=await browser.newPage({viewport:{width:430,height:850}});const errors=[];page.route('https://**/*',route=>route.abort());page.on('pageerror',e=>errors.push(e.message));page.on('dialog',d=>d.accept());await page.goto(pathToFileURL(path.resolve('index.html')).href);
await page.locator('button.period.pm').click();assert.equal(await page.locator('button.period.pm').getAttribute('aria-pressed'),'true');assert.equal(await page.evaluate('currentPrep'),'afternoon');
await page.locator('a[onclick^="openPrintDialog"]').click();assert.equal(await page.evaluate('document.activeElement.id'),'printExam');
await page.locator('#printTime').fill('14:20');assert.match(await page.locator('#printDetected').textContent(),/À TARDE/);
await page.locator('#printTime').fill('09:00');assert.match(await page.locator('#printDetected').textContent(),/PELA MANHÃ/);
await page.keyboard.press('Escape');assert.equal(await page.locator('#printDialog').isVisible(),false);
assert.equal(await page.evaluate("document.activeElement.getAttribute('onclick')"),"openPrintDialog();return false");
assert.deepEqual(errors,[]);console.log('Endoimagem: period, print selection, focus and escape passed.');}finally{await browser.close();}})().catch(e=>{console.error(e);process.exitCode=1;});
