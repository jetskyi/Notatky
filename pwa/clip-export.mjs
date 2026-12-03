// Browser equivalent of Android ClipExport: a silent, bounded MP4 clip.
// No audio track is connected to the recorder; original pixels are retained before card cropping.
import {clip,MAX_BYTES} from './covers.mjs';
export const dimensions=(w,h)=>{if(!Number.isFinite(w)||!Number.isFinite(h)||w<1||h<1)throw Error('Invalid video dimensions');const f=Math.min(1,960/Math.max(w,h));return [w,h].map(n=>Math.max(2,Math.floor(n*f/2)*2));};
export function mp4Type(Recorder=globalThis.MediaRecorder){if(!Recorder?.isTypeSupported)return '';return ['video/mp4;codecs=avc1.42001f','video/mp4;codecs=avc1','video/mp4'].find(t=>Recorder.isTypeSupported(t))||'';}
export function canExport(){return !!mp4Type()&&typeof HTMLCanvasElement.prototype.captureStream==='function';}
function abortError(){return new DOMException('Canceled','AbortError');}
function wait(el,event,signal,timeout=15000){return new Promise((resolve,reject)=>{let timer;const clean=()=>{clearTimeout(timer);el.removeEventListener(event,ok);el.removeEventListener('error',bad);signal?.removeEventListener('abort',cancel);};const ok=()=>{clean();resolve();},bad=()=>{clean();reject(Error('Video decoding failed'));},cancel=()=>{clean();reject(abortError());};if(signal?.aborted)return cancel();el.addEventListener(event,ok,{once:true});el.addEventListener('error',bad,{once:true});signal?.addEventListener('abort',cancel,{once:true});timer=setTimeout(bad,timeout);});}
export async function exportClip(input,start,end,{signal,onProgress=()=>{}}={}){
 const type=mp4Type();if(!canExport())throw Error('MP4 encoder unavailable');if(signal?.aborted)throw abortError();
 const url=URL.createObjectURL(input instanceof Blob?input:new Blob([input],{type:'video/mp4'})),v=document.createElement('video');let stream,recorder,raf=0,timer,abort;
 try{
  v.muted=true;v.playsInline=true;v.preload='auto';const loaded=wait(v,'loadeddata',signal);v.src=url;await loaded;
  const [a,b]=clip(Math.round(v.duration*1000),start,end);const c=document.createElement('canvas');[c.width,c.height]=dimensions(v.videoWidth,v.videoHeight);const ctx=c.getContext('2d',{alpha:false});
  if(Math.abs(v.currentTime-a/1000)>.001){const seek=wait(v,'seeked',signal);v.currentTime=a/1000;await seek;}
  ctx.drawImage(v,0,0,c.width,c.height);stream=c.captureStream(30);recorder=new MediaRecorder(stream,{mimeType:type,videoBitsPerSecond:2000000});
  const result=await new Promise((resolve,reject)=>{const chunks=[];let size=0,settled=false;const finish=(error,blob)=>{if(settled)return;settled=true;clearTimeout(timer);cancelAnimationFrame(raf);v.pause();error?reject(error):resolve(blob);};abort=()=>finish(abortError());signal?.addEventListener('abort',abort,{once:true});if(signal?.aborted)return abort();
   recorder.ondataavailable=e=>{if(e.data.size){size+=e.data.size;if(size>MAX_BYTES){finish(Error('Video clip too large'));return;}chunks.push(e.data);}};
   recorder.onerror=e=>finish(e.error||Error('Video encoding failed'));recorder.onstop=()=>finish(null,new Blob(chunks,{type:'video/mp4'}));
   const tick=()=>{if(settled)return;if(signal?.aborted||document.hidden){finish(abortError());return;}try{ctx.drawImage(v,0,0,c.width,c.height);onProgress(Math.min(1,Math.max(0,(v.currentTime*1000-a)/(b-a))));if(v.ended||v.currentTime*1000>=b){v.pause();if(recorder.state!=='inactive')recorder.stop();return;}raf=requestAnimationFrame(tick);}catch(e){finish(e);}};
   try{recorder.start(100);v.play().then(()=>{if(!settled)tick();},e=>finish(e));timer=setTimeout(()=>finish(Error('Video encoding timed out')),Math.max(15000,b-a+8000));}catch(e){finish(e);}
  });
  if(!result.size||result.size>MAX_BYTES)throw Error('Invalid encoded clip');const check=document.createElement('video'),out=URL.createObjectURL(result);try{const metadata=wait(check,'loadedmetadata',signal);check.src=out;await metadata;const duration=Math.round(check.duration*1000);if(!Number.isFinite(duration)||duration<1||duration>10250||Math.abs(duration-(b-a))>500)throw Error('Invalid encoded duration');return {bytes:new Uint8Array(await result.arrayBuffer()),duration};}finally{check.removeAttribute('src');check.load();URL.revokeObjectURL(out);}
 }finally{clearTimeout(timer);cancelAnimationFrame(raf);if(abort)signal?.removeEventListener('abort',abort);if(recorder&&recorder.state!=='inactive'){try{recorder.stop();}catch{}}stream?.getTracks().forEach(t=>t.stop());v.pause();v.removeAttribute('src');v.load();URL.revokeObjectURL(url);}
}
