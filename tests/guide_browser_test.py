"""Host Chromium test for packaged tutorial HTML; not Android WebView testing."""
from pathlib import Path
import base64, json, os, re, xml.etree.ElementTree as ET
from playwright.sync_api import sync_playwright
root=Path(__file__).resolve().parents[1]
main=root/'app/src/main'; assets=main/'assets/guide'
java=(main/'java/ua/notatky/app/Guide.java').read_text()
keys=re.search(r'String\[\] keys=\{(.*?)\};',java).group(1).replace('"','').split(',')
html=(assets/'animated.html').read_text(); titles=re.findall(r'R.string.(\w+)',re.search(r'int\[\] titles=\{(.*?)\};',java).group(1)); desc=re.findall(r'R.string.(\w+)',re.search(r'int\[\] descriptions=\{(.*?)\};',java).group(1))
def tip_key(topic,i):return {(3,2):'guide_current_clip_tip',(6,1):'guide_current_backup_tip',(6,2):'guide_current_restore_tip'}.get((topic,i),f'guide_anim_{topic}_{i}')
media={k:'data:'+mime+';base64,'+base64.b64encode((assets/f).read_bytes()).decode() for k,mime,f in [('gif','image/gif','cat.gif'),('video','video/mp4','example.mp4'),('still','image/png','cat-still.png')]}
def strings(lang):
 return {x.attrib['name']:''.join(x.itertext()).strip('"') for x in ET.parse(main/'res'/('values' if lang=='uk' else 'values-'+lang)/'strings.xml').getroot() if x.tag=='string'}
def doc(lang,dark,topic):
 s=strings(lang); d=dict(lang=lang,dark=dark,topic=topic,title=s[titles[topic]],description=s[desc[topic]],labels={k:s[k] for k in keys},tips=[s[tip_key(topic,i)] for i in range(5 if topic==0 else 10 if topic==7 else 5 if topic==3 else 3)])
 if topic==3:d.update(media)
 return html.replace('/*__GUIDE_DATA__*/',json.dumps(d,ensure_ascii=False).replace('<','\\u003c'))
if __name__=='__main__':
 base=set(strings('uk'));assert all(set(strings(l))==base for l in ['ru','en','de']); print(f'PASS {len(base)} translation keys in each of four locales')
 assert 'tutorialPending' not in (main/'java/ua/notatky/app/MainActivity.java').read_text()
 assert 'guide_start' not in (main/'java/ua/notatky/app/SettingsScreen.java').read_text();print('PASS obsolete slideshow startup trigger and toggle absent')
 with sync_playwright() as p:
  browser=p.chromium.launch(executable_path=os.environ.get('CHROMIUM','/usr/bin/chromium'),args=['--no-sandbox']);page=browser.new_page(viewport={'width':320,'height':650},reduced_motion='reduce');errors=[];page.on('pageerror',lambda e:errors.append(str(e)));count=0
  for lang in ['uk','ru','en','de']:
   for dark in [True,False]:
    for topic in range(len(titles)):
     page.goto('about:blank');page.set_content(doc(lang,dark,topic));assert page.locator('html').get_attribute('lang')==lang
     for step in range(5 if topic==0 else 10 if topic==7 else 5 if topic==3 else 3):
      assert page.locator('#phone [data-target]').count()==1,(lang,topic,step)
      geometry=page.evaluate('''() => {let a=document.querySelector('[data-target]').getBoundingClientRect(),b=document.getElementById('pointer').getBoundingClientRect(),f=document.getElementById('phone').getBoundingClientRect();return {dx:Math.abs((a.left+a.right-b.left-b.right)/2),dy:Math.abs((a.top+a.bottom-b.top-b.bottom)/2),inside:a.left>=f.left-1&&a.right<=f.right+1&&a.top>=f.top-1&&a.bottom<=f.bottom+1}}''')
      assert geometry['dx']<0.6 and geometry['dy']<0.6 and geometry['inside'],(lang,topic,step,geometry)
      assert page.locator('#tip').inner_text().endswith(strings(lang)[tip_key(topic,step)])
      labels=strings(lang)
      assert page.locator('#eyebrow').inner_text()==labels['guide_practice']
      assert page.locator('#description').inner_text()==labels[desc[topic]]
      assert page.locator('#replay').inner_text()==labels['guide_anim_replay']
      assert page.locator('#play').inner_text()==labels['guide_anim_play']
      if topic==1:assert labels['guide_example_anime'] in page.locator('#phone').inner_text()
      if lang in ('en','de'):assert not re.search(r'[А-Яа-яЁёІіЇїЄєҐґ]',page.locator('body').inner_text()),(lang,topic,step)
      assert page.evaluate('document.documentElement.scrollWidth <= innerWidth'),(lang,topic,step)
      if topic==3 and step==3:assert page.locator('.cover img').get_attribute('src').startswith('data:image/png')
      page.locator('#next').evaluate('(b)=>b.click()');count+=1
     assert page.locator('#progress .on').count()==1
  assert not errors,errors;print(f'PASS {count} lesson steps across 4 languages, 2 themes, 320px viewport; no JavaScript errors, pointer centered within 0.6 CSS px')
  page.set_viewport_size({'width':393,'height':750});page.goto('about:blank');page.set_content(doc('uk',True,0));page.locator('#play').click();assert page.evaluate('running');page.evaluate('setHostVisible(false)');assert page.evaluate('timer===null');page.evaluate('setHostVisible(true)');assert page.evaluate('timer!==null');page.locator('#play').click();assert page.evaluate('!running&&timer===null');page.locator('#next').click();page.locator('#replay').click();assert page.evaluate('step===0&&running');print('PASS pause/replay/manual steps and background timer suspension')
  page.goto('about:blank');page.set_content(doc('uk',True,3));page.locator('#next').click();page.locator('#next').click();page.locator('#play').click();page.wait_for_timeout(1200);assert page.locator('#video').evaluate('(v)=>v.muted');print('PASS video element is muted (codec/device playback not asserted)');page.locator('#next').click();assert page.locator('.cover img').get_attribute('src').startswith('data:image/gif');page.evaluate('setHostVisible(false)');assert page.locator('.cover img').get_attribute('src').startswith('data:image/png');print('PASS GIF switches to static preview when hidden')
  browser.close()
