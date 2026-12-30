package com.efsane.mod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.List;

public class AnimatedBookScreen extends Screen {
    private static final String[] PAGES = {
            "Efsane Kitabı\n\nBu kitapta modun bütün sırları yazıyor. Sayfaları çevir!",
            "Ejderha Meyvesi\n\nYe ve güçlen. R ile ateş topu at, G ile göğe sıçra.",
            "Güçlü Gözler\n\nV ile karanlığı gör, B ile lazer at. H ile dans et!",
            "Hırsızlık Sanatı\n\nEğil, boş elle yatağa sağ tıkla. Ev çuvalı ile evi bile taşı.",
            "Portallar\n\nAsa ile iki yere sağ tıkla ve birinden diğerine geç."
    };
    private int page;
    private final long opened = Util.getMeasuringTimeMs();
    private long turned = opened;

    public AnimatedBookScreen() { super(Text.literal("Efsane Kitabı")); }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("< Geri"), b -> turn(-1))
                .dimensions(width / 2 - 105, height / 2 + 95, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("İleri >"), b -> turn(1))
                .dimensions(width / 2 + 5, height / 2 + 95, 100, 20).build());
    }

    private void turn(int by) {
        int next = Math.max(0, Math.min(PAGES.length - 1, page + by));
        if (next == page) return;
        page = next;
        turned = Util.getMeasuringTimeMs();
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1f));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        long now = Util.getMeasuringTimeMs();
        float open = Math.min(1f, (now - opened) / 500f);
        float flip = Math.min(1f, (now - turned) / 300f);
        context.getMatrices().push();
        context.getMatrices().translate(width / 2f, height / 2f, 0);
        context.getMatrices().scale(open, open, 1f);
        context.fill(-135, -90, 135, 90, 0xFF5A2D13);
        context.fill(-128, -84, 0, 84, 0xFFF3E5C0);
        context.fill(0, -84, (int) (128 * flip), 84, 0xFFFBF0D2);
        context.fill(-2, -84, 2, 84, 0xFFB89B6A);
        context.drawText(textRenderer, "Efsane", -86, -10, 0xFF7A3B12, false);
        context.drawText(textRenderer, (page + 1) + "/" + PAGES.length, 55, 70, 0xFF7A3B12, false);
        if (flip >= 1f) {
            int length = (int) Math.min(PAGES[page].length(), (now - turned - 300) / 25);
            List<OrderedText> lines = textRenderer.wrapLines(Text.literal(PAGES[page].substring(0, Math.max(0, length))), 112);
            for (int i = 0; i < lines.size(); i++) {
                context.drawText(textRenderer, lines.get(i), 8, -74 + i * 11, 0xFF2B1B0E, false);
            }
        }
        context.getMatrices().pop();
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
