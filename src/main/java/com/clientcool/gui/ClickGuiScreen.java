package com.clientcool.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

import com.clientcool.esp.EspCategory;
import com.clientcool.esp.EspConfig;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;

/** Three compact columns in the same style as the HUD. */
public class ClickGuiScreen extends Screen {
	private static final int COLUMN = 118;
	private static final int GAP = 6;
	private static final int ROW = 16;

	private final KeyBinding openKey;
	private final List<Row> rows = new ArrayList<>();
	private Row dragging;

	/** One clickable line. slider is null for plain buttons. */
	private record Row(int column, int index, Supplier<String> label, BooleanSupplier on,
			Runnable click, Runnable rightClick, Slider slider) {
	}

	private record Slider(int min, int max, Supplier<Integer> get, IntConsumer set) {
	}

	public ClickGuiScreen(KeyBinding openKey) {
		super(Text.literal("Clientcool"));
		this.openKey = openKey;
	}

	@Override
	protected void init() {
		rows.clear();
		int i = 0;
		button(0, i++, "Auto Swing", () -> config().autoSwingEnabled,
				() -> config().autoSwingEnabled = !config().autoSwingEnabled);
		slider(0, i++, "Charge", new Slider(90, 100, () -> config().autoSwingMinChargePercent,
				v -> config().autoSwingMinChargePercent = v));
		button(0, i++, "Smart Jump", () -> config().autoSwingSmartJumpTiming,
				() -> config().autoSwingSmartJumpTiming = !config().autoSwingSmartJumpTiming);
		button(0, i++, "Weapons Only", () -> config().autoSwingToolsAndWeaponsOnly,
				() -> config().autoSwingToolsAndWeaponsOnly = !config().autoSwingToolsAndWeaponsOnly);

		i = 0;
		button(1, i++, "ESP", () -> config().enabled, () -> config().enabled = !config().enabled);
		slider(1, i++, "Range", new Slider(EspConfig.MIN_RANGE, EspConfig.MAX_RANGE, () -> config().range,
				v -> config().range = v));
		for (EspCategory category : EspCategory.values()) {
			rows.add(new Row(1, i++, () -> name(category), () -> config().isOn(category),
					() -> config().toggle(category), () -> config().nextColor(category), null));
		}

		i = 0;
		button(2, i++, "Module List", () -> config().moduleListEnabled,
				() -> config().moduleListEnabled = !config().moduleListEnabled);
		button(2, i++, "Target HUD", () -> config().targetHudEnabled,
				() -> config().targetHudEnabled = !config().targetHudEnabled);
		button(2, i++, "Save Config", () -> false, EspConfig::save);
		button(2, i++, "Load Config", () -> false, () -> EspConfig.load(null));
	}

	private static EspConfig config() {
		return EspConfig.get();
	}

	private void button(int column, int index, String label, BooleanSupplier on, Runnable click) {
		rows.add(new Row(column, index, () -> label, on, click, null, null));
	}

	private void slider(int column, int index, String label, Slider slider) {
		rows.add(new Row(column, index, () -> label + ": " + slider.get().get(), () -> false, null, null, slider));
	}

	private int columnX(int column) {
		return (width - (COLUMN * 3 + GAP * 2)) / 2 + column * (COLUMN + GAP);
	}

	private int top() {
		return Math.max(6, (height - ROW * 9) / 2);
	}

	private int rowY(Row row) {
		return top() + ROW * (row.index() + 1);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		String[] titles = { "Combat", "Visuals", "Client" };
		for (int column = 0; column < titles.length; column++) {
			Ui.rounded(context, columnX(column), top(), COLUMN, ROW, Ui.PANEL);
			context.fill(columnX(column), top() + ROW - 1, columnX(column) + COLUMN, top() + ROW, Ui.GOLD);
			Ui.draw(context, titles[column], columnX(column) + 6, top() + 4, Ui.WHITE);
		}
		for (Row row : rows) {
			int x = columnX(row.column());
			int y = rowY(row);
			context.fill(x, y, x + COLUMN, y + ROW, over(row, mouseX, mouseY) ? Ui.HOVER : Ui.PANEL);
			if (row.slider() != null) {
				Slider slider = row.slider();
				float part = (float) (slider.get().get() - slider.min()) / (slider.max() - slider.min());
				context.fill(x, y + ROW - 2, x + Math.round(COLUMN * part), y + ROW, Ui.GOLD);
			}
			int color = row.slider() != null ? Ui.WHITE : row.on().getAsBoolean() ? Ui.GOLD : Ui.MUTED;
			Ui.draw(context, row.label().get(), x + 6, y + 4, color);
		}
		for (int i = 0; i < EspCategory.values().length; i++) {
			int y = top() + ROW * (i + 3);
			context.fill(columnX(1) + COLUMN - 12, y + 5, columnX(1) + COLUMN - 6, y + 11,
					0xFF000000 | config().color(EspCategory.values()[i]));
		}
	}

	private boolean over(Row row, double mouseX, double mouseY) {
		int x = columnX(row.column());
		int y = rowY(row);
		return mouseX >= x && mouseX < x + COLUMN && mouseY >= y && mouseY < y + ROW;
	}

	private void slide(Row row, double mouseX) {
		Slider slider = row.slider();
		double part = Math.max(0.0, Math.min(1.0, (mouseX - columnX(row.column())) / COLUMN));
		slider.set().accept((int) Math.round(slider.min() + part * (slider.max() - slider.min())));
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		for (Row row : rows) {
			if (!over(row, click.x(), click.y())) continue;
			if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
				if (row.slider() != null) {
					dragging = row;
					slide(row, click.x());
				} else {
					row.click().run();
				}
			} else if (click.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && row.rightClick() != null) {
				row.rightClick().run();
			}
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (dragging == null) return super.mouseDragged(click, offsetX, offsetY);
		slide(dragging, click.x());
		return true;
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = null;
		return super.mouseReleased(click);
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (openKey.matchesKey(input)) {
			close();
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public void removed() {
		EspConfig.save();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private static String name(EspCategory category) {
		return switch (category) {
			case NPC -> "NPCs";
			case HOSTILE -> "Hostile Mobs";
			case PASSIVE -> "Passive Mobs";
			case PLAYER -> "Players";
			case ARMOR_STAND -> "Armor Stands";
			case OTHER -> "Other";
		};
	}
}
