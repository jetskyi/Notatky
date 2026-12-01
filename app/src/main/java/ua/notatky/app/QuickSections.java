package ua.notatky.app;

/** A section is a view filter, never a change to note membership. */
final class QuickSections {
 enum Kind { ALL, STAR, PIN, EMOJI, PHOTO, ANIMATED, AUDIO;
  static Kind read(String name){try{return valueOf(name);}catch(RuntimeException e){return ALL;}}
  boolean matches(boolean starred,boolean pinned,boolean emoji,boolean photo,boolean gif,boolean video){return matches(starred,pinned,emoji,photo,gif,video,false);}
  boolean matches(boolean starred,boolean pinned,boolean emoji,boolean photo,boolean gif,boolean video,boolean audio){
   return switch(this){case ALL -> true;case STAR -> starred;case PIN -> pinned;case EMOJI -> emoji;case PHOTO -> photo&&!gif&&!video;case ANIMATED -> gif||video;case AUDIO -> audio;};
  }
 }
}
