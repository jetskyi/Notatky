package ua.notatky.app;
final class PinRules {
 static boolean showHeader(boolean pinnedGroup,int count){return !pinnedGroup||count>=2;}
 static boolean showCardPin(boolean pinned,boolean pinnedGroup,int count){return pinned&&(!pinnedGroup||count<2);}
 static boolean showItems(boolean header,boolean collapsed){return !header||!collapsed;}
}
