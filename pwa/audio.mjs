// Port of AudioRules.java. UTF-16 offsets match Android and browser editors.
export const marker=id=>{if(!/^[0-9a-f]{32}$/.test(id))throw Error('Invalid audio ID');return '⟦audio:'+id+'⟧';};
export const matches=text=>[...text.matchAll(/⟦audio:([0-9a-f]{32})⟧/g)];
export const ids=text=>new Set(matches(text).map(m=>m[1]));
export function safeOffset(text,offset){let p=Math.max(0,Math.min(text.length,offset));for(const m of matches(text))if(p>m.index&&p<m.index+m[0].length)return m.index+m[0].length;if(p>0&&p<text.length&&/[\uD800-\uDBFF]/.test(text[p-1])&&/[\uDC00-\uDFFF]/.test(text[p]))p++;return p;}
export function insert(text,offset,id){const p=safeOffset(text,offset);return text.slice(0,p)+(p>0&&text[p-1]!=='\n'?'\n':'')+marker(id)+(p<text.length&&text[p]!=='\n'?'\n':'')+text.slice(p);}
export function move(text,start,end,offset,id){if(start<0||end>text.length||start>end||text.slice(start,end)!==marker(id))return text;const p=safeOffset(text,offset);if(p>=start&&p<=end)return text;return insert(text.slice(0,start)+text.slice(end),p>end?p-(end-start):p,id);}
export const searchable=text=>text.replace(/⟦audio:[0-9a-f]{32}⟧/g,m=>' '.repeat(m.length));
export const plain=(text,label='Аудіо')=>text.replace(/⟦audio:[0-9a-f]{32}⟧/g,()=>label);
export function time(ms){const s=Math.floor(Math.max(0,ms||0)/1000),pad=n=>String(n).padStart(2,'0');return s>=3600?Math.floor(s/3600)+':'+pad(Math.floor(s/60)%60)+':'+pad(s%60):Math.floor(s/60)+':'+pad(s%60);}
export function parts(text){let at=0;const out=[];for(const m of matches(text)){out.push({text:text.slice(at,m.index)});out.push({id:m[1],start:m.index,end:m.index+m[0].length});at=m.index+m[0].length;}out.push({text:text.slice(at)});return out;}
export function serializeParts(items){return items.map(p=>p.id?marker(p.id):p.text).join('');}
export function audioRefs(notes){return new Set(notes.flatMap(n=>[...ids(n.body)]));}
export function validateTracks(notes,tracks){const refs=audioRefs(notes),seen=new Set();for(const t of tracks){marker(t.id);if(seen.has(t.id)||!refs.has(t.id)||typeof t.name!=='string'||!Number.isFinite(t.duration)||t.duration<0)throw Error('Invalid audio manifest');seen.add(t.id);}if(seen.size!==refs.size)throw Error('Missing audio data');}
