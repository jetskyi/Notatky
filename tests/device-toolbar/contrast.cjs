const linear = v => { v /= 255; return v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4; };
const luminance = hex => { const n = parseInt(hex,16); return .2126*linear(n>>16&255)+.7152*linear(n>>8&255)+.0722*linear(n&255); };
for (const [name,text,background] of [
 ['light primary','006b60','d5efea'], ['dark primary','61d8cc','28504c'],
 ['light secondary','242424','ffffff'], ['dark secondary','eeeeee','414141']
]) {
 const a=luminance(text), b=luminance(background), contrast=(Math.max(a,b)+.05)/(Math.min(a,b)+.05);
 if (contrast < 4.5) throw Error(`${name}: insufficient contrast ${contrast}`);
 console.log(`PASS ${name}: ${contrast.toFixed(2)}:1`);
}
