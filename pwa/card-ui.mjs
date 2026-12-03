import {cardPresentation,layoutSpec} from './appearance.mjs';
import {icon} from './icons.mjs';
import {locale,t} from './i18n.mjs';
import {plain} from './audio.mjs';
import {previewWindow} from './search-list.mjs';
const formatters=new Map();export function dateParts(ms,lang=locale){if(!formatters.has(lang))formatters.set(lang,[new Intl.DateTimeFormat(lang,{day:'numeric',month:'long',year:'numeric'}),new Intl.DateTimeFormat(lang,{weekday:'long'}),new Intl.DateTimeFormat(lang,{hour:'2-digit',minute:'2-digit',hourCycle:'h23'})]);const date=new Date(ms),[day,weekday,time]=formatters.get(lang).map(f=>f.format(date));return {day,detail:weekday.charAt(0).toLocaleUpperCase(lang)+weekday.slice(1)+', '+time};}
const make=(tag,cls,text)=>{const el=document.createElement(tag);if(cls)el.className=cls;if(text!==undefined)el.textContent=text;return el;};
function action(name,label,run){const b=make('button','cardAction');b.type='button';b.setAttribute('aria-label',label);b.title=label;b.append(icon(name));b.onclick=e=>{e.stopPropagation();run();};return b;}
export function noteCard(n,style,{sort='created',hit=null,showPin=false,trash=false,daysLeft=0,open,menu,view,toggle,emoji}){
 const p=cardPresentation(layoutSpec(style,false,'n'+n.id),{photo:!!n.photo,trash,title:!!n.title});
 const b=make('div','note');b.tabIndex=0;b.setAttribute('role','button');b.setAttribute('aria-label',n.title||plain(previewWindow(n.body,null,false,160),t('audio_title')).slice(0,120)||t('s017'));b.dataset.noteId=n.id;b.classList.toggle('stackedCard',p.stacked);
 const content=make('div','cardContent'),dates=make('div','cardDates'),words=make('div','cardWords'),details=make('div','cardDetails'),line=make('div','cardTextLine');
 const dt=dateParts(sort==='edited'?(n.edited||n.created):n.created);dates.append(make('div','cardDate',dt.day),make('small','cardWeekday',dt.detail));if(trash)dates.append(make('small','cardExpiry',t('trash_days_left',daysLeft)));
 if(n.title)words.append(make('strong','cardTitle',n.title));const snippet=plain(previewWindow(n.body,hit,p.full,layoutSpec(style,false,'n'+n.id)[3]>0?12000:240),t('audio_title'));words.append(make('span','cardSnippet',snippet.trim()?snippet:n.title?'':t('s017')));
 line.append(words);if(n.photo&&!trash)line.append(action('image',t('cover_view'),()=>view(n)));
 if(n.starred||showPin){const marks=make('div','cardMarks');if(n.starred){const star=action('star',t('unstar_note'),()=>toggle(n,'starred'));star.classList.add('cardStar');star.disabled=trash;marks.append(star);}if(showPin){const pin=action('pin',t('unpin_note'),()=>toggle(n,'pinned'));pin.classList.add('cardPin');pin.disabled=trash;marks.append(pin);}line.append(marks);}
 details.append(line);content.append(dates,details);b.append(content);
 b.onclick=e=>{if(!e.target.closest('button'))open(n.id);};b.onkeydown=e=>{if(e.target===b&&['Enter',' '].includes(e.key)){e.preventDefault();open(n.id);}};b.oncontextmenu=e=>{if(e.target.closest('button'))return;e.preventDefault();menu(n.id);};
 let timer=null,point=null,held=false;const cancel=()=>{clearTimeout(timer);timer=null;point=null;};b.addEventListener('pointerdown',e=>{held=false;if(e.button!==0||e.target.closest('button'))return;point=[e.clientX,e.clientY];timer=setTimeout(()=>{held=true;menu(n.id);cancel();},550);});b.addEventListener('pointermove',e=>{if(point&&Math.hypot(e.clientX-point[0],e.clientY-point[1])>12)cancel();});for(const event of ['pointerup','pointercancel','pointerleave'])b.addEventListener(event,cancel);b.addEventListener('click',e=>{if(held){e.stopImmediatePropagation();held=false;}},true);
 b.attachEmoji=el=>{el.setAttribute('aria-label',t('cover_emoji'));if(!trash){el.tabIndex=0;el.setAttribute('role','button');el.onclick=e=>{e.stopPropagation();emoji(n.id);};el.onkeydown=e=>{if(['Enter',' '].includes(e.key)){e.preventDefault();e.stopPropagation();emoji(n.id);}};}details.append(el);};
 return b;
}
