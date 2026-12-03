import test from 'node:test';
import assert from 'node:assert/strict';
import {readBackup,emptyBackup,addNote,setFlag,setDeleted,showHeader,showCardPin,showItems} from './core.mjs';
test('legacy backup and independent flags',()=>{const s=readBackup({version:1,notes:[{id:7,body:'test',pinned:1}],reminders:[],extra:'keep'});assert.equal(s.notes[0].starred,1);setFlag(s.notes[0],'pinned',false);assert.equal(s.notes[0].starred,1);assert.equal(s.extra,'keep');assert.equal(addNote(s).id,8);});
test('high water mark survives export/import',()=>{const s=emptyBackup();s.noteIdFloor=99;assert.equal(addNote(readBackup(JSON.stringify(s))).id,100);});
test('trash and restore',()=>{const n=addNote(emptyBackup());setDeleted(n,true,123);setDeleted(n,true,456);assert.equal(n.deletedAt,123);setDeleted(n,false);assert.equal(n.deletedAt,0);});
test('pin grouping',()=>{assert.equal(showHeader(true,1),false);assert.equal(showHeader(true,2),true);assert.equal(showCardPin(true,true,2),false);assert.equal(showItems(true,true),false);});
test('reject invalid backup without mutating input',()=>{const a={version:8,notes:[{id:1,body:'x'},{id:1,body:'y'}],reminders:[]};assert.throws(()=>readBackup(a));assert.equal(a.notes[0].title,undefined);});
