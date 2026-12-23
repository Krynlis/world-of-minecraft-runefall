import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Screens extends Other {
 static BufferedImage panelGui(String s,int w,int h)throws Exception{
 BufferedImage o=img(w*4,h*4);Graphics2D d=ctx(o);String key=stem(s);boolean creative=s.contains("creative_inventory"),v=key.equals("villager");
 int W=creative?195:v?276:key.equals("gamemode_switcher")?125:176,H=creative?136:v?166:key.equals("gamemode_switcher")?75:166;
 d.drawImage(grade(skins[15],212,13,.83),0,0,W*4,H*4,null);rim(d,0,0,W*4,H*4,17,0x684433);rim(d,4,4,W*4-8,H*4-8,8,brass);
 for(int x:new int[]{11,W*4-12})for(int y:new int[]{11,H*4-12})stud(d,x,y,8);
 if(creative){if(key.equals("tab_inventory")){slots(d,9,54,9,3);slots(d,9,112,9,1);slots(d,54,6,1,2);slots(d,108,6,1,2);slot(d,35,20,16);slot(d,173,112,16);box(d,291,20,128,172,0x17203d);}
 else{slots(d,9,18,9,5);slots(d,9,112,9,1);box(d,696,69,55,359,0x352432);}}
 else if(v){slots(d,108,84,9,3);slots(d,108,142,9,1);slot(d,136,37,16);slot(d,162,37,16);slot(d,220,37,16);arrow(d,743,149);box(d,20,65,363,570,0x6a4532);for(int i=0;i<7;i++){box(d,22,68+i*80,339,79,0xd4aa6d);rim(d,22,68+i*80,339,79,6,brass);}}
 else if(key.equals("gamemode_switcher")){for(int j=0;j<4;j++)slot(d,13+25*j,29,20);}
 else{slots(d,8,84,9,3);slots(d,8,142,9,1);
 switch(key){
 case "anvil":slot(d,27,47,16);slot(d,76,47,16);slot(d,134,47,16);arrow(d,397,185);text(d,"+",238,240,64,ink);break;
 case "beacon":slot(d,136,110,16);break;
 case "brewing_stand":slot(d,56,51,16);slot(d,79,58,16);slot(d,102,51,16);slot(d,79,17,16);slot(d,17,17,16);break;
 case "cartography_table":slot(d,15,15,16);slot(d,15,52,16);slot(d,145,39,16);arrow(d,164,119);break;
 case "crafter":slots(d,26,17,3,3);slot(d,134,35,16);arrow(d,379,135);break;
 case "enchanting_table":slot(d,15,47,16);slot(d,35,47,16);break;
 case "grindstone":slot(d,49,19,16);slot(d,49,40,16);slot(d,129,34,16);arrow(d,331,133);break;
 case "horse":case "nautilus":slot(d,8,18,16);slot(d,8,36,16);box(d,102,67,211,214,0x312c3f);break;
 case "loom":slot(d,13,26,16);slot(d,33,26,16);slot(d,23,45,16);slot(d,143,58,16);box(d,237,50,235,230,0x503329);break;
 case "smithing":slot(d,8,48,16);slot(d,26,48,16);slot(d,44,48,16);slot(d,98,48,16);arrow(d,274,188);box(d,484,69,190,224,0x312740);break;
 case "stonecutter":slot(d,20,33,16);slot(d,143,33,16);box(d,205,56,294,218,0x714832);break;
 }}
 d.dispose();return o;}
 static void sym(Graphics2D d,String s,int w,int h,int co){
 String t=s.replace("_highlighted","").replace("_disabled","");String glyph=switch(t){
 case "remove_player","remove_operator","remove","reject","unreachable","error","cross_button","close","cancel","out_of_stock","incompatible","mute_button"->"×";
 case "confirm","checkmark","accept","checkbox_selected","make_operator"->"✓";
 case "move_up","sort_up","locator_bar_arrow_up"->"▲";case "move_down","sort_down","locator_bar_arrow_down"->"▼";
 case "select","scroll_right","page_forward","join","marked_join","trade_arrow","video_link"->"▶";
 case "unselect","scroll_left","page_backward"->"◀";
 case "warning","report_button","bug","player_reporting","warning_button","draft_report"->"!";
 case "send_request","invite","new_realm"->"+";case "loading","more"->"…";case "search"->"⌕";case "link"->"↗";case "info"->"i";case "music_notes","now_playing"->"♫";case "news"->"✉";
 case "accessibility"->"★";case "language"->"文";case "unmute_button"->"♪";case "teleport_to_team","friends","social_interactions"->"♟";case "teleport_to_player"->"♙";case "level_1"->"I";case "level_2"->"II";case "level_3"->"III";
 case "open"->"●";case "closed","expired","expires_soon"->"◷";
 case "locked_button","locked"->"▣";case "unlocked_button"->"▢";case "unseen_notification"->"◆";default->"";};
 if(t.matches("[1-5]"))glyph=t;
 if(glyph.isEmpty()){crest(d,w/2,h/2,max(4,min(w,h)*4/9),co);return;}
 int sz=max(10,min(w,h)*9/10);Font f=new Font("Segoe UI Symbol",Font.BOLD,sz);
 if(f.canDisplayUpTo(glyph)!=-1){glyph=t.equals("language")?"A":t.equals("search")?"?":"*";}
 d.setFont(f);FontMetrics fm=d.getFontMetrics();int x=(w-fm.stringWidth(glyph))/2,y=(h+fm.getAscent()-fm.getDescent())/2;
 d.setColor(col(0x261726));d.drawString(glyph,x+2,y+2);d.setColor(col(co));d.drawString(glyph,x,y);}
 static BufferedImage sprite(String s,int w,int h,int state)throws Exception{
 BufferedImage o=img(w,h);Graphics2D d=ctx(o);String k=stem(s);int z=min(w,h),co=0xf5c772;
 boolean on=any(k,"highlighted obtained selected enabled")&&!any(k,"unselected unobtained"),off=any(k,"disabled out_of_stock unreachable expired");
 int br=on?0xffdb64:off?0x655a63:0xba813d;
 if(s.contains("/hud/")){
 if(k.equals("crosshair")){for(int i=0;i<4;i++){d.rotate(pi/2,w/2.,h/2.);line(d,w/2,4,w/2,h/3,4,0xffffff);}disc(d,w/2,h/2,3,col(0xffffff));}
 else if(k.contains("effect_background")){box(d,0,0,w,h,rgba(0x23182c,204));rim(d,0,0,w,h,7,k.endsWith("ambient")?0x5395a9:brass);}
 else if(k.contains("attack_indicator")&&w>h){box(d,0,0,w,h,grad(0,h,0xffffff,k.endsWith("progress")?0xffffff:0x454051));rim(d,0,0,w,h,3,0x776b77);}
 else if(k.contains("attack_indicator")){d.drawImage(k.startsWith("crosshair")?grade(iconOf("iron_sword"),231,17,0):k.endsWith("progress")?iconOf("golden_sword"):grade(iconOf("iron_sword"),45,10,0),0,0,w,h,null);}
 else if(k.endsWith("background")){box(d,0,0,w,h,0x282133);rim(d,0,0,w,h,4,brass);}
 else if(k.contains("arrow"))sym(d,k,w,h,state==0?0xfcf1ab:0xff9a23);
 else{int r=max(6,w/2-2-num(k)*2);facet(d,w/2-r,h/2-r,2*r,2*r,0xffffff);}}
 else if(s.contains("boss_bar/")){if(k.startsWith("notched")){int steps=Integer.parseInt(k.split("_")[1]);for(int i=1;i<steps;i++)box(d,w*i/steps-2,0,4,h,0x311827);}
 else return bar(w,h,color(k,0xbc3144),k.endsWith("progress"));}
 else if(s.contains("container/slot/")){
 String key=switch(k){case "boots","helmet","sword","axe","hoe","leggings","chestplate","shovel","pickaxe","spear","ingot"->"iron_"+k;case "horse_armor","llama_armor","nautilus_armor","nautilus_armor_inventory","shield"->"iron_chestplate";case "banner","banner_pattern"->"paper";case "brewing_fuel"->"blaze_powder";case "dye"->"blue_dye";case "potion"->"glass_bottle";case "redstone_dust"->"redstone";case "smithing_template_armor_trim","smithing_template_netherite_upgrade"->"coast_armor_trim_smithing_template";default->k;};
 d.drawImage(faded(grade(iconOf(key),209,34,.04),.5),0,0,w,h,null);}
 else if(k.equals("chest_slots"))slots(d,1,1,5,3);
 else if(s.contains("/tooltip/")){if(k.equals("frame"))rim(d,8,8,w-16,h-16,6,brass);else box(d,0,0,w,h,rgba(0x140e21,245));}
 else if(s.contains("slot_highlight")||k.equals("slot_frame")){if(k.endsWith("back"))box(d,0,0,w,h,rgba(0xfdeca5,54));rim(d,0,0,w,h,4,0xffd66a);}
 else if(k.contains("ping_")||k.startsWith("pinging")){for(int j=0;j<5;j++){int b=(j+1)*h/6;box(d,j*w/5,h-b,w/5-1,b,j<num(k)?0x72e69b:0x655b61);}}
 else if(any(k,"progress fuel_length experience_bar discount_strikethrough separator")||h<13&&w>=h*3){
 if(k.contains("burn_progress")){d.scale(w/90.,h/67.);arrow(d,0,0);}
 else if(k.contains("lit_progress"))d.drawImage(src("fire_0"),0,0,w,h,null);
 else if(k.contains("border"))rim(d,0,0,w,h,3,br);
 else box(d,0,0,w,h,grad(0,h,0xf5cf73,k.contains("full")?0xba242c:k.contains("experience")?0x71bf3e:0xaf6426,0x38222a));}
 else if(s.contains("recipe_book/")&&any(k,"button filter")){box(d,0,0,w,h,0x352636);rim(d,0,0,w,h,6,br);d.drawImage(iconOf(k.contains("furnace")?"coal":k.contains("filter")?"iron_pickaxe":"book"),7,7,w-14,h-14,null);}
 else if(s.contains("crafting_overlay")||s.contains("furnace_overlay")||k.equals("overlay_recipe")){box(d,0,0,w,h,rgba(0x332139,130));rim(d,0,0,w,h,4,br);}
 else if(any(k,"checkbox locked_button realms_button warning_button mute_button report_button")){box(d,0,0,w,h,0x2d233b);rim(d,0,0,w,h,4,br);if(!k.startsWith("checkbox")||k.contains("selected"))sym(d,k,w,h,co);}
 else if(any(k,"background text_field scroller tab slider slot box_ title_box _frame button pattern recipe advancement tutorial system header _bar preedit")&&!any(k,"cross_button slot_highlight")||s.contains("/toast/")&&w>h*2||s.contains("advancements/")){
 boolean lightbg=any(k,"enchantment text_field")&&s.contains("container/")||s.contains("creative_inventory")||s.contains("inventory/effect");
 int base=lightbg?0xeed3a0:k.contains("uncraftable")?0x745050:on?0x723339:off?0x343039:0x30273c;
 if(k.equals("scroller")||k.contains("handle"))base=0xbd8b58;
 box(d,0,0,w,h,grad(0,h,light(base,1.22),base,light(base,.76)));rim(d,0,0,w,h,max(2,min(8,z/5)),br);}
 else if(any(k,"lit_progress bubbles powered_redstone item_broken item_crafted item_dropped item_used block_mined duplicated_map scaled_map map book tree wooden_planks")){
 String q=any(k,"map")?"filled_map":k.contains("redstone")?"redstone":k.contains("bubbles")?"experience_bottle":k.contains("book")?"book":"iron_pickaxe";d.drawImage(iconOf(q),0,0,w,h,null);}
 else{int tint=any(k,"error reject out_of_stock warning incompatible cancel expired remove unreachable")?0xff6042:any(k,"accept open confirm check")?0x7ae394:on?0xffefb8:co;
 sym(d,k,w,h,tint);}
 d.dispose();return off?grade(o,112,41,.37):o;}
 static void gui()throws Exception{
 for(var e:all.entrySet()){String s=e.getKey(),key=stem(s);Info v=e.getValue();if(!s.startsWith("gui/")||v.old())continue;
 int w=v.w()*4,h=v.h()*4;BufferedImage o=img(w,h);Graphics2D d=ctx(o);
 if(s.startsWith("gui/sprites/")){
 int count=key.startsWith("locator_bar_arrow")||key.equals("expires_soon")?2:key.equals("loading")?3:key.equals("music_notes")?8:key.equals("trial_available")?6:1;
 for(int y=0;y<count;y++)d.drawImage(sprite(s,w,h/count,y),0,h/count*y,null);}
 else if(s.startsWith("gui/container/"))o=panelGui(s,v.w(),v.h());
 else if(s.contains("signs/"))o=dye(n[4],woodColor(key),.33);
 else if(s.contains("title/background/")){if(key.equals("panorama_overlay")){o=img(256,256);o=fn(o,(x,y,p)->alpha(0x0d1029,c(88*abs(y-125)/128.)));}
 else{o=resize(paint[new int[]{0,2,4,15,11,5}[num(key)]],1024,1024);o=fn(o,(x,y,p)->mix(p,0x21395e,.2+.65*pow(max(abs(x-512),abs(y-512))/512.,8)));}}
 else if(s.contains("title/")){o=img(512,512);d=ctx(o);if(key.startsWith("mojang")){d.setColor(Color.WHITE);d.setFont(serif(85));center(d,"MOJANG",serif(78),256,159,454,Color.WHITE);center(d,"STUDIOS",serif(75),256,417,428,Color.WHITE);}else{d.drawImage(skins[6],0,0,512,256,null);center(d,"REALMS",serif(90),256,162,464,col(0xffda73));}}
 else if(s.contains("advancements/window")){box(d,0,0,1008,560,0xeaab68);rim(d,0,0,1008,560,18,0x95602d);d.setComposite(AlphaComposite.Clear);d.fillRect(32,71,936,453);d.setComposite(AlphaComposite.SrcOver);}
 else if(s.equals("gui/book")||s.equals("gui/recipe_book")){boolean r=s.contains("recipe");int a=r?588:768,b=r?664:768;d.drawImage(skins[15],0,0,a,b,null);rim(d,0,0,a,b,12,brass);}
 else if(s.contains("backgrounds/")||s.contains("presets/")||s.contains("realms/"))o=resize(paint[id(key,16)],w,h);
 else if(key.contains("separator"))box(d,0,0,w,h,grad(0,h,0x110e1b,0xe7a457,0x352333));
 else{BufferedImage background=grade(skins[6],31,7,.35);o=resize(background,w,h);if(key.contains("inworld"))o=faded(o,.68);}
 d.dispose();add(s,o);}
 }
 public static void main(String[] args)throws Exception{initAll();gui();}
}
