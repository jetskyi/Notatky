import {icon} from './icons.mjs';
import {t,tr} from './i18n.mjs';
import {matchesQuick} from './quick.mjs';
const $=id=>document.getElementById(id);
export function setupShell(api){
 const drawer=$('drawerDialog'),quick=$('quickSwitch'),options=$('homeOptions');
 const glyph=(id,name)=>{$(id).replaceChildren(icon(name));$(id).classList.add('iconOnly');};
 for(const [id,name] of [['drawerOpen','menu'],['drawerClose','back'],['drawerBulk','more'],['searchToggle','search'],['searchClose','close'],['calendarOpen','calendar']])glyph(id,name);
 function closeDrawer(){if(drawer.open)drawer.close();}
 function showOptions(){closeDrawer();options.hidden=false;const dialog=$('homeOptionsDialog');if(!dialog.open)dialog.showModal();}
 const searchBar=$('searchBar');$('sectionTitle').parentElement.append(searchBar);
 function search(open){$('searchBar').hidden=!open;$('sectionTitle').hidden=open;$('searchToggle').setAttribute('aria-expanded',String(open));if(open)$('search').focus();else{$('search').value='';api.render();}}
 $('searchToggle').onclick=()=>search($('searchBar').hidden);$('searchClose').onclick=()=>search(false);
 $('sectionTitle').onclick=()=>quick.showModal();$('quickSwitchClose').onclick=()=>quick.close();
 $('drawerClose').onclick=closeDrawer;$('drawerBulk').onclick=()=>{closeDrawer();$('bulkOpen').click();};$('drawerOptions').onclick=showOptions;$('homeOptionsClose').onclick=()=>$('homeOptionsDialog').close();$('homeOptionsDialog').addEventListener('close',()=>{options.hidden=true;});
 function rows(){const state=api.getState();if(!state)return;const target=$('drawerRows');target.replaceChildren();const active=state.notes.filter(n=>!n.deleted);
 const actions=[['home',t('s004'),active.length,()=>api.choose('all')],['calendar',tr('Календар'),null,()=>$('calendarOpen').click()],['star',t('starred'),active.filter(n=>n.starred).length,()=>api.choose('star')],['audio',t('quick_audio'),active.filter(n=>matchesQuick(state,n,'audio')).length,()=>api.choose('audio')],['alarm',tr('Нагадування'),state.reminders.filter(r=>!r.done).length,()=>$('remindersOpen').click()],['folder',tr('Папки'),null,()=>{$('manageFolder').click();}],['trash',t('s003'),state.notes.length-active.length,()=>api.choose('trash')],['settings',tr('Налаштування'),null,()=>$('settings').click()]];
 for(const [name,label,count,run] of actions){const b=document.createElement('button');b.className='drawerRow';b.dataset.kind=name;const text=document.createElement('span');text.textContent=label;b.append(icon(name),text);if(count!==null){const countEl=document.createElement('small');countEl.textContent=count;b.append(countEl);}b.onclick=()=>{closeDrawer();run();};target.append(b);}
 }
 $('drawerOpen').onclick=()=>{rows();drawer.showModal();};
 drawer.addEventListener('click',e=>{if(e.target===drawer){const r=drawer.getBoundingClientRect();if(e.clientX>r.right||e.clientY>r.bottom||e.clientY<r.top)closeDrawer();}});
 let timer=null,origin=null,triggered=false;const home=$('home');
 const clear=()=>{clearTimeout(timer);timer=null;origin=null;};
 home.addEventListener('pointerdown',e=>{triggered=false;if(e.button!==0||e.target.closest('.note,button,input,select,label,dialog,textarea'))return;origin=[e.clientX,e.clientY];timer=setTimeout(()=>{triggered=true;$('bulkOpen').click();clear();},550);});
 home.addEventListener('pointermove',e=>{if(origin&&Math.hypot(e.clientX-origin[0],e.clientY-origin[1])>12)clear();});
 for(const event of ['pointerup','pointercancel','pointerleave'])home.addEventListener(event,clear);
 home.addEventListener('contextmenu',e=>{if(triggered||!e.target.closest('button,input,select,label,dialog'))e.preventDefault();});
 return {showOptions,section(label){$('sectionTitle').textContent=label+' ▾';},editor(open){document.body.classList.toggle('editorVisible',open);if(open){$('searchBar').hidden=true;}else{$('searchBar').hidden=$('searchToggle').getAttribute('aria-expanded')!=='true';}for(const id of ['drawerOpen','sectionTitle','calendarOpen','searchToggle'])$(id).hidden=open;if(!open&&!$('searchBar').hidden)$('sectionTitle').hidden=true;$('editorHeading').hidden=!open;$('globalHistory').classList.toggle('editingHistory',open);},closeQuick(){if(quick.open)quick.close();},rows};
}
