package com.clientcool.esp;

public enum EspCategory {
	NPC("NPC", 0x55FFFF),
	HOSTILE("Wrogie moby", 0xFF5555),
	PASSIVE("Pasywne moby", 0x55FF55),
	PLAYER("Gracze", 0xFFFFFF),
	ARMOR_STAND("Stojaki na zbroje", 0xFFAA00),
	OTHER("Reszta (itemy itp.)", 0xAA55FF);

	public final String label;
	public final int defaultColor;

	EspCategory(String label, int defaultColor) {
		this.label = label;
		this.defaultColor = defaultColor;
	}
}
