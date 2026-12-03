// Separate origin and controlled server simulate two releases without modifying source files.
import {chromium} from 'playwright';
import {createServer} from 'node:http';
import {readFile} from 'node:fs/promises';
import {fileURLToPath} from 'node:url';
import {resolve,extname,sep} from 'node:path';
import assert from 'node:assert/strict';
const root=fileURLToPath(new URL('.',import.meta.url));
let release=1;
const types={'.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.css':'text/css','.json':'application/json','.webmanifest':'application/manifest+json','.png':'image/png','.gif':'image/gif','.svg':'image/svg+xml','.mp4':'video/mp4'};
const server=createServer(async(req,res)=>{try{const name=decodeURIComponent(new URL(req.url,'http://localhost').pathname);const path=resolve(root,'.'+(name==='/'?'/index.html':name));if(!path.startsWith(root.endsWith(sep)?root:root+sep)){res.writeHead(403).end();return;}let data=await readFile(path);if(name==='/sw.js')data=Buffer.from(data.toString().replace(/notatky-shell-\d+/, 'notatky-shell-test-'+release));res.writeHead(200,{'Content-Type':types[extname(path)]||'application/octet-stream','Cache-Control':'no-store'});res.end(data);}catch{res.writeHead(404).end();}});
await new Promise(r=>server.listen(0,'127.0.0.1',r));
let browser;
try{
 browser=await chromium.launch();const context=await browser.newContext();await context.addInitScript(()=>localStorage.setItem('notatky-tour-done','yes'));
 const page=await context.newPage();await page.goto('http://127.0.0.1:'+server.address().port+'/');
 await page.waitForFunction(()=>document.documentElement.dataset.ready==='true'&&!!navigator.serviceWorker.controller);
 await page.locator('#new').click();await page.locator('#title').fill('Before update');await page.locator('#save').click();await page.locator('#notes .note').filter({hasText:'Before update'}).waitFor();
 release=2;await page.evaluate(async()=>{const reg=await navigator.serviceWorker.getRegistration();await reg.update();});
 await page.locator('#update').waitFor({state:'visible',timeout:30000});
 await page.locator('#new').click();await page.locator('#title').fill('Draft during update');await page.locator('#apply').click();
 await page.waitForFunction(async()=>document.documentElement.dataset.ready==='true'&&(await caches.keys()).includes('notatky-shell-test-2')&&!(await caches.keys()).includes('notatky-shell-test-1'));
 await page.locator('#notes .note').filter({hasText:'Before update'}).waitFor();await page.locator('#notes .note').filter({hasText:'Draft during update'}).waitFor();
 await context.setOffline(true);await page.reload();await page.locator('#notes .note').filter({hasText:'Draft during update'}).waitFor();assert.equal(await page.locator('#notes .note').count(),2);
 console.log('Update retained saved and in-progress notes; offline reload passed');
}finally{await browser?.close();await new Promise(r=>server.close(r));}
