package com.shatteredpixel.shatteredpixeldungeon.hextech;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import java.util.ArrayList;

//debug-only self test for the hextech rune mechanics
public class HextechSelfTest {

	private static int pass = 0, fail = 0;

	private static void check( String name, boolean ok, String detail ) {
		if (ok) pass++; else fail++;
		System.out.println( "[HEXTEST] " + (ok ? "PASS" : "FAIL") + " " + name + (detail != null ? " :: " + detail : "") );
	}

	private static void assign( Hero hero, int slot, HextechRune rune, int points ) {
		ArrayList<Talent> talents = new ArrayList<>( hero.talents.get( 0 ).keySet() );
		Talent t = talents.get( slot % talents.size() );
		hero.talents.get( 0 ).put( t, 0 );
		hero.runeMap.put( t, rune );
		for (int i = 0; i < points; i++) {
			hero.upgradeTalent( t );
		}
	}

	private static void clearRunes( Hero hero ) {
		hero.runeMap.clear();
	}

	private static int mirrorCount( Hero hero ) {
		int n = 0;
		for (Char c : Actor.chars()) {
			if (c instanceof MirrorImage && c.isAlive()) n++;
		}
		return n;
	}

	public static void run() {
		try {
			Hero hero = Dungeon.hero;
			hero.lvl = 12;

			//--- multipliers ---
			clearRunes( hero );
			assign( hero, 0, HextechRune.GLASS_CANNON, 3 );
			check( "glass cannon dealt x1.75", Math.abs( HextechRune.damageMultiplier( hero ) - 1.75f ) < 0.01f,
					"" + HextechRune.damageMultiplier( hero ) );
			check( "glass cannon taken x1.3", Math.abs( HextechRune.damageTakenMultiplier( hero ) - 1.3f ) < 0.01f,
					"" + HextechRune.damageTakenMultiplier( hero ) );

			//--- combat + kill hooks ---
			clearRunes( hero );
			assign( hero, 0, HextechRune.ELEMENTAL, 3 );
			assign( hero, 1, HextechRune.RICOCHET, 3 );
			Rat rat = new Rat();
			rat.pos = hero.pos + 1;
			GameScene.add( rat );
			int attacks = 0;
			while (rat.isAlive() && attacks < 30) {
				hero.attack( rat, 1f, 0f, 1f );
				attacks++;
			}
			check( "combat kills a rat", !rat.isAlive(), attacks + " attacks" );

			//--- mirror spawn + soul link ---
			clearRunes( hero );
			assign( hero, 0, HextechRune.MIRROR_IMAGE, 3 );
			HextechRune.onNewFloor( hero );
			check( "mirror spawns on new floor", mirrorCount( hero ) > 0, "mirrors=" + mirrorCount( hero ) );

			clearRunes( hero );
			assign( hero, 0, HextechRune.SOUL_LINK, 3 );
			MirrorImage mirror = null;
			for (Char c : Actor.chars()) {
				if (c instanceof MirrorImage && c.isAlive()) { mirror = (MirrorImage) c; break; }
			}
			if (mirror != null) {
				int before = mirror.HP;
				hero.damage( 20, rat );
				check( "soul link damages mirror", mirror.HP < before, before + " -> " + mirror.HP );
			} else {
				check( "soul link damages mirror", false, "no mirror" );
			}

			//--- time dilation ---
			clearRunes( hero );
			assign( hero, 0, HextechRune.TIME_DILATION, 3 );
			check( "time dilation enemy speed 0.85", Math.abs( HextechRune.enemySpeedMultiplier() - 0.85f ) < 0.01f,
					"" + HextechRune.enemySpeedMultiplier() );

			//--- long shot ---
			clearRunes( hero );
			assign( hero, 0, HextechRune.LONG_SHOT, 1 );
			check( "long shot min range 3", HextechRune.longShotMinRange( hero ) == 3,
					"" + HextechRune.longShotMinRange( hero ) );
			Rat near = new Rat();
			near.pos = hero.pos + 1;
			GameScene.add( near );
			boolean blocked = !hero.attack( near, 1f, 0f, 1f );
			check( "long shot blocks adjacent attack", blocked, "attack returned " + !blocked );

			//--- territory ---
			clearRunes( hero );
			assign( hero, 0, HextechRune.TERRITORY, 3 );
			HextechRune.onTurnTerritory( hero );
			HextechRune.onTurnTerritory( hero );
			HextechRune.onTurnTerritory( hero );
			Barrier b = hero.buff( Barrier.class );
			check( "territory grants shield", b != null && b.shielding() > 0,
					b == null ? "no barrier" : "" + b.shielding() );

			//--- sacrifice ---
			clearRunes( hero );
			assign( hero, 0, HextechRune.SACRIFICE, 3 );
			hero.HP = hero.HT;
			HextechRune.onNewFloor( hero );
			check( "sacrifice costs hp", hero.HP < hero.HT, hero.HP + "/" + hero.HT );

			//--- lightfoot ---
			clearRunes( hero );
			assign( hero, 0, HextechRune.LIGHTFOOT, 1 );
			hero.HP = hero.HT;
			BurningTrap trap = new BurningTrap();
			trap.pos = hero.pos;
			Dungeon.level.traps.put( hero.pos, trap );
			trap.trigger();
			check( "lightfoot ignores trap", hero.buff( Burning.class ) == null && hero.HP == hero.HT,
					"burning=" + (hero.buff( Burning.class ) != null) + " hp=" + hero.HP );

			System.out.println( "[HEXTEST] DONE pass=" + pass + " fail=" + fail );
		} catch (Throwable t) {
			fail++;
			System.out.println( "[HEXTEST] EXCEPTION " + t );
			t.printStackTrace( System.out );
			System.out.println( "[HEXTEST] DONE pass=" + pass + " fail=" + fail );
		}
	}
}
