package com.shatteredpixel.shatteredpixeldungeon.rpg;

//visual style of a melee swing, chosen by the equipped weapon
public enum SwingStyle {
	HORIZONTAL( 0.18f,  55f, 0.62f, 0xFFFFFF ), //横劈
	RISING    ( 0.20f,  70f, 0.60f, 0xFFFFD8 ), //上挑
	THRUST    ( 0.15f,   0f, 0.55f, 0xFFF0C0 ), //突刺/回马枪
	SPIN      ( 0.30f, 200f, 0.75f, 0xFFD080 ), //旋斩
	RAPID     ( 0.11f, 110f, 0.45f, 0xE8F4FF ), //连刺
	SMASH     ( 0.26f,  90f, 0.85f, 0xFFB060 ), //重砸
	FIST      ( 0.13f,  80f, 0.42f, 0xF0E0D0 ); //空手

	public final float time;
	public final float spin;
	public final float scale;
	public final int color;

	SwingStyle( float time, float spin, float scale, int color ) {
		this.time = time;
		this.spin = spin;
		this.scale = scale;
		this.color = color;
	}
}
