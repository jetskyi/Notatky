// Home result ranking and preview windows, matching Android's exact/similar groups.
import {find} from './search.mjs';
import {searchable} from './audio.mjs';
export function rankNotes(notes,query,fuzzy=true){return notes.map((note,index)=>{const body=find(searchable(note.body),query,fuzzy),title=find(note.title||'',query,fuzzy);return {note,index,hit:body[0]||null,score:Math.max(body[0]?.score||0,title[0]?.score||0)};}).filter(r=>r.score>0).sort((a,b)=>b.score-a.score||a.index-b.index);}
export function previewWindow(body,hit,full=false){if(full||!hit)return body;const start=Math.max(0,hit.start-18,body.lastIndexOf('\n',Math.max(0,hit.start-1))+1),end=Math.min(body.length,Math.max(start+160,hit.end));return (start?'… ':'')+body.slice(start,end)+(end<body.length?' …':'');}
export function searchGroups(rows){const groups=new Map();for(const r of rows){const k=r.score===100?'search:exact':'search:similar';if(!groups.has(k))groups.set(k,[]);groups.get(k).push(r.note);}return [...groups];}
