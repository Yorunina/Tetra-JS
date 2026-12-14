package net.yiran.tetrajs.core.mixins;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiButton;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.tetra.blocks.workbench.gui.GuiTweakControls;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = GuiTweakControls.class, remap = false)
public abstract class GuiTweakControlsMixin extends GuiElement {
    @Shadow @Final private GuiElement tweakControls;
    @Shadow private Map<String, Integer> tweaks;
    @Unique private GuiButton tetrajs$previous;
    @Unique private GuiButton tetrajs$next;
    @Unique private GuiString tetrajs$pageLabel;
    @Unique private int tetrajs$page;

    protected GuiTweakControlsMixin(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    @Inject(method = "update", at = @At("TAIL"))
    private void tetrajs$paginate(CallbackInfo ci) {
        if (!tweaks.isEmpty()) tweaks = new HashMap<>();
        int count = tweakControls.getNumChildren();
        if (count <= 2 && tetrajs$previous == null) return;

        if (tetrajs$previous == null) {
            tetrajs$previous = new GuiButton(14, -10, 14, 10, "<<", () -> tetrajs$showPage(tetrajs$page - 1));
            tetrajs$next = new GuiButton(-14, -10, 14, 10, ">>", () -> tetrajs$showPage(tetrajs$page + 1));
            tetrajs$pageLabel = new GuiString(34, -11, "");
            addChild(tetrajs$previous.setAttachment(GuiAttachment.bottomLeft));
            addChild(tetrajs$next.setAttachment(GuiAttachment.bottomRight));
            addChild(tetrajs$pageLabel.setAttachment(GuiAttachment.bottomLeft));
        }
        tetrajs$previous.setVisible(count > 2);
        tetrajs$next.setVisible(count > 2);
        tetrajs$pageLabel.setVisible(count > 2);
        if (count > 2) {
            int spacing = tweakControls.getChild(1).getY();
            tweakControls.setHeight(2 * spacing);
            for (int i = 2; i < count; i++) {
                tweakControls.getChild(i).setY(i % 2 * spacing);
            }
            tetrajs$showPage(0);
        }
    }

    @Unique
    private void tetrajs$showPage(int page) {
        int count = tweakControls.getNumChildren();
        int pages = (count + 1) / 2;
        tetrajs$page = page;
        for (int i = 0; i < count; i++) {
            tweakControls.getChild(i).setVisible(i / 2 == page);
        }
        tetrajs$previous.setEnabled(page > 0);
        tetrajs$next.setEnabled(page + 1 < pages);
        tetrajs$pageLabel.setString((page + 1) + "/" + pages);
    }
}
