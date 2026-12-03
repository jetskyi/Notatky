import test from 'node:test';import assert from 'node:assert/strict';import {locatedHits} from './editor-ui.mjs';
test('inner search includes title and body with exact match priority',()=>{const r=locatedHits('Anime','anime\nanim','anime');assert.equal(r[0].title,true);assert.equal(r[1].title,false);assert.equal(r[0].score,100);});
