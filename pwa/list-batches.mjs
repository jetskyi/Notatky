// Render a bounded initial batch. A real button also supports keyboard and browsers without IntersectionObserver.
export const BATCH_SIZE=64;
export function createBatches(container,button,{size=BATCH_SIZE}={}){
 let rows=[],at=0,observer=null,active=false;
 function pause(){active=false;observer?.disconnect();observer=null;button.hidden=true;}
 function append(){if(!active)return;const end=Math.min(rows.length,at+size),fragment=document.createDocumentFragment();while(at<end)fragment.append(rows[at++]());container.append(fragment);button.hidden=at>=rows.length;if(button.hidden)observer?.disconnect();container.dataset.rendered=String(at);container.dataset.total=String(rows.length);}
 function begin(next,limit=size){pause();rows=next;at=0;active=true;container.replaceChildren();container.dataset.total=String(rows.length);while(at<Math.min(limit,rows.length))append();if(!rows.length){container.dataset.rendered='0';button.hidden=true;}if(!button.hidden&&typeof IntersectionObserver!=='undefined'){observer=new IntersectionObserver(entries=>{if(active&&entries.some(e=>e.isIntersecting))append();},{rootMargin:'180px'});observer.observe(button);}}
 button.onclick=append;return {begin,pause,append,count:()=>at,total:()=>rows.length};
}
