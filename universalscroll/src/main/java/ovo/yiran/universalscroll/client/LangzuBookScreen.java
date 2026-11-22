package ovo.yiran.universalscroll.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.FormattedCharSequence;
import ovo.yiran.universalscroll.UniversalScroll;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * 《龙族》阅读界面：左侧封面 + 章节目录，右侧正文，按字符宽度自动分页。
 * <p>
 * 正文来自 {@code assets/universalscroll/langzu/volX.txt}，封面来自 {@code textures/gui/langzu_cover_X.png}。
 * 均为本地资源，不随公开仓库分发。
 */
public class LangzuBookScreen extends Screen {
    private static final int LINE_HEIGHT = 10;
    private static final Pattern CHAPTER_PATTERN =
            Pattern.compile("^第[一二三四五六七八九十百零〇0-9]+[幕章节卷].*$");

    private final int volume;
    private final List<Chapter> chapters = new ArrayList<>();
    private final List<List<FormattedCharSequence>> pages = new ArrayList<>();
    private final FormattedCharSequence blankLine = Component.literal("").getVisualOrderText();

    private boolean loaded;
    private String loadError;

    private int chapterIndex;
    private int pageIndex;
    private int chapterScroll;

    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private int coverX;
    private int coverY;
    private int coverSize;
    private int listLeft;
    private int listRight;
    private int listTop;
    private int listBottom;
    private int textLeft;
    private int textStartY;
    private int textWidth;
    private int maxLines;

    public LangzuBookScreen(int volume) {
        super(Component.translatable("item.universalscroll.langzu_book_" + volume));
        this.volume = volume;
    }

    @Override
    protected void init() {
        super.init();
        panelW = Math.min(520, this.width - 40);
        panelH = Math.min(310, this.height - 40);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        coverSize = Math.min(96, panelH - 60);
        coverX = panelX + 12;
        coverY = panelY + 26;

        listLeft = panelX + 10;
        listRight = panelX + 152;
        listTop = coverY + coverSize + 8;
        listBottom = panelY + panelH - 10;

        textLeft = panelX + 164;
        textWidth = panelW - 178;
        textStartY = panelY + 44;
        maxLines = Math.max(4, (panelY + panelH - 34 - textStartY) / LINE_HEIGHT);

        if (!loaded) {
            load();
            loaded = true;
        }
        clampChapterScroll();
        rebuildPages();
    }

