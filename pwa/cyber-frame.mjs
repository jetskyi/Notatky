import {frameColors} from './appearance.mjs';
// Integer rectangular trim follows CyberFrame.java. SVG scales only its long edges.
export function cyberFrame(width,height,unit=1){const w=Math.floor(width),h=Math.floor(height),u=Math.max(1,Math.floor(unit));if(w<34*u||h<28*u)return [];const out=[];const r=(role,x,y,a,b)=>{if(a>x&&b>y)out.push({role,x,y,width:a-x,height:b-y});};
r('low',3*u,0,w-3*u,u);r('low',0,3*u,u,h-3*u);r('low2',3*u,h-u,w-3*u,h);r('low2',w-u,3*u,w,h-3*u);
r('accent',2*u,0,12*u,2*u);r('accent',0,2*u,2*u,10*u);r('accent',2*u,2*u,4*u,4*u);
r('secondary',w-12*u,h-2*u,w-2*u,h);r('secondary',w-2*u,h-10*u,w,h-2*u);r('secondary',w-4*u,h-4*u,w-2*u,h-2*u);
r('secondary',w-8*u,2*u,w-3*u,3*u);r('accent',3*u,h-3*u,8*u,h-2*u);
if(w>=100*u){r('low',15*u,2*u,26*u,3*u);r('accent',28*u,2*u,30*u,3*u);r('low2',w-28*u,h-3*u,w-16*u,h-2*u);}return out;}
export function frameImage(width,height,surface,accent,secondary){const p=frameColors(surface,accent,secondary),rects=cyberFrame(width,height);if(!rects.length)return 'none';const body=rects.map(r=>'<rect x="'+r.x+'" y="'+r.y+'" width="'+r.width+'" height="'+r.height+'" fill="#'+p[r.role]+'"/>').join('');return 'url("data:image/svg+xml,'+encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" width="'+Math.floor(width)+'" height="'+Math.floor(height)+'" shape-rendering="crispEdges">'+body+'</svg>')+'")';}
let observer;const observed=new Set();
export function resetFrames(){observer?.disconnect();observed.clear();}
export function applyFrame(el,surface,accent,secondary){if(!observer)observer=new ResizeObserver(entries=>{for(const e of entries){const a=e.target._frameColors;if(!a)continue;const w=e.target.clientWidth,h=e.target.clientHeight;e.target.style.setProperty('--cyber-frame',frameImage(w,h,...a));}});el._frameColors=[surface,accent,secondary];el.classList.add('cyberFrame');observed.add(el);observer.observe(el);const w=el.clientWidth,h=el.clientHeight;if(w&&h)el.style.setProperty('--cyber-frame',frameImage(w,h,surface,accent,secondary));}
