// Validate imported data before any durable replacement. Keep unknown Android metadata.
import {readBackup} from './core.mjs';
import {audioRefs,validateTracks} from './audio.mjs';
import {MAX_BYTES} from './covers.mjs';
const number=(v,min=0,max=Number.MAX_SAFE_INTEGER)=>Number.isSafeInteger(v)&&v>=min&&v<=max;
const text=(v)=>typeof v==='string';
function bytes(s,max){if(!text(s)||s.length>Math.ceil(max/3)*4+4||!/^[A-Za-z0-9+/]*={0,2}$/.test(s)||s.length%4===1)throw Error('Invalid media data');let length;try{length=atob(s).length;}catch{throw Error('Invalid media data');}if(length>max)throw Error('Media limit');return length;}
export function validateImport(input){const s=readBackup(input),ids=new Set(s.notes.map(n=>n.id));
 for(const n of s.notes){for(const k of ['body','title','folder','emoji','photo','mediaKind'])if(!text(n[k]))throw Error('Invalid note '+k);for(const k of ['created','edited','deletedAt','clipStart','clipEnd'])if(!number(n[k]))throw Error('Invalid note '+k);for(const k of ['starred','pinned','deleted']){if(!number(n[k]))throw Error('Invalid note flag');n[k]=Number(!!n[k]);}for(const k of ['cropZoom','cropX','cropY']){if(!Number.isFinite(n[k]))throw Error('Invalid crop');n[k]=Math.max(0,Math.min(100,Math.round(n[k])));}if(n.photo)bytes(n.photo,MAX_BYTES);}
 const media=new Map();for(const p of s.cover_media){if(!p||!ids.has(p.note)||!number(p.part)||!text(p.data))throw Error('Invalid cover part');let group=media.get(p.note);if(!group){group=new Map();media.set(p.note,group);}if(group.has(p.part))throw Error('Duplicate cover part');const length=bytes(p.data,65536);if(!length)throw Error('Empty cover part');group.set(p.part,length);}
 for(const group of media.values()){let total=0;for(let i=0;i<group.size;i++){if(!group.has(i))throw Error('Missing cover part');total+=group.get(i);}if(total>MAX_BYTES)throw Error('Cover limit');}
 const reminders=new Set();for(const r of s.reminders){if(!r||!number(r.id,1)||reminders.has(r.id)||!number(r.note)||!text(r.title)||!number(r.due)||!number(r.repeatMs)||!number(r.done,0,2))throw Error('Invalid reminder');reminders.add(r.id);}
 const occurrences=new Set();for(const r of s.reminder_history){if(!r||!number(r.reminder,1)||!number(r.note)||!number(r.due)||!text(r.title))throw Error('Invalid reminder history');const key=r.reminder+':'+r.due;if(occurrences.has(key))throw Error('Duplicate reminder occurrence');occurrences.add(key);}
 const refs=audioRefs(s.notes),tracks=s.pwaAudio||[];if(tracks.some(t=>!t||!text(t.id)))throw Error('Invalid audio');const seen=new Set();for(const t of tracks){if(seen.has(t.id)||!text(t.name)||!Number.isFinite(t.duration)||t.duration<0||!/^[0-9a-f]{32}$/.test(t.id))throw Error('Invalid audio track');seen.add(t.id);if(!bytes(t.data,20*1024*1024))throw Error('Empty audio');}validateTracks(s.notes,tracks.filter(t=>refs.has(t.id)));s.pwaAudio=tracks.filter(t=>refs.has(t.id));delete s.pwaHistory;delete s.pwaRevision;return s;
}
export function backupSummary(s){return {notes:s.notes.filter(n=>!n.deleted).length,trash:s.notes.filter(n=>n.deleted).length,reminders:s.reminders.length,audio:(s.pwaAudio||[]).length,covers:s.notes.filter(n=>n.photo||n.emoji).length};}
