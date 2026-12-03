// A synchronous text-only recovery journal survives reloads without changing the saved note.
export const DRAFT_KEY='notatky-recovery-v1';
export function draftRecord(note,title,body,folder='',now=Date.now()){
 if(note?note.title===title&&note.body===body:!title.trim()&&!body.trim())return null;
 return {version:1,id:note?.id??null,created:note?.created??null,baseTitle:note?.title??'',baseBody:note?.body??'',title,body,folder:note?.folder??folder,time:now};
}
export function readDraft(storage){try{const d=JSON.parse(storage.getItem(DRAFT_KEY)||'null');if(!d||d.version!==1||!(d.id===null||Number.isSafeInteger(d.id)&&d.id>0)||!['title','body','baseTitle','baseBody','folder'].every(k=>typeof d[k]==='string'))return null;return d;}catch{return null;}}
export function writeDraft(storage,record){if(record)storage.setItem(DRAFT_KEY,JSON.stringify(record));else storage.removeItem(DRAFT_KEY);}
export function recoveryTarget(state,d){if(!d)return {kind:'none'};if(d.id===null)return {kind:'new'};const n=state.notes.find(n=>n.id===d.id&&!n.deleted&&n.created===d.created);if(n&&n.title===d.title&&n.body===d.body)return {kind:'saved'};if(n&&n.title===d.baseTitle&&n.body===d.baseBody)return {kind:'existing',id:n.id};return {kind:'copy'};}
