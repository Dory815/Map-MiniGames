package bedwars.runtime;

import bedwars.stats.TeamBalance;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SignBlock;

public final class Lobby {
    private Lobby() {}
    private static final Identifier PREFS=Identifier.parse("bwr:preferences");
    private static final BlockPos CHEST=new BlockPos(-299,125,1707);
    private static final Map<ServerPlayer,Long> cooldown=new WeakHashMap<>();
    private static final CompoundTag MARK=new CompoundTag();
    static {MARK.putBoolean("bw_participate",true);}

    static void setup(Game g) {g.run("bwr:sign/role_chest",null);}

    static final int TOTAL=10;

    private static boolean valid(int[] a) {
        int free=TOTAL;
        for (int count:a) {
            if (count<0 || count>free) return false;
            free-=count;
        }
        return true;
    }

    // Read legacy preferences without rewriting historical rounds or redistributing iron.
    static int[] readWeights(int[] a) {
        if(a==null || (a.length!=3 && a.length!=TeamBalance.ROLES) || !valid(a))
            return new int[TeamBalance.ROLES];
        return Arrays.copyOf(a,TeamBalance.ROLES);
    }
    public static int[] weights(ServerPlayer p) {
        var table=p.level().getServer().getCommandStorage().get(PREFS);
        return readWeights(table.getIntArray(p.getStringUUID()).orElse(null));
    }
    public static void save(ServerPlayer p,int[] a) {
        if(a.length!=TeamBalance.ROLES || !valid(a))
            throw new IllegalArgumentException("Invalid role weights");
        var storage=p.level().getServer().getCommandStorage();
        var table=storage.get(PREFS);
        table.putIntArray(p.getStringUUID(),a.clone());
        storage.set(PREFS,table);
    }
    public static boolean token(ItemStack stack) {
        return (stack.is(Items.SLIME_BALL) || stack.is(Items.MAGMA_CREAM))
            && stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).matchedBy(MARK);
    }
    private static ItemStack item(boolean spectator) {
        var stack=new ItemStack(spectator?Items.MAGMA_CREAM:Items.SLIME_BALL);
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(MARK.copy()));
        stack.set(DataComponents.ITEM_NAME,Component.literal(spectator
            ?"§c旁观下一局 §7· 右键改为参赛":"§a参加下一局 §7· 右键改为旁观"));
        return stack;
    }
    static void tick(Game g,ServerPlayer p) {
        var inv=p.getInventory();
        boolean spectator=p.entityTags().contains("GLOBAL.SPEC");
        // Leave the chosen hotbar slot alone after giving the selector.
        if(token(inv.getSelectedItem()) && inv.getSelectedItem().is(spectator?Items.MAGMA_CREAM:Items.SLIME_BALL)) return;
        if(token(p.containerMenu.getCarried())) return;
        for(int i=0;i<inv.getContainerSize();i++) {
            var stack=inv.getItem(i);
            if(!token(stack)) continue;
            if(!stack.is(spectator?Items.MAGMA_CREAM:Items.SLIME_BALL)) inv.setItem(i,item(spectator));
            return;
        }
        if(inv.getSelectedItem().isEmpty()) inv.setSelectedItem(item(spectator));
        else inv.add(item(spectator));
    }
    static void leave(Game g,ServerPlayer p) {
        cooldown.remove(p);
        if(p.containerMenu!=p.inventoryMenu) p.closeContainer();
        if(token(p.inventoryMenu.getCarried())) p.inventoryMenu.setCarried(ItemStack.EMPTY);
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++) if(token(inv.getItem(i))) inv.setItem(i,ItemStack.EMPTY);
    }
    public static boolean interact(ServerPlayer p,InteractionHand hand,BlockPos pos) {
        if(hand!=InteractionHand.MAIN_HAND || (pos==null && !token(p.getMainHandItem()))) return false;
        var g=((Rounds.Access)p.level().getServer()).bedwars$game();
        if(g==null || g.level!=p.level() || g.score("bw.state","state")!=0
                || p.getTeam()==null || !p.getTeam().getName().equals("bw.wait")) return false;
        long now=g.level.getGameTime();
        if(CHEST.equals(pos) && g.level.getBlockState(pos).is(Blocks.ENDER_CHEST)) {
            cooldown.put(p,now+4);
            if(p.containerMenu==p.inventoryMenu && p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos))<=36) RoleMenu.open(p);
            return true;
        }
        if(!token(p.getMainHandItem())) return false;
        if(pos!=null && g.level.getBlockState(pos).getBlock() instanceof SignBlock) {
            cooldown.put(p,now+4);
            return false;
        }
        if(p.containerMenu!=p.inventoryMenu || cooldown.getOrDefault(p,0L)>now) return true;
        cooldown.put(p,now+6);
        Game.spectate(p);
        p.getInventory().setSelectedItem(item(p.entityTags().contains("GLOBAL.SPEC")));
        p.inventoryMenu.broadcastChanges();
        return true;
    }
}
