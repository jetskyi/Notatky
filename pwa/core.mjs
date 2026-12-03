// First migration slice, based on Android Store.java (backup v8) and PinRules.java.
export const BACKUP_VERSION=8;
const clone=x=>structuredClone(x);
export const revision=s=>Number.isSafeInteger(s?.pwaRevision)&&s.pwaRevision>=0?s.pwaRevision:0;
export function nextRevision(current,expected){const n=revision(current);if(n!==expected)throw Object.assign(Error('Concurrent storage change'),{name:'StorageConflict'});if(n>=Number.MAX_SAFE_INTEGER)throw Error('Storage revision limit');return n+1;}
export function readBackup(input){
 const x=typeof input==='string'?JSON.parse(input):clone(input);
 if(!x||!Number.isInteger(x.version)||x.version<1||x.version>8||!Array.isArray(x.notes)||!Array.isArray(x.reminders))throw Error('Unsupported backup');
 const ids=new Set();if(x.pwaTheme!==undefined&&!['system','dark','light'].includes(x.pwaTheme))throw Error('Invalid theme');if(x.pwaAudio!==undefined&&!Array.isArray(x.pwaAudio))throw Error('Invalid audio list');
 x.notes=x.notes.map(n=>{
 if(!n||!Number.isSafeInteger(n.id)||n.id<1||ids.has(n.id)||typeof n.body!=='string')throw Error('Invalid note');
 ids.add(n.id);
 return {created:0,edited:0,pinned:0,deleted:0,title:'',folder:'',emoji:'',photo:'',cropZoom:0,cropX:50,cropY:50,mediaKind:'',clipStart:0,clipEnd:0,starred:n.pinned||0,deletedAt:0,...n};
 });
 for(const k of ['cover_media','reminder_history']){if(x[k]===undefined)x[k]=[];if(!Array.isArray(x[k]))throw Error('Invalid '+k);}
 x.noteIdFloor=x.notes.reduce((max,n)=>Math.max(max,n.id),Math.max(0,Number.isSafeInteger(x.noteIdFloor)?x.noteIdFloor:0));x.pwaRevision=revision(x);
 return x;
}
export function emptyBackup(){return readBackup({version:8,notes:[],reminders:[]});}
export function addNote(state,body='',title='',now=Date.now()){
 if(!Number.isSafeInteger(state.noteIdFloor+1))throw Error('Note ID limit reached');
 const id=++state.noteIdFloor;
 const n={id,body,title,created:now,edited:now,pinned:0,starred:0,deleted:0,deletedAt:0,emoji:'',photo:'',folder:'',cropZoom:0,cropX:50,cropY:50,mediaKind:'',clipStart:0,clipEnd:0};
 state.notes.push(n);return n;
}
export function setFlag(note,key,value){if(!['starred','pinned'].includes(key))throw Error('Invalid flag');note[key]=value?1:0;}
export function setDeleted(note,value,now=Date.now()){if(Boolean(note.deleted)===Boolean(value))return;note.deleted=value?1:0;note.deletedAt=value?now:0;}
export function showHeader(pinnedGroup,count){return !pinnedGroup||count>=2;}
export function showCardPin(pinned,pinnedGroup,count){return !!pinned&&(!pinnedGroup||count<2);}
export function showItems(header,collapsed){return !header||!collapsed;}
export function openDatabase(){return new Promise((resolve,reject)=>{const r=indexedDB.open('notatky-pwa',1);r.onupgradeneeded=()=>r.result.createObjectStore('state');r.onerror=()=>reject(r.error);r.onsuccess=()=>resolve(r.result);});}
export async function loadState(){const db=await openDatabase();try{return await new Promise((resolve,reject)=>{const r=db.transaction('state').objectStore('state').get('backup');r.onsuccess=()=>resolve(r.result?readBackup(r.result):emptyBackup());r.onerror=()=>reject(r.error);});}finally{db.close();}}
export async function saveState(state,expected=revision(state)){const valid=readBackup(state);const db=await openDatabase();try{await new Promise((resolve,reject)=>{const tx=db.transaction('state','readwrite'),store=tx.objectStore('state');let failure;tx.oncomplete=resolve;tx.onabort=()=>reject(failure||tx.error);tx.onerror=()=>reject(failure||tx.error);const req=store.get('backup');req.onsuccess=()=>{try{valid.pwaRevision=nextRevision(req.result,expected);store.put(valid,'backup');}catch(e){failure=e;tx.abort();}};});state.pwaRevision=valid.pwaRevision;return valid.pwaRevision;}finally{db.close();}}
