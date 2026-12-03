/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.shatteredpixel.shatteredpixeldungeon.hextech;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

//In the hextech dungeon every talent slot is replaced by a random hextech rune.
//The talent system itself is untouched: the same slots, tiers, points and UI are used,
//only the rune's effect, name and icon differ from the class talent normally found there.
public enum HextechRune {

	//---- on hit ----
	CRITICAL( 1 ),
	EXECUTIONER( 2 ),
	AMBUSH( 3 ),
	FROSTBITE( 4 ),
	IGNITION( 5 ),
	VENOM( 6 ),
	CONCUSSION( 7 ),
	KNOCKBACK( 8 ),
	SIPHON( 9 ),
	WHIRLWIND( 10 ),
	LACERATE( 11 ),
	ENFEEBLE( 12 ),
	ARCLIGHT( 13 ),
	MARKSMAN( 14 ),
	BRAWLER( 15 ),
	FIRSTBLOOD( 16 ),
	INERTIA( 17 ),
	OVERWHELM( 18 ),

	//---- on damaged ----
	THORNS( 19 ),
	BULWARK( 20 ),
	LASTSTAND( 21 ),
	DEFLECTION( 22 ),
	VENGEANCE( 23 ),
	SECONDWIND( 24 ),
	TERROR( 25 ),
	PHASE( 26 ),
	ADRENALINE( 27 ),
	STONEFORM( 28 ),
	RECOIL( 29 ),
	BLOODPRICE( 30 ),
	GRIT( 31 ),
	ARMORED_SOUL( 32 ),

	//---- on kill ----
	SOULDRINK( 33 ),
	SOULSHIELD( 34 ),
	RAMPAGE( 35 ),
	SCAVENGER( 36 ),
	BOUNTY( 37 ),
	KILLHASTE( 38 ),
	VANISH( 39 ),
	CORPSEBURST( 40 ),
	SOULCHAIN( 41 ),
	REAPER( 42 ),
	FEAST( 43 ),
	MOMENTUM_KILL( 44 ),

	//---- on turn ----
	AURA( 45 ),
	VIGOR( 46 ),
	WANDSURGE( 47 ),
	SHIELDFLOW( 48 ),
	HUNT( 49 ),
	FOCUS( 50 ),
	MEDITATE( 51 ),
	PREDATOR( 52 ),
	SPIKES( 53 ),
	BLOOM( 54 ),
	SIPHON_TURN( 55 ),
	OVERCHARGE( 56 ),

	//---- on new floor ----
	WARD( 57 ),
	SWIFT( 58 ),
	VEIL( 59 ),
	CARTOGRAPHY( 60 ),
	SCOUT( 61 ),
	SUPPLY( 62 ),
	SANCTUARY( 63 ),
	RESOLVE( 64 ),

	//---- on pickup ----
	GREED( 65 ),
	APPRAISE( 66 ),
	HOARDER( 67 ),
	LUCKY( 68 ),

	//---- playstyle changers ----
	SIZE_SHIFT( 69 ),
	LONG_SHOT( 70 ),
	GLASS_CANNON( 71 ),
	ECHO( 72 ),
	SACRIFICE( 73 ),
	ETHEREAL( 74 ),
	LIGHTFOOT( 75 ),
	TIME_DILATION( 76 ),
	GLUTTONY( 77 ),
	BLOOD_MAGIC( 78 ),
	SPACE_FOLD( 79 ),
	UNARMED_MASTER( 80 ),
	BLOODTHIRST( 81 ),
	MIRROR_IMAGE( 82 ),
	CURSE_AFFINITY( 83 ),
	SOUL_HARVEST( 84 ),
	SOUL_LINK( 85 );

	public final int icon;

	HextechRune( int order ) {
		this.icon = order - 1;
	}

	public String title() {
		return Messages.get( HextechRune.class, name().toLowerCase( Locale.ENGLISH ) );
	}

	public String desc() {
		return Messages.get( HextechRune.class, name().toLowerCase( Locale.ENGLISH ) + "_desc" );
	}

	//---- assignment ----

