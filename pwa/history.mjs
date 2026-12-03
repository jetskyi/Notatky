// One durable chronology, with row-level deltas instead of whole media collections.
const copy=x=>structuredClone(x);
const eq=(a,b)=>JSON.stringify(a)===JSON.stringify(b);
const keys={notes:r=>String(r.id),cover_media:r=>r.note+':'+r.part,pwaAudio:r=>r.id,reminders:r=>String(r.id),reminder_history:r=>r.reminder+':'+r.due};
const rows=(s,k)=>new Map((s[k]||[]).map(r=>[keys[k](r),r]));
const value=(s,k)=>s[k]??null;
function journal(s){const h=s.pwaHistory;if(!h||!Array.isArray(h.past)||!Array.isArray(h.future))return {past:[],future:[],seq:0};const n=copy(h);let seq=Number(n.seq)||0;for(const p of n.past)if(!p.seq)p.seq=++seq;for(const p of [...n.future].reverse())if(!p.seq)p.seq=++seq;n.seq=Math.max(seq,...[...n.past,...n.future].map(p=>p.seq||0));return n;}
export function record(before,after,kind='notes'){
 const fields=[];
 for(const k of Object.keys(keys)){const a=rows(before,k),b=rows(after,k);for(const id of new Set([...a.keys(),...b.keys()])){const x=a.get(id)??null,y=b.get(id)??null;if(!eq(x,y))fields.push({key:k,id,before:copy(x),after:copy(y)});}}
 for(const k of ['appearanceHistory','pwaTheme'])if(!eq(value(before,k),value(after,k)))fields.push({key:k,before:copy(value(before,k)),after:copy(value(after,k))});
 if(!fields.length)return false;
 const h=journal(before);h.past.push({kind,fields,seq:++h.seq});h.past.sort((a,b)=>a.seq-b.seq);h.past=h.past.slice(-10);h.future=[];after.pwaHistory=h;return true;
}
function actual(s,f){return f.id===undefined?value(s,f.key):rows(s,f.key).get(f.id)??null;}
function matches(s,p,forward){return p.fields.every(f=>eq(actual(s,f),f[forward?'before':'after']));}
export function candidate(state,forward=false,kind=null){const h=state.pwaHistory,a=h?.[forward?'future':'past']||[];const indices=a.map((p,i)=>i).filter(i=>!kind||a[i].kind===kind);if(!indices.length)return -1;indices.sort((i,j)=>forward?(a[i].seq??-i)-(a[j].seq??-j):(a[j].seq??j)-(a[i].seq??i));const i=indices[0];return matches(state,a[i],forward)?i:-1;}
export function step(state,forward=false,kind=null){const h=journal(state);const src=forward?h.future:h.past,dst=forward?h.past:h.future;const view={...state,pwaHistory:h};const i=candidate(view,forward,kind);if(i<0)return false;const p=src[i];for(const f of p.fields){const v=f[forward?'after':'before'];if(f.id===undefined){if(v===null)delete state[f.key];else state[f.key]=copy(v);}else{const a=state[f.key]??=[],j=a.findIndex(r=>keys[f.key](r)===f.id);if(v===null){if(j>=0)a.splice(j,1);}else if(j>=0)a[j]=copy(v);else a.push(copy(v));state[f.key]=a;}}
 src.splice(i,1);dst.push(p);state.pwaHistory=h;return true;
}
