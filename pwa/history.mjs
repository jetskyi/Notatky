// Shared chronology; patches isolate unrelated changes and preserve reminder delivery.
const copy=x=>structuredClone(x);
const eq=(a,b)=>JSON.stringify(a)===JSON.stringify(b);
export function record(before,after,kind='notes'){
 const patch={kind,fields:[]};
 for(const k of ['notes','cover_media','pwaAudio','appearanceHistory']){
 if(!eq(before[k],after[k]))patch.fields.push({key:k,before:copy(before[k]??null),after:copy(after[k]??null)});
 }
 if(!patch.fields.length)return false;
 const h=copy(before.pwaHistory||{past:[],future:[]});h.past.push(patch);h.past=h.past.slice(-10);h.future=[];after.pwaHistory=h;
 return true;
}
export function candidate(state,forward=false,kind=null){const a=state.pwaHistory?.[forward?'future':'past']||[];for(let i=a.length-1;i>=0;i--)if(!kind||a[i].kind===kind)return i;return -1;}
export function step(state,forward=false,kind=null){
 const h=state.pwaHistory;if(!h)return false;const source=forward?h.future:h.past,target=forward?h.past:h.future,i=candidate(state,forward,kind);if(i<0)return false;const patch=source[i],from=forward?'before':'after',to=forward?'after':'before';
 // Refuse conflicting replay rather than overwrite newer changes.
 for(const f of patch.fields)if(!eq(state[f.key]??null,f[from]))return false;
 for(const f of patch.fields){if(f[to]===null)delete state[f.key];else state[f.key]=copy(f[to]);}
 source.splice(i,1);target.push(patch);return true;
}
