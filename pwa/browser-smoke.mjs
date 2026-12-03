// Real browser integration checks. Run with a local static server on port 8765.
import {chromium,webkit} from 'playwright';
import assert from 'node:assert/strict';
const engine=process.env.PWA_BROWSER==='webkit'?webkit:chromium;
const browser=await engine.launch({headless:true});
try{
 const context=await browser.newContext({viewport:{width:390,height:844},acceptDownloads:true});
 await context.addInitScript(()=>{if(window===window.top)localStorage.setItem('notatky-tour-done','yes');});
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
 assert.equal(await page.locator('#appearancePreview').getAttribute('data-preset'),'pixel');await page.waitForFunction(()=>document.querySelector('.sampleCard').style.getPropertyValue('--cyber-frame').includes('data:image/svg'));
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

 // Exercise real media imports, membership changes and a complete ZIP restore.
 await page.locator('#notes .note').filter({hasText:'Recovery test'}).click();
 await page.locator('#editorEdit').click();
 await page.locator('#emojiCover').click();await page.locator('#emojiGrid button').first().waitFor();
 await page.locator('#emojiGrid button').first().click();await page.locator('#emojiSave').click();
 await page.locator('#emojiDialog').waitFor({state:'hidden'});
 await page.locator('#mediaCover').click();
 const png=await page.evaluate(()=>{const c=document.createElement('canvas');c.width=120;c.height=40;const ctx=c.getContext('2d');ctx.fillStyle='#387c8d';ctx.fillRect(0,0,120,40);return c.toDataURL('image/png').split(',')[1];});
 await page.locator('#mediaFile').setInputFiles({name:'cover.png',mimeType:'image/png',buffer:Buffer.from(png,'base64')});
 await page.locator('#coverPreview img').waitFor();await page.locator('#coverSave').click();await page.locator('#coverDialog').waitFor({state:'hidden'});
 const wav=Buffer.alloc(44+16000);wav.write('RIFF',0);wav.writeUInt32LE(wav.length-8,4);wav.write('WAVEfmt ',8);wav.writeUInt32LE(16,16);wav.writeUInt16LE(1,20);wav.writeUInt16LE(1,22);wav.writeUInt32LE(8000,24);wav.writeUInt32LE(16000,28);wav.writeUInt16LE(2,32);wav.writeUInt16LE(16,34);wav.write('data',36);wav.writeUInt32LE(16000,40);
 await page.locator('#audioFile').setInputFiles({name:'test.wav',mimeType:'audio/wav',buffer:wav});
 await page.locator('#audioBlocks .audioCard').waitFor();await page.locator('#save').click();
 await page.locator('#notes .note.covered').waitFor();
 await page.locator('#drawerOpen').click();await page.locator('#drawerRows .drawerRow').nth(5).click();
 await page.locator('#folderName').fill('Media folder');
 await page.locator('#folderMembers .folderMember').filter({hasText:'Recovery test'}).locator('button').click();
 await page.locator('#saveFolder').click();await page.locator('#foldersDialog').waitFor({state:'hidden'});
 await page.locator('#settings').click();const zipDownload=page.waitForEvent('download');await page.locator('#zipExport').click();const archive=await zipDownload;const archivePath=await archive.path();
 await page.locator('#import').setInputFiles({name:'notatky-backup.zip',mimeType:'application/zip',buffer:await (await import('node:fs/promises')).readFile(archivePath)});await page.waitForFunction(()=>document.querySelector('#import').files.length===0);await page.locator('#close').click();
 await page.locator('#notes .note.covered').filter({hasText:'Recovery test'}).waitFor();
 await page.locator('#notes .note.covered').filter({hasText:'Recovery test'}).click();await page.locator('#audioBlocks .audioCard').waitFor();
 assert.equal(await page.locator('#audioBlocks .audioCard strong').textContent(),'test.wav');
 await page.locator('#editorMore').click();await page.locator('#noteLayout').click();assert.match(await page.locator('#layoutScope').inputValue(),/^n[0-9]+$/);await page.locator('#appearanceClose').click();await page.locator('#back').click();
 // A stale tab must never overwrite a newer committed note.
 const second=await context.newPage();await second.goto('http://127.0.0.1:8765/');await second.waitForFunction(()=>document.documentElement.dataset.ready==='true');
 await page.locator('#new').click();await page.locator('#title').fill('First tab');await second.locator('#new').click();await second.locator('#title').fill('Second tab draft');for(const [p,title] of [[page,'First tab'],[second,'Second tab draft']])await p.waitForFunction(title=>{const key='notatky-recovery-v1:'+sessionStorage.getItem('notatky-tab-id');return JSON.parse(localStorage.getItem(key)||'null')?.title===title;},title);assert.notEqual(await page.evaluate(()=>sessionStorage.getItem('notatky-tab-id')),await second.evaluate(()=>sessionStorage.getItem('notatky-tab-id')));await page.locator('#save').click();await page.locator('#notes .note').filter({hasText:'First tab'}).waitFor();
 await second.locator('#save').click();await second.locator('#conflictBanner').waitFor();
 await second.locator('#reloadConflict').click();await second.waitForFunction(()=>document.documentElement.dataset.ready==='true');await second.locator('#recoveryBanner').waitFor();await second.locator('#recoverDraft').click();await second.locator('#save').click();
 await second.locator('#notes .note').filter({hasText:'First tab'}).waitFor();await second.locator('#notes .note').filter({hasText:'Second tab draft'}).waitFor();await second.close();

 await page.reload();await ready();
 await page.locator('#settings').click();await page.locator('#txtOpen').click();
 await page.locator('#txtFiles').setInputFiles({name:'imported.txt',mimeType:'text/plain',buffer:Buffer.from('Imported first\n\n────────\n\nImported second')});
 await page.locator('#txtPrepare').click();await page.waitForFunction(()=>document.querySelectorAll('#txtPreview article').length===2);await page.locator('#txtApply').click();await page.waitForFunction(()=>document.querySelector('#txtPreview').children.length===0);await page.locator('#txtClose').click();await page.locator('#close').click();
 await page.locator('#notes .note').filter({hasText:'Imported first'}).waitFor();
 await page.locator('#notes .note').filter({hasText:'Imported first'}).click();await page.locator('#noteReminder').click();await page.locator('#reminderTitle').fill('Browser reminder');await page.locator('#reminderSave').click();await page.locator('#reminderEdit').waitFor({state:'hidden'});await page.locator('#back').click();
 await page.locator('#drawerOpen').click();await page.locator('#drawerRows .drawerRow').nth(4).click();await page.locator('#reminderList').filter({hasText:'Browser reminder'}).waitFor();await page.locator('#remindersClose').click();
 await page.locator('#notes .note').filter({hasText:'Imported second'}).click();await page.locator('#trash').click();await page.locator('#editor').waitFor({state:'hidden'});
 await page.locator('#sectionTitle').click();await page.locator('#quickSwitch [data-filter=trash]').click();await page.locator('#notes .note').filter({hasText:'Imported second'}).click();await page.locator('#trash').click();await page.locator('#editor').waitFor({state:'hidden'});await page.locator('#sectionTitle').click();await page.locator('#quickSwitch [data-filter=all]').click();
 await page.locator('#notes .note').filter({hasText:'Imported second'}).waitFor();
 await page.locator('#settings').click();await page.locator('#guideOpen').click();await page.locator('#guideExample iframe').waitFor();assert.equal(await page.locator('#guideTopic option').count(),12);await page.locator('#guideTopic').selectOption('3');await page.locator('#guideExample iframe').waitFor();await page.locator('#guideClose').click();await page.locator('#close').click();
 await page.locator('#notes .note').filter({hasText:'Imported second'}).click();await page.locator('#mediaCover').click();await page.locator('#drawOpen').click();const rect=await page.locator('#drawCanvas').boundingBox();await page.mouse.move(rect.x+rect.width/2,rect.y+rect.height/2);await page.mouse.down();await page.mouse.move(rect.x+rect.width*.65,rect.y+rect.height*.55);await page.mouse.up();assert.equal(await page.locator('#drawUndo').isEnabled(),true);await page.locator('#drawUndo').click();await page.locator('#drawRedo').click();await page.locator('#drawPreview').click();await page.locator('#coverPreview img').waitFor();await page.locator('#coverSave').click();await page.locator('#coverDialog').waitFor({state:'hidden'});await page.locator('#back').click();
 for(const width of [320,390,1280]){await page.setViewportSize({width,height:844});assert.ok(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth+1),'home overflow at '+width);}
 assert.deepEqual(errors,[]);
 console.log('Browser smoke passed:',process.env.PWA_BROWSER||'chromium');
}finally{await browser.close();}
