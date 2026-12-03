// Vector geometry ported from Android MenuIcon.java, in its original 24x24 coordinate space.
const paths={
menu:'<path d="M4 6H20M4 12H20M4 18H20"/>',
home:'<path d="M3 11 12 3 21 11V21H3ZM9 21V15H15V21"/>',
folder:'<path d="M3 5H9L12 8H20Q22 8 22 10V19Q22 21 20 21H4Q2 21 2 19V7Q2 5 3 5Z"/>',
calendar:'<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10H21M8 3V7M16 3V7M8 14h.01M12 14h.01M16 14h.01M8 18h.01M12 18h.01M16 18h.01"/>',
star:'<polygon fill="currentColor" stroke="none" points="'+Array.from({length:10},(_,i)=>{const a=-Math.PI/2+i*Math.PI/5,r=i%2?4.5:10;return (12+Math.cos(a)*r).toFixed(3)+','+(12+Math.sin(a)*r).toFixed(3);}).join(' ')+'"/>',
audio:'<path d="M9 17V5L20 3V15"/><ellipse cx="6" cy="17" rx="3" ry="3"/><ellipse cx="17" cy="15" rx="3" ry="3"/>',
alarm:'<circle cx="12" cy="13" r="8"/><path d="M12 8V13L16 15M3 5 7 2M17 2 21 5M6 20 4 22M18 20 20 22"/>',
trash:'<path d="M4 6H20M9 6V3H15V6M6 6 7 21H17L18 6M10 10V17M14 10V17"/>',
settings:'<polygon points="'+Array.from({length:32},(_,i)=>{const a=i*Math.PI/16,r=i%4===0||i%4===3?8:10.3;return (12+Math.cos(a)*r).toFixed(3)+','+(12+Math.sin(a)*r).toFixed(3);}).join(' ')+'"/><circle cx="12" cy="12" r="3.7"/>',
check:'<path d="m4 12 5 5L20 6"/>',plus:'<path d="M5 12H19M12 5V19"/>',minus:'<path d="M5 12H19"/>',
search:'<circle cx="10" cy="10" r="6.8"/><path d="M15 15 21 21"/>',
image:'<rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8" cy="8" r="1.8"/><path d="M3 18 9 12 13 16 17 10 21 14"/>',
backup:'<rect x="3" y="4" width="18" height="5" rx="1"/><path d="M5 9V21H19V9M9 13H15"/>',
customize:'<path d="M3 6H21M3 12H21M3 18H21"/><path fill="currentColor" stroke="none" d="M7 3H10V9H7ZM15 9H18V15H15ZM9 15H12V21H9Z"/>',
theme:'<circle cx="12" cy="12" r="9"/><path fill="currentColor" d="M12 3A9 9 0 0 1 12 21Z"/>',
link:'<g transform="rotate(-42 12 12)"><rect x="2" y="8" width="11" height="8" rx="4"/><rect x="11" y="8" width="11" height="8" rx="4"/></g>',
undo:'<path d="M4 10 10 4M4 10 10 15M4 10C16 7 21 12 20 20"/>',
play:'<path d="M6 3 21 12 6 21Z"/>',
language:'<path d="M3 5H15M9 2V5M5 5Q7 12 15 15M13 5Q11 12 3 15M12 21 17 11 22 21M14 17H20"/>',
quick:'<path d="M13 2 4 14H11L10 22 20 10H13Z"/>',
info:'<circle cx="12" cy="12" r="9"/><path d="M12 11V17M12 7h.01"/>',
back:'<path d="M19 12H5M5 12 12 5M5 12 12 19"/>',
close:'<path d="M5 5 19 19M19 5 5 19"/>',
more:'<path d="M12 5h.01M12 12h.01M12 19h.01" stroke-width="3"/>',
pin:'<path d="M8 3H16L15 10 19 14V16H5V14L9 10ZM12 16V22"/>',
edit:'<path d="m4 20 1-5L16 4 20 8 9 19ZM13 7 17 11"/>',
up:'<path d="m5 15 7-7 7 7"/>',down:'<path d="m5 9 7 7 7-7"/>',left:'<path d="m15 5-7 7 7 7"/>',right:'<path d="m9 5 7 7-7 7"/>'
};paths.redo='<g transform="translate(24 0) scale(-1 1)">'+paths.undo+'</g>';
const pixelFolder='<g fill="currentColor" stroke="none"><path opacity=".27" d="M3 5H9V7H20V10H3Z"/><path opacity=".73" d="M3 4H9V5H11V6H20V7H21V10H20V7H11V6H9V5H3V12H2V5H3Z"/><path opacity=".125" d="M4 10H20V19H4Z"/><path d="M4 9H20V10H21V19H20V20H4V19H3V10H4ZM4 10V19H20V10Z" fill-rule="evenodd"/><path opacity=".63" d="M6 12H12V13H6ZM6 15H8V16H6ZM9 15H11V16H9ZM16 16H19V17H16Z"/><path d="M16 14H19V15H16Z"/></g>';
export function icon(name){const el=document.createElementNS('http://www.w3.org/2000/svg','svg');el.setAttribute('viewBox','0 0 24 24');el.setAttribute('fill','none');el.setAttribute('stroke','currentColor');el.setAttribute('stroke-width','1.8');el.setAttribute('stroke-linecap','round');el.setAttribute('stroke-linejoin','round');el.setAttribute('aria-hidden','true');el.classList.add('appIcon');el.innerHTML=name==='folder'?'<g class="smoothGlyph">'+paths.folder+'</g><g class="pixelGlyph">'+pixelFolder+'</g>':paths[name]||paths.info;return el;}
export function installIcons(){const map={back:'back',settings:'more',undo:'undo',redo:'redo',new:'plus',calendarOpen:'calendar',remindersOpen:'alarm',star:'star',pin:'pin',addAudio:'audio',mediaCover:'image',save:'check',drawUndo:'undo',drawRedo:'redo',viewerClose:'close',appearanceUndo:'undo',appearanceRedo:'redo',calendarClose:'close',calendarPrev:'left',calendarNext:'right',prevHit:'left',nextHit:'right',guidePrev:'left',guideNext:'right',guideClose:'close',appearanceClose:'close'};for(const [id,name] of Object.entries(map)){const b=document.getElementById(id);if(!b)continue;const label=b.getAttribute('aria-label')||b.textContent.trim();if(label)b.setAttribute('aria-label',label);if(['remindersOpen','mediaCover'].includes(id)){b.prepend(icon(name));b.classList.add('iconLabel');}else{b.replaceChildren(icon(name));b.classList.add('iconOnly');}}}