    private void load() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID,
                "langzu/vol" + volume + ".txt");
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            loadError = id.toString();
            return;
        }

        String text;
        try (InputStream stream = resource.get().open()) {
            text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            loadError = exception.getMessage();
            return;
        }

        Chapter current = null;
        List<String> preface = new ArrayList<>();
        for (String raw : text.split("\\r?\\n")) {
            String line = raw.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (CHAPTER_PATTERN.matcher(line).matches()) {
                if (current != null) {
                    chapters.add(current);
                }
                current = new Chapter(line, new ArrayList<>());
            } else if (current != null) {
                current.paragraphs().add(line);
            } else {
                preface.add(line);
            }
        }
        if (current != null) {
            chapters.add(current);
        }
        if (chapters.isEmpty() && !preface.isEmpty()) {
            chapters.add(new Chapter(getTitle().getString(), preface));
        }
    }

    private void rebuildPages() {
        pages.clear();
        if (chapters.isEmpty()) {
            return;
        }

        List<FormattedCharSequence> current = new ArrayList<>();
        for (String paragraph : chapters.get(chapterIndex).paragraphs()) {
            List<FormattedCharSequence> lines = this.font.split(Component.literal("　　" + paragraph), textWidth);
            for (FormattedCharSequence line : lines) {
                if (current.size() >= maxLines) {
                    pages.add(current);
                    current = new ArrayList<>();
                }
                current.add(line);
            }
            if (current.size() < maxLines) {
                current.add(blankLine);
            }
        }
        if (!current.isEmpty()) {
            pages.add(current);
        }
        if (pages.isEmpty()) {
            pages.add(List.of(blankLine));
        }
        pageIndex = Math.min(pageIndex, pages.size() - 1);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xC8000000);
        graphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xF0101016);
        graphics.fill(panelX, panelY, panelX + panelW, panelY + 1, 0xFF44445A);
        graphics.fill(panelX, panelY + panelH - 1, panelX + panelW, panelY + panelH, 0xFF44445A);
        graphics.fill(panelX, panelY, panelX + 1, panelY + panelH, 0xFF44445A);
        graphics.fill(panelX + panelW - 1, panelY, panelX + panelW, panelY + panelH, 0xFF44445A);

        graphics.drawCenteredString(this.font, getTitle(), panelX + panelW / 2, panelY + 8, 0xFFE8C66A);
        graphics.blit(coverTexture(), coverX, coverY, coverSize, coverSize, 0.0F, 0.0F, 128, 128, 128, 128);

        renderChapterList(graphics, mouseX, mouseY);

        if (loadError != null) {
            graphics.drawString(this.font, Component.translatable("gui.universalscroll.book.missing", loadError),
                    textLeft, textStartY, 0xFFFF8A80, false);
        } else if (!chapters.isEmpty()) {
            graphics.drawString(this.font, trim(chapters.get(chapterIndex).title(), textWidth),
                    textLeft, panelY + 28, 0xFFE8C66A, false);
            List<FormattedCharSequence> page = pages.get(pageIndex);
            for (int i = 0; i < page.size(); i++) {
                graphics.drawString(this.font, page.get(i), textLeft, textStartY + i * LINE_HEIGHT,
                        0xFFEDE6D6, false);
            }
        }

        renderFooter(graphics, mouseX, mouseY);
    }

    private void renderChapterList(GuiGraphics graphics, int mouseX, int mouseY) {
        int rowHeight = 12;
        int visibleRows = Math.max(1, (listBottom - listTop) / rowHeight);
        graphics.enableScissor(listLeft, listTop, listRight, listBottom);
        for (int row = 0; row < visibleRows; row++) {
            int index = chapterScroll + row;
            if (index >= chapters.size()) {
                break;
            }
            int y = listTop + row * rowHeight;
            boolean hovered = isInside(mouseX, mouseY, listLeft, y, listRight - listLeft, rowHeight);
            if (index == chapterIndex) {
                graphics.fill(listLeft, y, listRight, y + rowHeight - 1, 0x30FFD98A);
            }
            int color = index == chapterIndex ? 0xFFE8C66A : (hovered ? 0xFFFFFFFF : 0xFF9A9AA8);
            graphics.drawString(this.font, trim(chapters.get(index).title(), listRight - listLeft - 4),
                    listLeft + 2, y + 2, color, false);
        }
        graphics.disableScissor();
    }

    private void renderFooter(GuiGraphics graphics, int mouseX, int mouseY) {
        int footerY = panelY + panelH - 20;
        int prevX = textLeft;
        int nextX = panelX + panelW - 24;
        boolean canPrev = pageIndex > 0 || chapterIndex > 0;
        boolean canNext = pageIndex + 1 < pages.size() || chapterIndex + 1 < chapters.size();

        drawArrow(graphics, prevX, footerY, "<", canPrev, mouseX, mouseY);
        drawArrow(graphics, nextX, footerY, ">", canNext, mouseX, mouseY);

        if (!pages.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.universalscroll.book.page", pageIndex + 1, pages.size()),
                    panelX + panelW / 2 + 24, footerY + 2, 0xFF8A8A99);
        }
    }

    private void drawArrow(GuiGraphics graphics, int x, int y, String symbol, boolean enabled,
                           int mouseX, int mouseY) {
        boolean hovered = enabled && isInside(mouseX, mouseY, x - 2, y - 2, 14, 14);
        int color = !enabled ? 0xFF4A4A55 : (hovered ? 0xFFFFFFFF : 0xFFB8B8C8);
        if (hovered) {
            graphics.fill(x - 2, y - 2, x + 12, y + 12, 0x30FFFFFF);
        }
        graphics.drawString(this.font, symbol, x, y, color, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int row = chapterAt(mouseX, mouseY);
            if (row >= 0) {
                chapterIndex = row;
                pageIndex = 0;
                clampChapterScroll();
                rebuildPages();
                return true;
            }

            int footerY = panelY + panelH - 20;
            if (isInside(mouseX, mouseY, textLeft - 2, footerY - 2, 14, 14)) {
                previousPage();
                return true;
            }
            if (isInside(mouseX, mouseY, panelX + panelW - 26, footerY - 2, 14, 14)) {
                nextPage();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY < 0) {
            nextPage();
        } else if (scrollY > 0) {
            previousPage();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT || keyCode == GLFW.GLFW_KEY_PAGE_DOWN || keyCode == GLFW.GLFW_KEY_DOWN) {
            nextPage();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_PAGE_UP || keyCode == GLFW.GLFW_KEY_UP) {
            previousPage();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void nextPage() {
        if (pageIndex + 1 < pages.size()) {
            pageIndex++;
            return;
        }
        if (chapterIndex + 1 < chapters.size()) {
            chapterIndex++;
            pageIndex = 0;
            clampChapterScroll();
            rebuildPages();
        }
    }

    private void previousPage() {
        if (pageIndex > 0) {
            pageIndex--;
            return;
        }
        if (chapterIndex > 0) {
            chapterIndex--;
            clampChapterScroll();
            rebuildPages();
            pageIndex = pages.size() - 1;
        }
    }

    private void clampChapterScroll() {
        int rowHeight = 12;
        int visibleRows = Math.max(1, (listBottom - listTop) / rowHeight);
        chapterScroll = Math.min(chapterScroll, Math.max(0, chapters.size() - visibleRows));
        chapterScroll = Math.max(0, Math.min(chapterScroll, chapterIndex));
        if (chapterIndex - chapterScroll >= visibleRows) {
            chapterScroll = chapterIndex - visibleRows + 1;
        }
    }

    private int chapterAt(double mouseX, double mouseY) {
        if (!isInside(mouseX, mouseY, listLeft, listTop, listRight - listLeft, listBottom - listTop)) {
            return -1;
        }
        int rowHeight = 12;
        int row = (int) ((mouseY - listTop) / rowHeight);
        int index = chapterScroll + row;
        return index >= 0 && index < chapters.size() ? index : -1;
    }

    private ResourceLocation coverTexture() {
        return ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "textures/gui/langzu_cover_" + volume + ".png");
    }

    private String trim(String text, int maxWidth) {
        if (text == null) {
            return "";
        }
        if (this.font.width(text) <= maxWidth) {
            return text;
        }
        return this.font.plainSubstrByWidth(text, Math.max(0, maxWidth - 6)) + "...";
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private record Chapter(String title, List<String> paragraphs) {
    }
}
