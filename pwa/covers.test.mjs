import test from 'node:test';import assert from 'node:assert/strict';import {crop,clip,splitEmoji,emojiSize,storeCover,mediaBytes,clearCover,darkInk} from './covers.mjs';
test('emoji graphemes and limit',()=>{assert.equal(splitEmoji('👨‍👩‍👧‍👦\n❤️').length,2);assert.equal(splitEmoji('😀'.repeat(12)).length,10);assert.equal(emojiSize(7),14);});
test('crop and clip rules',()=>{assert.deepEqual(crop(600,400,0,50,50),[0,100,600,200]);assert.deepEqual(clip(30000,5000,30000),[5000,15000]);assert.deepEqual(clip(100,90,0),[0,100]);});
test('chunked media round trip and removal',()=>{const n={id:1};const s={cover_media:[]};const b=new Uint8Array(70000).fill(42);storeCover(s,n,b,'preview','video',0,50,50,0,500);assert.deepEqual(mediaBytes(s,n),b);assert.equal(s.cover_media.length,2);clearCover(s,n);assert.equal(s.cover_media.length,0);});
test('contrast',()=>{assert.equal(darkInk([255,255,255,255]),true);assert.equal(darkInk([0,0,0,255]),false);});
