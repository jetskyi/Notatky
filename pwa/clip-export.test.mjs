import test from 'node:test';import assert from 'node:assert/strict';import {dimensions,mp4Type} from './clip-export.mjs';
test('video dimensions are even and limited to 960 pixels',()=>{assert.deepEqual(dimensions(1920,1080),[960,540]);assert.deepEqual(dimensions(1080,1920),[540,960]);assert.deepEqual(dimensions(641,481),[640,480]);assert.throws(()=>dimensions(0,100));});
test('MP4 format is selected only when supported',()=>{assert.equal(mp4Type({isTypeSupported:s=>s==='video/mp4'}),'video/mp4');assert.equal(mp4Type({isTypeSupported:()=>false}),'');});
