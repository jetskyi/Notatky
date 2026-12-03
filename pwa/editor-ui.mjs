import {draftHistory} from './draft-history.mjs';
import {icon} from './icons.mjs';
import {tr,locale,t} from './i18n.mjs';
import {find} from './search.mjs';
import {dateParts} from './card-ui.mjs';
import {searchable,marker} from './audio.mjs';
const $=id=>document.getElementById(id);
export function locatedHits(title,body,query,fuzzy=true){return [...find(title,query,fuzzy).map(h=>({...h,title:true})),...find(searchable(body),query,fuzzy).map(h=>({...h,title:false}))].sort((a,b)=>b.score-a.score||Number(b.title)-Number(a.title)||a.start-b.start);}
export function setupEditor(api){
 let editing=false,deleted=false,recording=false;const history=draftHistory({title:'',body:''});
 const values=()=>{api.sync();return {title:$('title').value,body:$('body').value};};
 for(const [id,name] of [['editorEdit','edit'],['textUndo','undo'],['textRedo','redo'],['editorSearch','search'],['editorMore','more'],['noteReminder','alarm'],['noteInfo','info'],['addAudio','audio']]){const b=$(id);if(!b.getAttribute('aria-label'))b.setAttribute('aria-label',b.textContent.trim());b.replaceChildren(icon(name));b.classList.add('iconOnly');}
 function buttons(){const visible=!$('editor').hidden;$('editorEdit').hidden=!visible||editing||deleted;$('textUndo').hidden=!visible||!editing||!history.canUndo();$('textRedo').hidden=!visible||!editing||!history.canRedo();$('editorSearch').hidden=!visible;$('editorMore').hidden=!visible;$('save').hidden=!visible||!editing;$('editorFolder').disabled=deleted;document.body.classList.toggle('editorEditing',visible&&editing);$('title').hidden=visible&&!editing&&!$('title').value;}
 function readOnly(){const ro=!editing||deleted;$('editor').dataset.mode=ro?'read':'edit';for(const field of [$('title'),$('body'),...$('audioBlocks').querySelectorAll('textarea')])field.readOnly=ro;for(const b of $('audioBlocks').querySelectorAll('nav'))b.hidden=ro;buttons();}
 function start(note,edit){deleted=!!note?.deleted;editing=!!edit&&!deleted;history.reset(values());$('innerSearchBar').hidden=true;if(note?.created&&!editing){const date=dateParts(note.created);$('editorHeading').replaceChildren(Object.assign(document.createElement('span'),{textContent:date.day}),Object.assign(document.createElement('small'),{textContent:date.detail}));}else $('editorHeading').textContent=tr('Нотатка');$('editorFolder').textContent=note?.folder||t('no_folder');$('editorFolder').title=$('editorFolder').textContent;updateFlags(note);readOnly();}
 function changed(group){if(recording||!editing)return;history.record(values(),group);buttons();api.changed?.();}
 $('body').addEventListener('input',()=>changed('body'));$('title').addEventListener('input',()=>changed('title'));
 function move(forward){const v=history.step(forward);if(!v)return;recording=true;try{$('title').value=v.title;api.body(v.body);readOnly();api.changed?.();}finally{recording=false;}}
 $('textUndo').onclick=()=>move(false);$('textRedo').onclick=()=>move(true);
 $('editorEdit').onclick=()=>{if(deleted)return;editing=true;history.reset(values());$('editorHeading').textContent=tr('Нотатка');readOnly();$('body').hidden?$('audioBlocks').querySelector('textarea')?.focus():$('body').focus();};
 $('editorSearch').onclick=()=>{const bar=$('innerSearchBar');bar.hidden=!bar.hidden;if(!bar.hidden)$('innerSearch').focus();};
 $('editorMore').onclick=()=>$('noteActions').click();$('editorFolder').onclick=()=>$('noteActions').click();
 function updateFlags(note){$('star').setAttribute('aria-label',t(note?.starred?'unstar_note':'star_note'));$('pin').setAttribute('aria-label',t(note?.pinned?'unpin_note':'pin_note'));$('star').setAttribute('aria-pressed',String(!!note?.starred));$('pin').setAttribute('aria-pressed',String(!!note?.pinned));}return {start,close(){editing=false;buttons();},readOnly,editing:()=>editing,changed,buttons,updateFlags};
}