	public static HextechRune forTalent( Hero hero, Talent talent ) {
		if (hero == null || talent == null) {
			return null;
		}

		HextechRune rune = hero.runeMap.get( talent );
		if (rune != null) {
			return rune;
		}

		//talents added mid-run (subclass, armor ability) get their rune when first needed
		if (!hero.hasTalentSlot( talent )) {
			return null;
		}

		Random.pushGenerator( Dungeon.seed * 31L + talent.ordinal() * 131L + 17L );
		try {
			rune = random( hero.runeMap );
		} finally {
			Random.popGenerator();
		}
		hero.runeMap.put( talent, rune );
		return rune;
	}

	public static LinkedHashMap<Talent, HextechRune> rollForRun( Hero hero ) {
		LinkedHashMap<Talent, HextechRune> map = new LinkedHashMap<>();

		Random.pushGenerator( Dungeon.seed * 131L + 7777L );
		try {
			for (LinkedHashMap<Talent, Integer> tier : hero.talents) {
				for (Talent talent : tier.keySet()) {
					map.put( talent, random( map ) );
				}
			}
		} finally {
			Random.popGenerator();
		}

		return map;
	}

	private static HextechRune random( LinkedHashMap<Talent, HextechRune> used ) {
		ArrayList<HextechRune> pool = new ArrayList<>();
		for (HextechRune rune : values()) {
			if (!used.containsValue( rune )) {
				pool.add( rune );
			}
		}
		if (pool.isEmpty()) {
			pool.add( values()[Random.Int( values().length )] );
		}
		return pool.get( Random.Int( pool.size() ) );
	}

	public static int points( Hero hero, HextechRune rune ) {
		if (hero == null) {
			return 0;
		}
		for (Map.Entry<Talent, HextechRune> e : hero.runeMap.entrySet()) {
			if (e.getValue() == rune) {
				return hero.pointsInTalent( e.getKey() );
			}
		}
		return 0;
	}

	public static void applyUpgrade( Hero hero, Talent talent ) {
	}

	//================================================================================
	// playstyle helpers
	//================================================================================

	public static boolean has( Hero hero, HextechRune rune ) {
		return points( hero, rune ) > 0;
	}

	private static boolean big( Hero hero ) {
		return count( hero, SIZE_SHIFT ) % 2 == 0;
	}

	public static float damageMultiplier( Hero hero ) {
		float m = 1f;
		int p;
		if ((p = points( hero, GLASS_CANNON )) > 0) m *= 1f + 0.25f * p;
		if ((p = points( hero, SIZE_SHIFT )) > 0) m *= big( hero ) ? 1.2f + 0.05f * p : 1f - 0.05f * p;
		if ((p = points( hero, LONG_SHOT )) > 0) m *= 1f + 0.1f * p;
		if ((p = points( hero, UNARMED_MASTER )) > 0) {
			m *= com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce.fightingUnarmed( hero )
					? 1.5f + 0.5f * p : 1f - 0.15f * p;
		}
		return m;
	}

	public static float damageTakenMultiplier( Hero hero ) {
		float m = 1f;
		int p;
		if ((p = points( hero, GLASS_CANNON )) > 0) m *= 1f + 0.1f * p;
		if ((p = points( hero, ETHEREAL )) > 0) m *= Math.max( 0.5f, 1f - (0.1f + 0.1f * p) );
		return m;
	}

	public static float attackDelayMultiplier( Hero hero ) {
		return speedMultiplier( hero );
	}

	public static float speedMultiplier( Hero hero ) {
		int p = points( hero, SIZE_SHIFT );
		if (p <= 0) return 1f;
		return big( hero ) ? 1f - (0.1f + 0.02f * p) : 1f + (0.15f + 0.03f * p);
	}

	//straight line of sight, blocked by impassable terrain
	public static float enemySpeedMultiplier() {
		Hero hero = Dungeon.hero;
		if (hero == null) return 1f;
		int p = points( hero, TIME_DILATION );
		if (p <= 0) return 1f;
		return Math.max( 0.6f, 1f - 0.05f * p );
	}

	public static int longShotMinRange( Hero hero ) {
		return Math.max( 1, 4 - points( hero, LONG_SHOT ) );
	}

