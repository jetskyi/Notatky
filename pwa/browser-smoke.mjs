// Real browser integration checks. Run with a local static server on port 8765.
import {chromium,webkit} from 'playwright';
import assert from 'node:assert/strict';
const engine=process.env.PWA_BROWSER==='webkit'?webkit:chromium;
const browser=await engine.launch({headless:true});
try{
 const context=await browser.newContext({viewport:{width:390,height:844},acceptDownloads:true});
 await context.addInitScript(()=>localStorage.setItem('notatky-tour-done','yes'));
 const page=await context.newPage(),errors=[];
 page.on('pageerror',e=>errors.push(e.message));
 page.on('dialog',d=>d.accept());
 const ready=async()=>{try{await page.waitForFunction(()=>document.documentElement.dataset.ready==='true',null,{timeout:20000});}catch(e){throw Error('Application startup failed: '+(await page.locator('#status').textContent())+'; '+errors.join('; '),{cause:e});}};
 await page.goto('http://127.0.0.1:8765/');await ready();
 await page.locator('#new').click();await page.locator('#title').fill('Migration smoke');await page.locator('#body').fill('Привіт, PWA');await page.locator('#save').click();
 await page.locator('#notes .note').waitFor();
 assert.equal(await page.locator('#notes .note strong').textContent(),'Migration smoke');
 await page.reload();await ready();await page.locator('#notes .note').click();
 assert.equal(await page.locator('#body').inputValue(),'Привіт, PWA');assert.equal(await page.locator('#body').getAttribute('readonly'),'');await page.locator('#editorEdit').click();
 await page.locator('#body').fill('Edited text');await page.locator('#textUndo').click();assert.equal(await page.locator('#body').inputValue(),'Привіт, PWA');await page.locator('#textRedo').click();assert.equal(await page.locator('#body').inputValue(),'Edited text');await page.locator('#editorSearch').click();await page.locator('#innerSearch').fill('Migration');await page.locator('#nextHit').click();assert.equal(await page.locator('#title').evaluate(e=>e.selectionStart),0);await page.locator('#save').click();
 await page.locator('#notes .note').filter({hasText:'Edited text'}).waitFor();
 await page.locator('#undo').click();await page.locator('#notes .note').filter({hasText:'Привіт, PWA'}).waitFor();
 await page.locator('#redo').click();await page.locator('#notes .note').filter({hasText:'Edited text'}).waitFor();
 await page.locator('#searchToggle').click();await page.locator('#search').fill('Migration smoke');assert.equal(await page.locator('#notes .note').count(),1);assert.equal(await page.locator('#notes .groupToggle').count(),1);await page.locator('#searchClose').click();await page.locator('#sectionTitle').click();await page.locator('#quickSwitch [data-filter=all]').click();await page.locator('#drawerOpen').click();assert.equal(await page.locator('#drawerRows .drawerRow').count(),8);await page.locator('#drawerClose').click();
 await page.locator('#settings').click();await page.locator('#language').selectOption('de');assert.equal(await page.locator('html').getAttribute('lang'),'de');await page.locator('#close').click();
 await page.locator('#settings').click();await page.locator('#theme').selectOption('dark');await page.waitForFunction(()=>document.documentElement.dataset.theme==='dark');await page.locator('#close').click();await page.locator('#calendarOpen').click();assert.equal(await page.locator('#calendarGrid .dayCell').count(),42);await page.locator('#calendarClose').click();
 await page.locator('#settings').click();await page.locator('#appearanceOpen').click();
 await page.locator('#appearancePreset').selectOption('pixel');
 assert.equal(await page.locator('#appearancePreview').getAttribute('data-preset'),'pixel');
 await page.locator('#appearanceUndo').click();
 assert.equal(await page.locator('#appearancePreview').getAttribute('data-preset'),'standard');
 await page.locator('#appearanceRedo').click();
 assert.equal(await page.locator('#appearancePreview').getAttribute('data-preset'),'pixel');
 await page.locator('#appearanceApply').click();await page.waitForFunction(()=>document.documentElement.dataset.preset==='pixel');
 await page.locator('#appearanceUndo').click();await page.waitForFunction(()=>document.documentElement.dataset.preset==='standard');
 await page.locator('#appearanceRedo').click();await page.waitForFunction(()=>document.documentElement.dataset.preset==='pixel');
 await page.locator('#appearanceClose').click();await page.locator('#close').click();
 await page.locator('#settings').click();const download=page.waitForEvent('download');await page.locator('#zipExport').click();assert.equal((await download).suggestedFilename(),'notatky-backup.zip');await page.locator('#close').click();
 if(engine===chromium){await page.waitForFunction(()=>!!navigator.serviceWorker.controller,null,{timeout:20000});await context.setOffline(true);await page.reload();await ready();await page.locator('#notes .note').filter({hasText:'Edited text'}).waitFor();await context.setOffline(false);}
 await page.locator('#new').click();await page.locator('#title').fill('Recovery test');await page.locator('#body').fill('Unsaved text');await page.reload();await ready();await page.locator('#recoveryBanner').waitFor();await page.locator('#recoverDraft').click();assert.equal(await page.locator('#title').inputValue(),'Recovery test');assert.equal(await page.locator('#body').inputValue(),'Unsaved text');await page.locator('#save').click();await page.locator('#notes .note').filter({hasText:'Recovery test'}).waitFor();
 assert.deepEqual(errors,[]);
 console.log('Browser smoke passed:',process.env.PWA_BROWSER||'chromium');
}finally{await browser.close();}
