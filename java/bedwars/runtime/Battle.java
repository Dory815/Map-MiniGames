package bedwars.runtime;

import static bedwars.runtime.Game.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.Vec3;

final class Battle {
    private final Game g;
    private final ServerLevel level;
    private final Generators generators;
    private final InventorySystem inventory;
    private final List<Entity> entities=new ArrayList<>();
    private final Entity[] beds=new Entity[8];
    private final List<BlockPos> protectedBlocks=new ArrayList<>();
    private final int[] counts=new int[8];
    private static final TagKey<Block> BUILD=TagKey.create(Registries.BLOCK,Identifier.parse("minecraft:bedblocks"));
    private static final TagKey<EntityType<?>> PROJECTILES=TagKey.create(Registries.ENTITY_TYPE,Identifier.parse("minecraft:bw_entities"));
    private static final CompoundTag KEEP=new CompoundTag(), MENU=new CompoundTag(), OFFER=new CompoundTag(), TRACK=new CompoundTag();
    static {
        KEEP.putInt("bw",1); MENU.putInt("shop",1); OFFER.putInt("bwshopitem",1); TRACK.putBoolean("bw_track_item",true);
    }
    private int mode;
    Battle(Game g) {
        this.g=g;
        level=g.level;
        generators=new Generators(g);
        inventory=new InventorySystem(g);
    }
    void reset(){
        generators.reset();
        inventory.reset();
        protectedBlocks.clear();
        Arrays.fill(beds,null);
        entities.clear();
    }
    void clearArena() {
        entities.clear();
        for(var e:level.getAllEntities()) {
            if(!(e instanceof ServerPlayer) && e.getY()<=120 && e.getX()>=-492 && e.getX()< -115
                    && e.getZ()>=1521 && e.getZ()<1900) entities.add(e);
        }
        entities.forEach(Entity::discard);
        entities.clear();
    }
    private static int team(ServerPlayer p) {
        if(p.getTeam()==null) return -1;
        String name=p.getTeam().getName();
        for(int i=0;i<8;i++) if(name.equals("bw."+COLORS[i])) return i;
        return -1;
    }
    private static boolean shop(Set<String> tags) {
        return tags.contains("shop") || tags.contains("shop2") || tags.contains("dmshop");
    }
    private void index() {
        for(Entity e:entities) {
            var tags=e.entityTags();
            if(tags.contains("bw.bed.beds")) {
                for(int i=0;i<8;i++) if(beds[i]==null && tags.contains("bw.bed."+COLORS[i])) beds[i]=e;
            }
            boolean spawn=tags.contains("bw.spawn");
            if(!spawn && !shop(tags)) continue;
            for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++) for(int y=-1;y<=1;y++) {
                if(!spawn && x==0 && z==0 && y==-1) continue;
                protectedBlocks.add(e.blockPosition().offset(x,y+(spawn?1:0),z));
            }
        }
    }
    private void bed(int i) {
        var marker=beds[i];
        if(marker==null || marker.isRemoved()) return;
        String color=COLORS[i];
        var block=level.getBlockState(marker.blockPosition()).getBlock();
        if(!(block instanceof BedBlock bed) || !bed.getColor().getName().equals(i==3?"lime":color)) {
            if(mode==7) g.event("resets/beds/"+color);
            else if(g.score("bd."+color,"state")>0) g.event("during/beddestroy/"+color,marker);
            return;
        }
        if(g.score("bd."+color,"state")<1) return;
        boolean trap=g.score("bw."+color+".trap.1","board")>0;
        for(var p:level.players()) {
            var t=p.entityTags();
            if(!t.contains("bw.play") || p.gameMode()!=GameType.ADVENTURE || team(p)==i) continue;
            double dist=marker.distanceToSqr(p);
            if(dist>=144) p.removeTag("bw.triggeredtrap");
            if(trap && dist<=64 && !t.contains("bw.triggeredtrap") && !t.contains("bw.milk"))
                g.event("during/trigger_trap/"+color,p);
        }
    }
    private void trigger(ServerPlayer p,String key,String id) {
        if(g.score(p,key)>0) {g.event("item/"+id,p);g.clear(p,key);}
    }
    private void player(ServerPlayer p,boolean attacked) {
        var t=p.entityTags();
        trigger(p,"use.egg","playeruseegg");
        trigger(p,"use.snowball","playersnowball");
        trigger(p,"bw.tower.use","tower_owner");
        trigger(p,"bw.golem.use","golem_owner");
        trigger(p,"bw.class.pick","class_pick");
        trigger(p,"bw.class.drop","class_drop");
        trigger(p,"bw.track.pick","track_pick");
        if(t.contains("bw.scrolling")) g.event("item/scroll_tick",p);
        if(p.gameMode()!=GameType.CREATIVE && p.distanceToSqr(-301.5,154,1710.5)<=4) g.event("during/player/died",p);
        boolean inv=p.hasEffect(MobEffects.INVISIBILITY);
        if(inv) p.addTag("INV"); else p.removeTag("INV");
        if(attacked && inv && g.score(p,"hurt.1")>0) {
            p.removeEffect(MobEffects.INVISIBILITY);
            p.sendSystemMessage(Component.literal("§c你的隐身状态因为受到伤害被取消！"));
        }
        g.clear(p,"hurt.1"); g.clear(p,"attack.1");
        g.clear(p,"bw.board");
        inventory.tick(p,inv);
    }
    private void entity(Entity e,boolean second) {
        if(e.isRemoved() || e instanceof ServerPlayer) return;
        var tags=e.entityTags();
        if(e instanceof ItemEntity drop) {
            var item=drop.getItem();
            var custom=item.get(DataComponents.CUSTOM_DATA);
            if(item.is(net.minecraft.tags.ItemTags.BEDS) || custom!=null && (custom.matchedBy(MENU) || custom.matchedBy(OFFER)
                    || (!tags.contains("bw.shopdrop") && custom.matchedBy(KEEP)))) drop.discard();
            return;
        }
        if(e.getY()>=117 && e.getY()<121 && e.getType().builtInRegistryHolder().is(PROJECTILES)) { e.discard(); return; }
        if(e.getType()==EntityTypes.EGG && e.getY()<=120) g.event("item/eggtick",e);
        if(e.getType()==EntityTypes.CHICKEN && e.getY()<=128) e.discard();
        if(tags.isEmpty()) return;
        if(shop(tags)) inventory.shop(e);
        if(tags.contains("bedwars.icon")) e.setYRot(e.getYRot()+5);
        if(tags.contains("tntsheep.spawn")) g.event("item/tntsheep",e);
        if(tags.contains("bw.tower.building")) g.event("item/tower_build",e);
        if(tags.contains("bw.tower.spawn")) g.event("item/tower_place",e);
        if(tags.contains("bw.golem.spawn")) g.event("item/golem_place",e);
        if(tags.contains("bw.fb.shadow") || tags.contains("bw.bug.shadow")) {
            boolean fb=tags.contains("bw.fb.shadow");
            String prefix=fb?"bw.fb":"bw.bug";
            Entity vehicle=e.getVehicle();
            if(vehicle!=null && vehicle.entityTags().contains(prefix)) e.addTag(prefix+".riding");
            else {
                e.removeTag(prefix+".riding");
                g.event(fb?"item/fire_charge_shadow":"item/bug_shadow",e);
            }
            if(fb && !e.isRemoved()) age(e,"cmdtnt.age",600);
        }
        if(tags.contains("bw.pf")) {
            for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++) {
                var pos=e.blockPosition().offset(x,0,z);
                if(level.isEmptyBlock(pos)) level.setBlockAndUpdate(pos,Blocks.SLIME_BLOCK.defaultBlockState());
            }
            if(second) g.event("item/platform_tick",e);
        }
        if(!second) return;
        if(tags.contains("bw.tntsheep")) g.event("item/sheepsecond",e);
        if(tags.contains("bw.golem")) g.event("item/golem_second",e);
        if(tags.contains("bw.bug")) age(e,"board",e.getType()==EntityTypes.SILVERFISH?30:45);
        if(tags.contains("bw.zombie")) age(e,"board",90);
        if((tags.contains("bw.tower.building") || tags.contains("bw.pf")) && e.getY()>=110) ceiling(e);
    }
    private void age(Entity e,String key,int limit) {
        int n=g.score(e,key)+1;
        if(n>=limit) { g.clear(e,key); e.kill(level); } else g.set(e,key,n);
    }
    private void ceiling(Entity e) {
        var p=new BlockPos.MutableBlockPos();
        for(int x=-8;x<=8;x++) for(int z=-8;z<=8;z++) for(int y=117;y<=120;y++) {
            p.set(e.getBlockX()+x,y,e.getBlockZ()+z);
            if(!level.isEmptyBlock(p)) level.destroyBlock(p,true);
        }
    }
    private static final String[] TITLES={"§b钻石§e速度升级 I","§a绿宝石§e速度升级 I","§b钻石§e速度升级 II","§a绿宝石§e速度升级 II",
            "§b钻石§e速度升级 III","§a绿宝石§e速度升级 III","§c床破坏","§c最终对决","§c平局"};
    private static final String[] EVENTS={"up_diamond1","up_emerald1","up_diamond2","up_emerald2",
            "up_diamond3","up_emerald3","bedgone","final","overgame"};
    private void events() {
        var bar=g.server.getCustomBossEvents().get(Identifier.parse("minigames:bedwars"));
        int phase=Math.clamp(g.score("bw.event","state"),0,8);
        int left=g.score("bw.event.countdown","board");
        if(bar!=null) {
            bar.setPlayers(level.players());
            bar.setName(Component.literal("§f§lBEDWARS 起床战争 §7| "+TITLES[phase]+": §d"+left+"§es"));
            bar.setValue(bar.max()-left);
            g.set("bw.event.time","tick",bar.max()-left);
        }
        if(left<=0) g.event("events/"+EVENTS[phase]);
        g.set("bw.event.countdown","board",g.score("bw.event.countdown","board")-1);
    }
    private void timer(ServerPlayer p,String id) {
        String tag="bw."+id, key=tag+".t";
        int ticks=g.score(p,key);
        if(ticks>0) g.set(p,key,--ticks);
        if(ticks<=0 && p.entityTags().contains(tag)) g.event("item/"+id+"_end",p);
    }
    private static boolean tracker(ItemStack stack) {
        var cd=stack.get(DataComponents.CUSTOM_DATA);
        return stack.is(Items.COMPASS) && cd!=null && cd.matchedBy(TRACK);
    }
    private void second(ServerPlayer p) {
        var tags=p.entityTags();
        timer(p,"milk");timer(p,"invul");
        if(!tags.contains("bw.play")) return;
        if(tracker(p.getMainHandItem()) || tracker(p.getOffhandItem())) g.event("item/track/update",p);
        if(tags.contains("bw.speed")) p.addEffect(new MobEffectInstance(MobEffects.SPEED,40,0,false,false));
        if(tags.contains("bw.jump")) p.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST,40,1,false,false));
        int t=team(p);
        if(t>=0) {
            int haste=g.score("bw.haste."+COLORS[t],"board"), heal=g.score("bw.heal."+COLORS[t],"board");
            if(haste>0) p.addEffect(new MobEffectInstance(MobEffects.HASTE,40,haste-1,false,false));
            if(heal>0 && beds[t]!=null && p.distanceToSqr(beds[t])<=(heal==1?144:256))
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,40,heal-1,false,false));
        }
        if(tags.contains("bw.fhing")) {
            int remain=g.score(p,"player.board")-1;
            if(remain<=0) g.event("during/player/teleport",p);
            else {
                g.set(p,"player.board",remain);
                var msg=Component.literal("§e你将在§c"+remain+"§e秒后重生！");
                p.sendSystemMessage(msg);
                p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("§c你死了！")));
                p.connection.send(new ClientboundSetSubtitleTextPacket(msg));
            }
        }
        if(p.getY()>=110 && p.getY()<=155) ceiling(p);
    }
    private boolean checkWin() {
        Arrays.fill(counts,0);
        int players=0,winner=-1,remaining=0;
        for(var p:level.players()) if(p.entityTags().contains("bw.play")) {
            int t=team(p);
            if(t>=0) { counts[t]++; players++; }
        }
        g.set("bw.total","tick",players);
        for(int i=0;i<8;i++) g.set("bw."+COLORS[i],"tick",counts[i]);
        for(int i:new int[]{3,1,2,0,4,5,6,7}) {
            if(g.score("bw."+COLORS[i],"state")<=0) continue;
            if(counts[i]==0) g.event("during/teamover/"+COLORS[i]+"died");
            else { remaining++;winner=i; }
        }
        if(remaining==1) { g.event("during/win/"+COLORS[winner]);return true; }
        if(players<=1) { g.event("after/over");return true; }
        return false;
    }
    void observe() {
        var match=g.server.getCommandStorage().get(Identifier.parse("bwr:live")).getCompoundOrEmpty("match");
        var roster=match.getListOrEmpty("players");
        int round=g.score("#round","br.calc");
        for(var p:level.players()) {
            if(g.score(p,"br.round")!=round) continue;
            int i=g.score(p,"br.slot");
            if(i<0 || i>=roster.size()) continue;
            var row=roster.getCompoundOrEmpty(i);
            row.putInt("beds",g.score(p,"br.beds"));
            row.putInt("kills",g.score(p,"br.kills"));
            row.putInt("deaths",g.score(p,"br.deaths"));
            row.putInt("killLootDiamonds",g.score(p,"br.lootD"));
            row.putInt("killLootEmeralds",g.score(p,"br.lootE"));
            row.putInt("killLootXp",g.score(p,"br.lootX"));
            row.putInt("killGrantDiamonds",g.score(p,"br.grantedD"));
            row.putInt("killGrantEmeralds",g.score(p,"br.grantedE"));
            if(p.isSpectator() || !p.entityTags().contains("bw.play")) continue;
            var team=match.getCompoundOrEmpty("teams").getCompoundOrEmpty(""+g.score(p,"br.team"));
            if(team.contains("emerald") && team.contains("diamond")) continue;
            for(Entity e:entities) if(e instanceof Marker && p.distanceToSqr(e)<=16) {
                for(String key:List.of("emerald","diamond")) if(e.entityTags().contains(key) && !team.contains(key))
                    team.putInt(key,g.score("#clock","br.calc"));
            }
        }
    }
    void tick(boolean second) {
        mode=g.score("bw.mode","state");
        entities.clear();
        level.getAllEntities().forEach(entities::add);
        if(protectedBlocks.isEmpty()) index();
        generators.tick(entities);
        boolean attacked=false;
        for(var p:level.players()) {
            if(g.score(p,"die")>0) {
                if(p.entityTags().contains("bw.play")) g.event("during/player/loot",p);
                else g.clear(p,"die");
            }
            if(g.score(p,"attack.1")>0) attacked=true;
        }
        for(int i:new int[]{1,3,2,0,4,5,6,7}) bed(i);
        for(var p:level.players()) player(p,attacked);
        for(Entity e:entities) entity(e,second);
        if(!second) return;
        observe();
        if(checkWin()) return;
        for(var p:level.players()) second(p);
        if(mode==6) g.event("special/zombie_wave");
        if(mode==7) g.event("special/lives_bar");
        events();
        for(var pos:protectedBlocks) if(level.getBlockState(pos).is(BUILD) && !Terrain.original(level,pos))
            g.at(BW+"protect/remove",Vec3.atBottomCenterOf(pos));
    }
}
