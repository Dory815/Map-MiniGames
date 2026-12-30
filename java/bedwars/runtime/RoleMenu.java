package bedwars.runtime;

import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemLore;

/** 独立的 9×3 末影箱界面。唯一可持久化的状态是四项投入数量。 */
public final class RoleMenu extends ChestMenu {
    private static final int TOTAL=Lobby.TOTAL, POOL=4;
    private static final int[] BAGS={10,12,14,16};
    private static final String[] NAMES={"资源","战斗","拆家","守家"};
    private static final DyeColor[] COLORS={DyeColor.LIME,DyeColor.RED,DyeColor.PURPLE,DyeColor.LIGHT_BLUE};
    private static final ChatFormatting[] TEXT={ChatFormatting.GREEN,ChatFormatting.RED,ChatFormatting.LIGHT_PURPLE,ChatFormatting.AQUA};
    private static final Component HELP=Component.literal("左键整叠，右键 1 粒").withStyle(ChatFormatting.YELLOW);

    private final ServerPlayer owner;
    private final int[] weights;
    private int held;

    public static void open(ServerPlayer player) {
        if (player.isSpectator() || player.isDeadOrDying() || player.containerMenu instanceof RoleMenu) return;
        if (!player.containerMenu.getCarried().isEmpty()) {
            player.sendOverlayMessage(Component.literal("请先放下光标上的物品"));
            return;
        }
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new RoleMenu(id,inventory,player),
                Component.literal("分队偏好 · 自动保存")));
    }

    private RoleMenu(int id, Inventory inventory, ServerPlayer player) {
        super(MenuType.GENERIC_9x3,id,inventory,new SimpleContainer(27),3);
        owner=player;
        weights=Lobby.weights(player);
        render();
    }

    private int allocated() {
        int total=0;
        for (int weight:weights) total+=weight;
        return total;
    }

    private void render() {
        int used=allocated(), free=TOTAL-used-held;
        var pool=free==0 ? new ItemStack(Items.STAINED_GLASS_PANE.pick(DyeColor.GRAY)) : new ItemStack(Items.IRON_NUGGET,free);
        pool.set(DataComponents.ITEM_NAME,Component.literal("未分配 · "+free+" 粒").withStyle(ChatFormatting.AQUA));
        pool.set(DataComponents.LORE,new ItemLore(List.of(HELP,Component.literal("拿起铁粒，再点击下方收纳袋放入"))));
        getContainer().setItem(POOL,pool);
        for (int i=0;i<BAGS.length;i++) {
            int count=weights[i];
            var bag=new ItemStack(Items.DYED_BUNDLE.pick(COLORS[i]));
            bag.set(DataComponents.ITEM_NAME,Component.literal(NAMES[i]).withStyle(TEXT[i]));
            bag.set(DataComponents.BUNDLE_CONTENTS,count==0 ? BundleContents.EMPTY :
                    new BundleContents(List.of(new ItemStackTemplate(Items.IRON_NUGGET,count))));
            String share=used==0 ? "默认均分" : count+" / "+used+" 粒";
            bag.set(DataComponents.LORE,new ItemLore(List.of(
                    Component.literal(share).withStyle(ChatFormatting.WHITE),HELP,
                    Component.literal("手持铁粒放入，空手取出"))));
            getContainer().setItem(BAGS[i],bag);
        }
        var note=new ItemStack(Items.PAPER);
        note.set(DataComponents.ITEM_NAME,Component.literal("资源 "+weights[0]+"  战斗 "+weights[1]+"  拆家 "+weights[2]+"  守家 "+weights[3]));
        note.set(DataComponents.LORE,new ItemLore(List.of(Component.literal("按袋内铁粒的比例分配评分"),
                Component.literal("未分配的铁粒不参与计算，全部取出则均分"))));
        getContainer().setItem(22,note);
        setCarried(held==0 ? ItemStack.EMPTY : new ItemStack(Items.IRON_NUGGET,held));
    }

    @Override public void clicked(int slot,int button,ContainerInput input,Player player) {
        // 只处理铁粒池与四个收纳袋的普通点击。忽略背包、数字键、拖动、丢弃和所有快捷转移。
        if (player!=owner || owner.containerMenu!=this) return;
        transfer(slot,button,input);
    }

    private void transfer(int slot,int button,ContainerInput input) {
        if (input!=ContainerInput.PICKUP || (button!=0 && button!=1)) return;
        int role=Arrays.binarySearch(BAGS,slot);
        if (role<0 && slot!=POOL) return;
        int available=role<0 ? TOTAL-allocated()-held : weights[role];
        if (held==0 && available==0) return;
        int amount=button==1 ? 1 : (held==0 ? available : held);
        int change=held==0 ? -amount : amount;
        held-=change;
        if (role>=0) {
            weights[role]+=change;
            Lobby.save(owner,weights);
        }
        render();
    }

    @Override public ItemStack quickMoveStack(Player player,int slot) { return ItemStack.EMPTY; }
    @Override public void setSelectedBundleItemIndex(int slot,int index) {}

    @Override public void removed(Player player) {
        // 原版会把光标上的物品退回玩家背包，需要在调用父类前清除。
        held=0;
        setCarried(ItemStack.EMPTY);
        getContainer().clearContent();
        super.removed(player);
    }
}
