package ua.notatky.app;

/** Pixel masks: 1 = primary outline, 2 = secondary accent, 3 = translucent fill. */
final class CyberIconShape {
 static final int SIZE=24;
 final byte[] pixels=new byte[SIZE*SIZE];
 private void rect(int x,int y,int w,int h,int role){for(int j=y;j<y+h;j++)for(int i=x;i<x+w;i++)if(i>=0&&i<SIZE&&j>=0&&j<SIZE)pixels[j*SIZE+i]=(byte)role;}
 private void line(int x,int y,int ex,int ey,int role){int dx=Math.abs(ex-x),dy=-Math.abs(ey-y),sx=x<ex?1:-1,sy=y<ey?1:-1,err=dx+dy;while(true){rect(x,y,2,2,role);if(x==ex&&y==ey)break;int e=2*err;if(e>=dy){err+=dy;x+=sx;}if(e<=dx){err+=dx;y+=sy;}}}
 private void path(int role,int... xy){for(int i=2;i<xy.length;i+=2)line(xy[i-2],xy[i-1],xy[i],xy[i+1],role);}
 private void box(int x,int y,int r,int b){path(1,x+1,y,r-1,y,r,y+1,r,b-1,r-1,b,x+1,b,x,b-1,x,y+1,x+1,y);}
 private void ring(int x,int y,int r){path(1,x-r,y-2,x-r+2,y-r+2,x-2,y-r,x+2,y-r,x+r-2,y-r+2,x+r,y-2,x+r,y+2,x+r-2,y+r-2,x+2,y+r,x-2,y+r,x-r+2,y+r-2,x-r,y+2,x-r,y-2);}
 private void badge(String name,int x,int y){String[] rows=switch(name){
 case "lock"->new String[]{"..###...",".#...#..",".#####..",".#.#.#..",".#####.."};
 case "star"->new String[]{"...#....","..###...","#######.","..###...",".#...#.."};
 case "heart"->new String[]{".##.##..","#######.",".#####..","..###...","...#...."};
 case "music"->new String[]{"...####.","...#..#.","...#..#.",".###.###",".###.###"};
 case "code"->new String[]{".#...#..","#.....#.",".#...#..","..#.#...","...#...."};
 case "check"->new String[]{"......#.",".....#..","#...#...",".#.#....","..#....."};
 case "clock"->new String[]{"..###...",".#.#.#..",".#.###..",".#...#..","..###..."};
 case "archive"->new String[]{"#######.","#.....#.","#######.","#..#..#.","#######."};
 case "image"->new String[]{"#######.","#.#...#.","#...#.#.","#.#.#.#.","#######."};
 case "video"->new String[]{".#......",".###....",".#####..",".###....",".#......"};
 case "key"->new String[]{".###....",".#.#....",".######.","....#.#.","........"};
 default->new String[]{"...#....","...#....","#######.","...#....","...#...."};};for(int j=0;j<rows.length;j++)for(int i=0;i<rows[j].length();i++)if(rows[j].charAt(i)=='#')rect(x+i,y+j,1,1,2);}
 static CyberIconShape create(String kind){CyberIconShape g=new CyberIconShape();switch(kind){
 case "folder":g.rect(4,10,16,9,3);g.path(1,3,9,3,5,4,4,9,4,11,6,19,6,20,7,20,18,19,19,4,19,3,18,3,9,19,9);g.rect(6,12,7,1,1);g.rect(6,15,4,1,1);g.rect(15,16,4,1,2);break;
 case "note":case "file":g.rect(6,5,13,15,3);g.path(1,5,3,15,3,20,8,20,20,5,20,5,3);g.path(1,15,3,15,8,20,8);g.rect(8,11,9,2,1);g.rect(8,15,7,1,1);g.rect(15,18,3,1,2);break;
 case "menu":for(int y:new int[]{5,11,17})g.rect(3,y,18,2,1);g.rect(17,17,4,2,2);break;
 case "more":for(int y:new int[]{4,10,16})g.rect(10,y,3,3,1);break;
 case "calendar":g.box(3,5,19,20);g.rect(4,9,16,2,1);g.rect(7,2,2,6,1);g.rect(15,2,2,6,1);for(int y:new int[]{13,17})for(int x:new int[]{6,11,16})g.rect(x,y,2,2,x==16&&y==17?2:1);break;
 case "search":g.ring(9,9,6);g.line(14,14,20,20,1);g.rect(7,6,3,1,2);break;
 case "back":case "left":g.path(1,11,4,4,11,11,18);if(kind.equals("back"))g.rect(5,11,15,2,1);break;
 case "right":g.path(1,10,4,17,11,10,18);break;
 case "up":g.path(1,4,15,11,8,18,15);break;
 case "down":g.path(1,4,8,11,15,18,8);break;
 case "close":g.line(5,5,17,17,1);g.line(17,5,5,17,1);break;
 case "check":g.path(1,4,11,9,16,19,6);break;
 case "plus":case "fab":g.rect(4,11,16,2,1);g.rect(11,4,2,16,1);break;
 case "minus":g.rect(4,11,16,2,1);break;
 case "trash":g.rect(3,5,18,2,1);g.path(1,8,5,8,3,15,3,15,5);g.path(1,5,8,6,20,17,20,18,8);g.rect(9,10,2,7,1);g.rect(13,10,2,7,1);break;
 case "edit":g.path(1,4,19,5,13,16,2,21,7,10,18,4,19);g.line(13,5,18,10,1);g.line(5,13,10,18,2);break;
 case "alarm":g.ring(11,12,8);g.path(1,11,6,11,12,15,14);g.path(2,2,5,5,2);g.path(2,17,2,20,5);break;
 case "audio":g.path(1,8,16,8,5,19,3,19,14);g.rect(4,15,5,5,1);g.rect(15,13,5,5,1);g.rect(10,6,8,1,2);break;
 case "info":g.ring(11,11,9);g.rect(11,10,2,7,1);g.rect(11,6,2,2,1);break;
 case "undo":case "redo":g.path(1,10,4,4,10,10,16);g.path(1,4,10,15,10,19,14,19,19);if(kind.equals("redo"))for(int y=0;y<24;y++)for(int x=0;x<12;x++){int a=y*24+x,b=y*24+23-x;byte t=g.pixels[a];g.pixels[a]=g.pixels[b];g.pixels[b]=t;}break;
 case "image":g.box(3,3,19,19);g.rect(6,6,3,3,2);g.path(1,4,17,9,12,12,15,16,10,19,13);break;
 case "backup":g.box(3,3,19,8);g.path(1,5,9,5,20,17,20,17,9);g.rect(9,12,5,2,2);break;
 case "customize":for(int y:new int[]{5,11,17})g.rect(3,y,18,2,1);g.rect(7,3,3,6,2);g.rect(14,9,3,6,2);g.rect(9,15,3,6,2);break;
 case "play":g.path(1,6,3,19,11,6,19,6,3);break;
 case "home":g.path(1,3,11,11,3,20,11,18,11,18,20,5,20,5,11,3,11);g.path(1,9,20,9,14,14,14,14,20);break;
 case "quick":g.path(1,13,2,4,13,10,13,9,21,20,9,13,9,13,2);break;
 case "settings":g.path(1,9,3,14,3,15,6,18,5,21,9,19,12,21,15,18,19,15,18,14,21,9,21,8,18,5,19,2,15,4,12,2,9,5,5,8,6,9,3);g.ring(11,11,4);break;
 case "folder-open":g.path(1,3,17,3,5,10,5,12,8,19,8,19,11,21,11,19,20,3,20,7,11,21,11);g.rect(8,15,7,1,2);break;
 case "folder-lock":case "folder-star":case "folder-heart":case "folder-music":case "folder-code":case "folder-check":case "folder-clock":case "folder-archive":case "folder-image":case "folder-video":case "folder-key":case "folder-plus":g=create("folder");g.rect(6,11,13,8,0);g.badge(kind.substring(7),6,11);break;
 case "notebook":g.box(5,3,19,20);for(int y:new int[]{5,9,13,17})g.rect(2,y,6,2,1);g.rect(10,8,7,2,2);g.rect(10,12,7,1,1);g.rect(10,15,5,1,1);break;
 case "sticky-note":g.path(1,3,3,20,3,20,13,13,20,3,20,3,3);g.path(2,13,20,13,13,20,13);g.rect(6,7,11,2,1);break;
 case "file-lock":case "file-star":case "file-heart":case "file-music":case "file-code":case "file-check":case "file-clock":case "file-archive":case "file-image":case "file-video":case "file-key":case "file-plus":g=create("note");g.rect(7,10,12,10,0);g.badge(kind.substring(5),7,11);break;
 case "video":g.box(3,5,20,18);g.path(2,9,8,15,12,9,16,9,8);break;
 case "lock":g.path(1,6,10,6,6,9,3,15,3,17,6,17,10);g.box(4,10,19,20);g.rect(11,13,2,4,2);break;
 case "star":g.path(1,11,2,14,9,21,9,16,14,18,21,11,17,4,21,6,14,1,9,8,9,11,2);g.rect(10,11,3,2,2);break;
 case "heart":g.path(1,3,7,6,4,9,4,11,7,14,4,17,4,20,7,20,11,11,20,3,11,3,7);g.rect(6,7,3,1,2);break;
 case "terminal":g.box(2,4,20,19);g.path(1,6,8,10,12,6,15);g.rect(13,15,5,2,2);break;
 case "headphones":g.path(1,3,14,3,8,6,4,16,4,20,8,20,14);g.box(3,12,7,19);g.box(16,12,20,19);g.rect(9,4,5,2,2);break;
 case "gamepad":g.path(1,3,8,6,5,17,5,20,8,21,17,18,19,14,15,9,15,5,19,2,17,3,8);g.rect(5,10,6,2,1);g.rect(7,8,2,6,1);g.rect(16,9,2,2,2);g.rect(18,12,2,2,2);break;
 case "camera":g.path(1,3,7,7,7,9,4,15,4,17,7,20,7,20,19,3,19,3,7);g.ring(11,13,4);g.rect(17,9,2,2,2);break;
 case "book":g.path(1,11,6,5,4,2,5,2,19,7,18,11,20,16,18,21,19,21,5,17,4,11,6,11,20);g.rect(5,9,4,1,2);g.rect(14,9,4,1,2);break;
 case "shield":g.path(1,11,3,20,7,19,15,11,21,4,15,3,7,11,3);g.path(2,7,11,10,14,15,9);break;
 case "language":g.path(1,3,5,13,5,11,10,5,14);g.path(1,5,7,8,11,13,14);g.path(2,12,20,16,10,20,20);g.rect(14,16,5,1,2);break;
 case "theme":g.ring(11,11,9);g.rect(12,6,5,11,3);g.rect(12,5,2,14,1);break;
 case "link":g.path(1,4,13,3,10,10,3,14,3,17,6,14,9);g.path(1,9,14,6,17,9,20,13,20,20,13,20,9,17,7);g.line(8,15,15,8,2);break;
 default:return null;
 }return g;}
}
