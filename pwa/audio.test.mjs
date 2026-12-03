import test from 'node:test';import assert from 'node:assert/strict';import {marker,insert,move,safeOffset,parts,serializeParts,searchable,time,validateTracks} from './audio.mjs';
const id='a'.repeat(32);
test('marker insertion preserves paragraph and Unicode boundaries',()=>{assert.equal(insert('abc',1,id),'a\n'+marker(id)+'\nbc');assert.equal(safeOffset('😀',1),2);assert.equal(safeOffset(marker(id),5),marker(id).length);});
test('move and parts roundtrip',()=>{const t=insert('one\ntwo',4,id);assert.equal(serializeParts(parts(t)),t);const at=t.indexOf(marker(id));assert.ok(move(t,at,at+marker(id).length,t.length,id).endsWith(marker(id)));});
test('search offsets and playback time',()=>{const t=marker(id)+'abc';assert.equal(searchable(t).length,t.length);assert.equal(time(3661000),'1:01:01');});
test('manifest validation',()=>{const notes=[{body:marker(id)}];assert.doesNotThrow(()=>validateTracks(notes,[{id,name:'song',duration:1000}]));assert.throws(()=>validateTracks(notes,[]));});
