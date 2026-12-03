import test from 'node:test';import assert from 'node:assert/strict';import {draftRecord,readDraft,writeDraft,recoveryTarget} from './recovery.mjs';
const note={id:1,created:123,title:'old',body:'body',folder:'A'};
test('unchanged or blank new drafts need no recovery',()=>{assert.equal(draftRecord(note,'old','body'),null);assert.equal(draftRecord(null,'',' '),null);});
test('existing draft can be safely restored to its original note',()=>{const d=draftRecord(note,'new','edited');assert.deepEqual(recoveryTarget({notes:[note]},d),{kind:'existing',id:1});});
test('changed or missing note becomes independent recovered copy',()=>{const d=draftRecord(note,'new','edited');assert.equal(recoveryTarget({notes:[{...note,body:'different'}]},d).kind,'copy');assert.equal(recoveryTarget({notes:[]},d).kind,'copy');});
test('already persisted draft is not duplicated',()=>{const d=draftRecord(note,'new','edited');assert.equal(recoveryTarget({notes:[{...note,title:'new',body:'edited'}]},d).kind,'saved');});
test('draft storage round trips and invalid records are ignored',()=>{const m=new Map(),storage={getItem:k=>m.get(k),setItem:(k,v)=>m.set(k,v),removeItem:k=>m.delete(k)};const d=draftRecord(null,'test','text');writeDraft(storage,d);assert.deepEqual(readDraft(storage),d);writeDraft(storage,null);assert.equal(readDraft(storage),null);});
