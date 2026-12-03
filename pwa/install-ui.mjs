import {tr,errorText} from './i18n.mjs';
const $=id=>document.getElementById(id);
export function setupInstall(status){let promptEvent=null;
 window.addEventListener('beforeinstallprompt',e=>{e.preventDefault();promptEvent=e;});
 window.addEventListener('appinstalled',()=>{promptEvent=null;$('installNative').hidden=true;});
 $('installOpen').onclick=()=>{const installed=matchMedia('(display-mode: standalone)').matches||navigator.standalone===true;const ios=/iPad|iPhone|iPod/.test(navigator.userAgent)||(navigator.platform==='MacIntel'&&navigator.maxTouchPoints>1);$('installHelp').textContent=tr(installed?'Застосунок уже відкрито в установленому режимі.':ios?'У Safari на iPhone: Поділитися → На початковий екран.':'У браузері відкрийте меню та виберіть встановлення застосунку або додавання на головний екран.');$('installNative').hidden=installed||!promptEvent;$('installDialog').showModal();};
 $('installNative').onclick=async()=>{if(!promptEvent)return;const e=promptEvent;promptEvent=null;$('installNative').hidden=true;try{await e.prompt();await e.userChoice;}catch(err){status(errorText(err));}};
 $('installClose').onclick=()=>$('installDialog').close();
 $('storageProtect').onclick=async()=>{try{const granted=await navigator.storage?.persist?.();status(tr(granted?'Постійне сховище дозволено браузером. Резервні копії все одно потрібні.':'Браузер не надав постійне сховище. Зберігайте резервні копії.'));$('prefs').close();}catch(e){status(errorText(e));}};
}
