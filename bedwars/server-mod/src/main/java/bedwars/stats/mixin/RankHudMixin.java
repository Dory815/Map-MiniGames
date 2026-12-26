package bedwars.stats.mixin;

import bedwars.stats.RankingBoard;
import java.util.Comparator;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.scores.PlayerScoreEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class RankHudMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void bwr$draw(GuiGraphicsExtractor graphics, DeltaTracker time, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ((Hud)(Object)this).isHidden()) return;
        var scores = mc.level.getScoreboard();
        var objective = scores.getObjective(RankingBoard.OBJECTIVE);
        if (objective == null) return;
        var rows = scores.listPlayerScores(objective).stream()
            .sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed()).limit(10).toList();
        var title = "起床战争前十　评分 / 上局";
        int width = mc.font.width(title);
        for (var row : rows) width = Math.max(width, mc.font.width(row.ownerName()));
        int y = Math.max(4, (graphics.guiHeight() - 11 * (rows.size()+1))/2);
        graphics.fill(2,y-2,8+width,y+10+11*rows.size(),0x99000000);
        graphics.text(mc.font,title,5,y,0xffffd36b,true);
        for (var row : rows) {
            y += 11;
            graphics.text(mc.font,row.ownerName(),5,y,0xffffffff,true);
        }
    }
}
