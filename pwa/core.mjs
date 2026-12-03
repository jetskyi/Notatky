// First migration slice, based on Android Store.java (backup v8) and PinRules.java.
export const BACKUP_VERSION=8;
const clone=x=>JSON.parse(JSON.stringify(x));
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
 x.noteIdFloor=Math.max(Number.isSafeInteger(x.noteIdFloor)?x.noteIdFloor:0,...x.notes.map(n=>n.id),0);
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
export async function saveState(state){const valid=readBackup(state);const db=await openDatabase();try{await new Promise((resolve,reject)=>{const tx=db.transaction('state','readwrite');tx.oncomplete=resolve;tx.onabort=()=>reject(tx.error);tx.onerror=()=>reject(tx.error);tx.objectStore('state').put(valid,'backup');});}finally{db.close();}}
