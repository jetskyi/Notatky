// A synchronous text-only recovery journal survives reloads without changing the saved note.
export const DRAFT_KEY='notatky-recovery-v1';
export function draftRecord(note,title,body,folder='',now=Date.now()){
 if(note?note.title===title&&note.body===body:!title.trim()&&!body.trim())return null;
 return {version:1,id:note?.id??null,created:note?.created??null,baseTitle:note?.title??'',baseBody:note?.body??'',title,body,folder:note?.folder??folder,time:now};
}
export function readDraft(storage,key=DRAFT_KEY){try{const d=JSON.parse(storage.getItem(key)||'null');if(!d||d.version!==1||!(d.id===null||Number.isSafeInteger(d.id)&&d.id>0)||!['title','body','baseTitle','baseBody','folder'].every(k=>typeof d[k]==='string'))return null;return d;}catch{return null;}}
export function writeDraft(storage,record,key=DRAFT_KEY){if(record)storage.setItem(key,JSON.stringify(record));else storage.removeItem(key);}
export function recoveryTarget(state,d){if(!d)return {kind:'none'};if(d.id===null)return {kind:'new'};const n=state.notes.find(n=>n.id===d.id&&!n.deleted&&n.created===d.created);if(n&&n.title===d.title&&n.body===d.body)return {kind:'saved'};if(n&&n.title===d.baseTitle&&n.body===d.baseBody)return {kind:'existing',id:n.id};return {kind:'copy'};}

export function tabDraftKey(session,makeId=()=>crypto.randomUUID()){let id;try{id=session.getItem('notatky-tab-id');if(!/^[a-zA-Z0-9-]{8,80}$/.test(id||'')){id=makeId();session.setItem('notatky-tab-id',id);}}catch{id=makeId();}return DRAFT_KEY+':'+id;}
export function listDrafts(storage,own){const out=[],keys=new Set();for(let i=0;i<storage.length;i++)keys.add(storage.key(i));if(own)keys.add(own);for(const key of keys){if(key!==DRAFT_KEY&&!key?.startsWith(DRAFT_KEY+':'))continue;const record=readDraft(storage,key);if(record)out.push({key,record});}return out.sort((a,b)=>Number(b.key===own)-Number(a.key===own)||(b.record.time||0)-(a.record.time||0));}
