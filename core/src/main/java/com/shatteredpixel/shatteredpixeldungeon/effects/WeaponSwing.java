package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.rpg.SwingStyle;
import com.shatteredpixel.shatteredpixeldungeon.rpg.WeaponStyles;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

//animated melee swing: arc, ring or thrust line depending on the weapon style
public class WeaponSwing extends Image {

	private static Pixmap arcPix;
	private static Pixmap ringPix;
	private static Pixmap linePix;

	private final float total;
	private final float spin;
	private final float flicker;
	private float life;

	public WeaponSwing( float cx, float cy, float angle, SwingStyle style ) {
		super( textureFor( style ) );

		total = style.time;
		life = style.time;
		spin = style.spin;
		flicker = (float)(Math.random() * 10);

		scale.set( style.scale * 2f );
		origin.set( width() / 2f, height() / 2f );
		x = cx - width() / 2f;
		y = cy - height() / 2f;
		this.angle = angle;
		hardlight( style.color );
		alpha( 0.95f );
	}

	private static Pixmap textureFor( SwingStyle style ) {
		switch (style) {
			case SPIN:
			case SMASH:
				return ringTexture();
			case THRUST:
				return lineTexture();
			default:
				return arcTexture();
		}
	}

	private static Pixmap arcTexture() {
		if (arcPix != null) return arcPix;
		int n = 64;
		Pixmap p = new Pixmap( n, n, Pixmap.Format.RGBA8888 );
		p.setBlending( Pixmap.Blending.None );
		float cx = (n - 1) / 2f;
		for (int y = 0; y < n; y++) {
			for (int x = 0; x < n; x++) {
				float dx = x - cx, dy = y - cx;
				float r = (float)Math.sqrt( dx*dx + dy*dy );
				float ang = (float)Math.toDegrees( Math.atan2( dy, dx ) );
				if (r < 19 || r > 31) continue;
				if (Math.abs( ang ) > 62) continue;
				float a = Math.min( 1f, Math.min( (r - 19) / 4f, (31 - r) / 4f ) );
				a *= Math.min( 1f, (62 - Math.abs( ang )) / 10f );
				if (a <= 0.01f) continue;
				p.setColor( 1f, 1f, 1f, a * 0.9f );
				p.drawPixel( x, y );
			}
		}
		arcPix = p;
		return arcPix;
	}

	private static Pixmap ringTexture() {
		if (ringPix != null) return ringPix;
		int n = 64;
		Pixmap p = new Pixmap( n, n, Pixmap.Format.RGBA8888 );
		p.setBlending( Pixmap.Blending.None );
		float cx = (n - 1) / 2f;
		for (int y = 0; y < n; y++) {
			for (int x = 0; x < n; x++) {
				float dx = x - cx, dy = y - cx;
				float r = (float)Math.sqrt( dx*dx + dy*dy );
				if (r < 20 || r > 30) continue;
				float a = Math.min( 1f, Math.min( (r - 20) / 4f, (30 - r) / 4f ) );
				if (a <= 0.01f) continue;
				p.setColor( 1f, 1f, 1f, a * 0.85f );
				p.drawPixel( x, y );
			}
		}
		ringPix = p;
		return ringPix;
	}

	private static Pixmap lineTexture() {
		if (linePix != null) return linePix;
		int w = 64, h = 16;
		Pixmap p = new Pixmap( w, h, Pixmap.Format.RGBA8888 );
		p.setBlending( Pixmap.Blending.None );
		float cy = (h - 1) / 2f;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				float dy = Math.abs( y - cy );
				float a = Math.max( 0f, 1f - dy / 3f );
				float tail = Math.min( 1f, x / 8f ) * Math.min( 1f, (w - 1 - x) / 12f );
				a *= tail * 0.9f;
				if (a <= 0.01f) continue;
				p.setColor( 1f, 1f, 1f, a );
				p.drawPixel( x, y );
			}
		}
		linePix = p;
		return linePix;
	}

	@Override
	public void update() {
		super.update();
		life -= Game.elapsed;
		if (life <= 0) {
			kill();
			return;
		}
		float t = 1f - life / total;
		this.angle += spin * (Game.elapsed / total);
		alpha( 0.95f * (1f - t * t) );
		float s = scale.x * (1f + 0.25f * Game.elapsed);
		scale.set( s );
		origin.set( width() / 2f, height() / 2f );
	}

	//---- spawning ----

	public static void show( Char attacker, Char target ) {
		if (attacker == null || target == null) return;
		if (attacker.sprite == null || target.sprite == null) return;
		if (Dungeon.level == null) return;

		SwingStyle style = WeaponStyles.of( attacker );

		float ax = attacker.sprite.x + attacker.sprite.width() / 2f;
		float ay = attacker.sprite.y + attacker.sprite.height() / 2f;
		float bx = target.sprite.x + target.sprite.width() / 2f;
		float by = target.sprite.y + target.sprite.height() / 2f;

		float angle = (float)Math.toDegrees( Math.atan2( by - ay, bx - ax ) );

		if (style == SwingStyle.RAPID) {
			GameScene.effect( new WeaponSwing( bx, by, angle - 22, style ) );
			GameScene.effect( new WeaponSwing( bx, by, angle, style ) );
			GameScene.effect( new WeaponSwing( bx, by, angle + 22, style ) );
		} else if (style == SwingStyle.THRUST) {
			//line starts at the attacker and snaps out to the target
			GameScene.effect( new WeaponSwing( (ax + bx) / 2f, (ay + by) / 2f, angle, style ) );
		} else {
			GameScene.effect( new WeaponSwing( bx, by, angle + (style == SwingStyle.RISING ? -90 : 0), style ) );
		}
	}
}