	public static boolean clearShot( Hero hero, int target ) {
		int w = Dungeon.level.width();
		int x0 = hero.pos % w, y0 = hero.pos / w;
		int x1 = target % w, y1 = target / w;
		int dx = Math.abs( x1 - x0 ), dy = Math.abs( y1 - y0 );
		int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
		int err = dx - dy;
		int x = x0, y = y0;
		while (true) {
			if (x == x1 && y == y1) return true;
			int cell = x + y * w;
			if (!(x == x0 && y == y0) && Dungeon.level.solid[cell]) return false;
			int e2 = 2 * err;
			if (e2 > -dy) { err -= dy; x += sx; }
			if (e2 < dx) { err += dx; y += sy; }
			if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) return false;
		}
	}

	//================================================================================
	// hooks
	//================================================================================

	private static final java.util.WeakHashMap<Hero, java.util.HashMap<HextechRune, Integer>> counters = new java.util.WeakHashMap<>();
	private static boolean busy = false;
	private static final java.util.WeakHashMap<Hero, Integer> turns = new java.util.WeakHashMap<>();

	private static int count( Hero hero, HextechRune rune ) {
		java.util.HashMap<HextechRune, Integer> map = counters.get( hero );
		if (map == null) {
			map = new java.util.HashMap<>();
			counters.put( hero, map );
		}
		Integer v = map.get( rune );
		return v == null ? 0 : v;
	}

	private static int count( Hero hero, HextechRune rune, int delta ) {
		java.util.HashMap<HextechRune, Integer> map = counters.get( hero );
		if (map == null) {
			map = new java.util.HashMap<>();
			counters.put( hero, map );
		}
		int v = (map.get( rune ) == null ? 0 : map.get( rune )) + delta;
		map.put( rune, v );
		return v;
	}

	private static final java.util.WeakHashMap<Hero, java.util.HashSet<HextechRune>> flags = new java.util.WeakHashMap<>();

	private static boolean flagged( Hero hero, HextechRune rune ) {
		java.util.HashSet<HextechRune> set = flags.get( hero );
		return set != null && set.contains( rune );
	}

	private static void setFlag( Hero hero, HextechRune rune ) {
		java.util.HashSet<HextechRune> set = flags.get( hero );
		if (set == null) {
			set = new java.util.HashSet<>();
			flags.put( hero, set );
		}
		set.add( rune );
	}

	private static void clearFlag( Hero hero, HextechRune rune ) {
		java.util.HashSet<HextechRune> set = flags.get( hero );
		if (set != null) set.remove( rune );
	}

	private static void resetCounters( Hero hero ) {
		java.util.HashMap<HextechRune, Integer> map = counters.get( hero );
		if (map != null) {
			map.clear();
		}
		java.util.HashSet<HextechRune> set = flags.get( hero );
		if (set != null) set.clear();
	}

	private static void strike( Hero hero, Char target, int dmg ) {
		if (target != null && target.isAlive() && dmg > 0) {
			target.damage( dmg, hero );
		}
	}

	private static void shield( Hero hero, int amount ) {
		if (has( hero, ETHEREAL )) return;
		Buff.affect( hero, Barrier.class ).setShield( barrier( hero ) + amount );
	}

	private static int barrier( Hero hero ) {
		Barrier b = hero.buff( Barrier.class );
		return b == null ? 0 : b.shielding();
	}

	private static int adj( Char c, int range ) {
		int n = 0;
		for (int i : PathFinder.NEIGHBOURS8) {
			Char other = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( c.pos + i );
			if (other != null && other != c && other.isAlive()) {
				n++;
			}
		}
		return n;
	}

	//---- hero hits a target ----

	public static void onHit( Hero hero, Char enemy, int dmg ) {
		if (busy || hero == null || enemy == null || dmg <= 0) return;
		busy = true;
		try {
			int fb = points( hero, FIRSTBLOOD );
			if (fb > 0 && count( hero, FIRSTBLOOD ) == 0) {
				count( hero, FIRSTBLOOD, 1 );
				strike( hero, enemy, Math.round( dmg * (0.3f + 0.2f * fb) ) );
			}

			for (Map.Entry<Talent, HextechRune> e : hero.runeMap.entrySet()) {
				int p = hero.pointsInTalent( e.getKey() );
				if (p <= 0) continue;

				switch (e.getValue()) {
					case CRITICAL:
						if (Random.Float() < 0.12f * p) strike( hero, enemy, dmg );
						break;
					case EXECUTIONER:
						if (enemy.HP < enemy.HT * 0.3f) strike( hero, enemy, Math.max( 1, dmg * p / 2 ) );
						break;
					case AMBUSH:
						if (enemy.HP >= enemy.HT) strike( hero, enemy, Math.round( dmg * (0.4f + 0.3f * p) ) );
						break;
					case FROSTBITE:
						if (Random.Float() < 0.1f * p) Buff.affect( enemy, Chill.class, 2f + p );
						break;
					case IGNITION:
						if (Random.Float() < 0.1f * p) Buff.affect( enemy, Burning.class ).reignite( enemy, 3f + p );
						break;
					case VENOM:
						if (Random.Float() < 0.1f * p) Buff.affect( enemy, Poison.class ).set( 2f + p );
						break;
					case CONCUSSION:
						if (Random.Float() < 0.05f * p) Buff.affect( enemy, Paralysis.class, 1f );
						break;
					case KNOCKBACK:
						if (Random.Float() < 0.1f * p) push( hero, enemy );
						break;
					case SIPHON:
						hero.HP = Math.min( hero.HT, hero.HP + Math.max( 1, dmg * p * 15 / 100 ) );
						break;
					case WHIRLWIND:
						for (int i : PathFinder.NEIGHBOURS8) {
							Char other = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( enemy.pos + i );
							if (other != null && other != hero && other != enemy && other instanceof Mob) {
								strike( hero, other, Math.max( 1, dmg * 3 * p / 100 ) );
							}
						}
						break;
					case LACERATE:
						if (Random.Float() < 0.1f * p) Buff.affect( enemy, Bleeding.class ).set( 2f * p );
						break;
					case ENFEEBLE:
						if (Random.Float() < 0.1f * p) Buff.affect( enemy, Weakness.class, 3f + p );
						break;
					case ARCLIGHT:
						if (Random.Float() < 0.2f) {
							Char nearest = nearestOther( hero, enemy );
							if (nearest != null) strike( hero, nearest, 2 * p );
						}
						break;
					case MARKSMAN:
						if (hero.belongings.attackingWeapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon) {
							strike( hero, enemy, 3 * p );
						}
						break;
					case BRAWLER:
						if (com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce.fightingUnarmed( hero )) {
							strike( hero, enemy, 4 * p );
						}
						break;
					case INERTIA:
						if (count( hero, INERTIA, 1 ) % 3 == 0) strike( hero, enemy, 3 * p );
						break;
					case OVERWHELM:
						if (enemy.HP * 1f / enemy.HT > hero.HP * 1f / hero.HT) strike( hero, enemy, 3 * p );
						break;
					case VENGEANCE:
						if (count( hero, VENGEANCE ) > 0) {
							count( hero, VENGEANCE, -1 );
							strike( hero, enemy, 3 * p );
						}
						break;
					case SOULCHAIN:
						if (count( hero, SOULCHAIN ) > 0) {
							count( hero, SOULCHAIN, -1 );
							strike( hero, enemy, Math.max( 1, dmg ) );
						}
						break;
					case BLOODPRICE:
						strike( hero, enemy, (int)(p * 2 * (1f - hero.HP * 1f / hero.HT)) );
						break;
					case BLOODTHIRST:
						if (flagged( hero, BLOODTHIRST )) {
							clearFlag( hero, BLOODTHIRST );
							strike( hero, enemy, Math.round( dmg * (0.5f + 0.25f * p) ) );
						}
						break;
					case ECHO:
						if (Random.Float() < 0.08f * p) strike( hero, enemy, Math.max( 1, Math.round( dmg * (0.2f + 0.1f * p) ) ) );
						break;
					case RAMPAGE:
						strike( hero, enemy, count( hero, RAMPAGE ) * 2 * p );
						break;
					default:
						break;
				}
			}
		} finally {
			busy = false;
		}
	}

	private static Char nearestOther( Hero hero, Char except ) {
		Char best = null;
		int bestDist = Integer.MAX_VALUE;
		for (Char c : com.shatteredpixel.shatteredpixeldungeon.actors.Actor.chars()) {
			if (c == hero || c == except || !c.isAlive() || !(c instanceof Mob)) continue;
			int d = Dungeon.level.distance( hero.pos, c.pos );
			if (d < bestDist && d <= 4) {
				bestDist = d;
				best = c;
			}
		}
		return best;
	}

	private static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage findMirror( Hero hero ) {
		for (Char c : com.shatteredpixel.shatteredpixeldungeon.actors.Actor.chars()) {
			if (c instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage
					&& c.isAlive() && c.alignment == Char.Alignment.ALLY) {
				return (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage) c;
			}
		}
		return null;
	}

	//returns how much of the damage is transferred to a mirror image
	public static int soulLinkTransfer( Hero hero, int dmg ) {
		int p = points( hero, SOUL_LINK );
		if (p <= 0 || dmg <= 0) return 0;
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage m = findMirror( hero );
		if (m == null) return 0;
		int transfer = Math.min( dmg - 1, Math.round( dmg * 0.1f * p ) );
		if (transfer <= 0) return 0;
		m.damage( transfer, hero );
		return transfer;
	}

	private static void spawnMirror( Hero hero, int hp ) {
		ArrayList<Integer> spawnPoints = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + i;
			if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( cell ) == null
					&& (Dungeon.level.passable[cell] || Dungeon.level.avoid[cell])) {
				spawnPoints.add( cell );
			}
		}
		if (spawnPoints.isEmpty()) return;

		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage m =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage();
		m.duplicate( hero );
		m.pos = spawnPoints.get( Random.Int( spawnPoints.size() ) );
		m.HP = m.HT = Math.max( 1, hp );
		GameScene.add( m );
	}

	private static void blinkNearby( Hero hero ) {
		for (int tries = 0; tries < 40; tries++) {
			int cell = hero.pos + Random.Int( -4, 5 ) + Random.Int( -4, 5 ) * Dungeon.level.width();
			if (cell >= 0 && cell < Dungeon.level.length()
					&& Dungeon.level.passable[cell]
					&& Dungeon.level.distance( hero.pos, cell ) >= 2
					&& com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( cell ) == null) {
				hero.pos = cell;
				return;
			}
		}
	}

	private static void push( Hero hero, Char enemy ) {
		int dir = Integer.signum( enemy.pos - hero.pos );
		int cell = enemy.pos + dir;
		if (dir != 0 && Dungeon.level.passable[cell]
				&& com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( cell ) == null) {
			enemy.pos = cell;
		}
	}

	//---- hero takes damage ----

	public static void onDamaged( Hero hero, int dmg, Object src ) {
		if (busy || hero == null || dmg <= 0) return;
		busy = true;
		try {
			for (Map.Entry<Talent, HextechRune> e : hero.runeMap.entrySet()) {
				int p = hero.pointsInTalent( e.getKey() );
				if (p <= 0) continue;

				switch (e.getValue()) {
					case THORNS:
						if (src instanceof Char) strike( hero, (Char) src, 2 * p );
						break;
					case BULWARK:
						shield( hero, 3 * p );
						break;
					case LASTSTAND:
						if (hero.HP < hero.HT * 0.3f) shield( hero, 2 * p );
						break;
					case DEFLECTION:
						if (count( hero, DEFLECTION, 1 ) == 1) shield( hero, Math.round( dmg * (0.2f + 0.1f * p) ) );
						break;
					case VENGEANCE:
						count( hero, VENGEANCE, 1 );
						break;
					case SECONDWIND:
						hero.HP = Math.min( hero.HT, hero.HP + 2 * p );
						break;
					case GRIT:
						if (hero.HP < hero.HT * 0.5f) hero.HP = Math.min( hero.HT, hero.HP + p );
						break;
					case TERROR:
						if (src instanceof Char && Random.Float() < 0.08f * p) Buff.affect( (Char) src, Vertigo.class, 2f + p );
						break;
					case PHASE:
						if (Random.Float() < 0.05f * p) com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.teleportChar( hero );
						break;
					case ADRENALINE:
						if (Random.Float() < 0.08f * p) Buff.affect( hero, Haste.class, 2f + p );
						break;
					case STONEFORM:
						if (Random.Float() < 0.08f * p) Buff.affect( hero, Invisibility.class, 1f + p );
						break;
					case RECOIL:
						if (src instanceof Char && Dungeon.level.distance( hero.pos, ((Char) src).pos ) > 1) {
							strike( hero, (Char) src, dmg * 3 * p / 10 );
						}
						break;
					case ARMORED_SOUL:
						if (count( hero, ARMORED_SOUL, 1 ) % 5 == 0) shield( hero, 3 * p );
						break;
					default:
						break;
				}
			}
		} finally {
			busy = false;
		}
	}

	//---- hero kills something ----

	public static void onKill( Hero hero, Char enemy ) {
		if (busy || hero == null || enemy == null) return;
		busy = true;
		try {
			for (Map.Entry<Talent, HextechRune> e : hero.runeMap.entrySet()) {
				int p = hero.pointsInTalent( e.getKey() );
				if (p <= 0) continue;

				switch (e.getValue()) {
					case SOULDRINK:
					case FEAST:
						hero.HP = Math.min( hero.HT, hero.HP + 3 * p );
						break;
					case SOULSHIELD:
						shield( hero, 4 * p );
						break;
					case RAMPAGE:
						count( hero, RAMPAGE, 1 );
						break;
					case SCAVENGER:
						if (Random.Float() < 0.1f * p) {
							com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty food =
									new com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty();
							food.quantity( p ).identify();
							food.collect();
						}
						break;
					case BOUNTY:
						com.shatteredpixel.shatteredpixeldungeon.items.Gold gold =
								new com.shatteredpixel.shatteredpixeldungeon.items.Gold();
						gold.quantity( Random.Int( 3, 5 * p ) );
						gold.collect();
						break;
					case KILLHASTE:
						Buff.affect( hero, Haste.class, 2f + p );
						break;
					case VANISH:
						Buff.affect( hero, Invisibility.class, 2f + p );
						break;
					case CORPSEBURST:
					case REAPER:
						for (int i : PathFinder.NEIGHBOURS8) {
							Char other = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( enemy.pos + i );
							if (other != null && other != hero && other.isAlive() && other instanceof Mob) {
								strike( hero, other, 4 * p );
							}
						}
						break;
					case BLOODTHIRST:
						if (count( hero, BLOODTHIRST, 1 ) % 3 == 0) {
							setFlag( hero, BLOODTHIRST );
						}
						break;
					case SOUL_HARVEST:
						if (Random.Float() < 0.1f * p) {
							spawnMirror( hero, 4 + 2 * p );
						}
						break;
					case SPACE_FOLD:
						if (Random.Float() < 0.2f * p) {
							blinkNearby( hero );
							Buff.affect( hero, Haste.class, 1f );
						}
						break;
					case SOULCHAIN:
						count( hero, SOULCHAIN, 1 );
						break;
					case MOMENTUM_KILL:
						count( hero, MOMENTUM_KILL, 1 );
						break;
					default:
						break;
				}
			}
		} finally {
			busy = false;
		}
	}

	//---- per turn ----

	public static void onTurn( Hero hero ) {
		if (busy || hero == null) return;
		busy = true;
		int turn = (turns.get( hero ) == null ? 0 : turns.get( hero )) + 1;
		turns.put( hero, turn );
		try {
			for (Map.Entry<Talent, HextechRune> e : hero.runeMap.entrySet()) {
				int p = hero.pointsInTalent( e.getKey() );
				if (p <= 0) continue;

				switch (e.getValue()) {
					case AURA:
						if (turn % 3 == 0) {
							for (int i : PathFinder.NEIGHBOURS8) {
								Char other = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( hero.pos + i );
								if (other != null && other.isAlive() && other instanceof Mob) {
									strike( hero, other, p );
								}
							}
						}
	break;
					case SPIKES:
						if (turn % 2 == 0) {
							for (int i : PathFinder.NEIGHBOURS8) {
								Char other = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( hero.pos + i );
								if (other != null && other.isAlive() && other instanceof Mob) {
									strike( hero, other, p );
								}
							}
						}
						break;
					case VIGOR:
						if (turn % 8 == 0) hero.HP = Math.min( hero.HT, hero.HP + 2 * p );
	break;
					case SIPHON_TURN:
						if (turn % 20 == 0) hero.HP = Math.min( hero.HT, hero.HP + 5 * p );
						break;
					case WANDSURGE:
						if (turn % 12 == 0) {
							for (com.shatteredpixel.shatteredpixeldungeon.items.Item it : hero.belongings.backpack.items) {
								if (it instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) {
									((com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) it).charge( hero );
								}
							}
						}
	break;
					case OVERCHARGE:
						if (turn % 12 == 0) {
							for (com.shatteredpixel.shatteredpixeldungeon.items.Item it : hero.belongings.backpack.items) {
								if (it instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) {
									((com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) it).charge( hero );
								}
							}
							hero.HP = Math.min( hero.HT, hero.HP + p );
						}
						break;
					case SHIELDFLOW:
						if (turn % 10 == 0) shield( hero, 2 * p );
						break;
					case HUNT:
						if (turn % 15 == 0) {
							Char nearest = nearestOther( hero, null );
							if (nearest != null && nearest.sprite != null) {
								nearest.sprite.flash();
							}
						}
						break;
					case FOCUS:
						if (turn % 12 == 0) Buff.affect( hero, Haste.class, 1f );
						break;
					case MEDITATE:
						if (turn % 15 == 0) {
							hero.HP = Math.min( hero.HT, hero.HP + p );
							shield( hero, p );
						}
	break;
					case BLOOM:
						if (turn % 15 == 0) shield( hero, 2 * p );
						break;
					case PREDATOR:
						if (count( hero, PREDATOR, 1 ) % 10 == 0) shield( hero, 5 * p );
						break;
					default:
						break;
				}
			}
		} finally {
			busy = false;
		}
	}

	//---- entering a new floor ----

	public static void onNewFloor( Hero hero ) {
		if (hero == null) return;
		resetCounters( hero );

		for (Map.Entry<Talent, HextechRune> e : hero.runeMap.entrySet()) {
			int p = hero.pointsInTalent( e.getKey() );
			if (p <= 0) continue;

			switch (e.getValue()) {
				case WARD:
					shield( hero, 5 * p );
					break;
				case SWIFT:
					Buff.affect( hero, Haste.class, 3f + p );
					break;
				case VEIL:
					Buff.affect( hero, Invisibility.class, 3f + p );
					break;
				case CARTOGRAPHY:
					for (int i = 0; i < Dungeon.level.length(); i++) {
						if (Random.Float() < 0.3f * p) {
							Dungeon.level.visited[i] = true;
							Dungeon.level.mapped[i] = true;
						}
					}
					break;
				case SCOUT:
					hero.HP = Math.min( hero.HT, hero.HP + p );
					if (Dungeon.level.exit() >= 0) {
						Dungeon.level.visited[Dungeon.level.exit()] = true;
						Dungeon.level.mapped[Dungeon.level.exit()] = true;
					}
					break;
				case SUPPLY:
					com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty f =
							new com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty();
					f.quantity( p ).identify().collect();
					break;
				case SANCTUARY:
					hero.HP = Math.min( hero.HT, hero.HP + 5 * p );
					break;
				case SIZE_SHIFT:
					count( hero, SIZE_SHIFT, 1 );
					break;
				case MIRROR_IMAGE:
					spawnMirror( hero, 8 + 4 * p );
					break;
				case SACRIFICE:
					hero.HP = Math.max( 1, hero.HP - hero.HT * Math.max( 2, 10 - 2 * p ) / 100 );
					break;
				case LONG_SHOT:
					Buff.affect( hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision.class, 9999f );
					break;
				case LIGHTFOOT:
					for (com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap t :
							Dungeon.level.traps.values()) {
						if (Random.Float() < 0.15f * p) t.visible = true;
					}
					break;
				case RESOLVE:
					shield( hero, 2 * p );
					Buff.detach( hero, Poison.class );
					Buff.detach( hero, Burning.class );
					Buff.detach( hero, Bleeding.class );
					Buff.detach( hero, Weakness.class );
					Buff.detach( hero, Vertigo.class );
					break;
				default:
					break;
			}
		}
	}

	//---- pickup ----

	public static void onPickup( Hero hero, Item item ) {
		if (hero == null || item == null) return;
		for (Map.Entry<Talent, HextechRune> e : hero.runeMap.entrySet()) {
			int p = hero.pointsInTalent( e.getKey() );
			if (p <= 0) continue;

			switch (e.getValue()) {
				case CURSE_AFFINITY:
					if (item.cursed) {
						item.cursed = false;
						item.identify();
						hero.HP = Math.min( hero.HT, hero.HP + p );
					}
					break;
				case APPRAISE:
					if (!item.isIdentified()) item.identify();
					hero.HP = Math.min( hero.HT, hero.HP + p );
					break;
				case HOARDER:
					if (Random.Float() < 0.1f * p && item.isUpgradable()) {
						item.upgrade( p );
					}
					break;
				case LUCKY:
					if (Random.Float() < 0.1f * p) item.upgrade( 1 );
					break;
				case GREED:
					if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.Gold) {
						((com.shatteredpixel.shatteredpixeldungeon.items.Gold) item).quantity( p );
					}
					break;
				default:
					break;
			}
		}
	}
}
