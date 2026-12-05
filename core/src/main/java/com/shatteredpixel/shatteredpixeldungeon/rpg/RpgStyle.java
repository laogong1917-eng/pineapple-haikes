package com.shatteredpixel.shatteredpixeldungeon.rpg;

//dark fantasy palette for the rpg layer
//note: hardlight() reads the low 24 bits, so text colors are plain 0xRRGGBB
public class RpgStyle {

	public static final int BG        = 0xE614110D; //panel fill, ARGB for ColorBlock
	public static final int BORDER    = 0xFF403020;

	public static final int TITLE     = 0xC9A227; //old gold
	public static final int TEXT      = 0xD8CFC0; //bone white
	public static final int TEXT_DIM  = 0x8F8677;
	public static final int TEXT_FAINT= 0x6F665A;
	public static final int ACCENT    = 0x8E2E2E; //dried blood
	public static final int GOOD      = 0x7FA36A;
}
