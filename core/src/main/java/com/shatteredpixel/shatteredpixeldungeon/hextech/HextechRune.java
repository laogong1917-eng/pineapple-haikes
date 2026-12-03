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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

//In the hextech dungeon every talent slot is replaced by a random hextech rune.
//The talent system itself is untouched: the same slots, tiers, points and UI are used,
//only the rune's effect, name and icon differ from the class talent normally found there.
public enum HextechRune {

	VITALITY( RuneRarity.COMMON, 174, Effect.MAX_HP, 6 ),
	PRECISION( RuneRarity.COMMON, 161, Effect.ACCURACY, 2 ),
	AGILITY( RuneRarity.COMMON, 97, Effect.EVASION, 2 ),
	TOUGHNESS( RuneRarity.COMMON, 163, Effect.ARMOR, 1 ),

	VIGOR( RuneRarity.UNCOMMON, 0, Effect.MAX_HP, 9 ),
	CARAPACE( RuneRarity.UNCOMMON, 175, Effect.ARMOR, 2 ),
	MIGHT( RuneRarity.UNCOMMON, 10, Effect.STRENGTH, 1 ),

	HUNTER( RuneRarity.RARE, 167, Effect.ACCURACY, 3 ),
	SHADOWSTEP( RuneRarity.RARE, 166, Effect.EVASION, 3 ),
	BULWARK( RuneRarity.RARE, 99, Effect.ARMOR, 3 ),

	TITAN( RuneRarity.EPIC, 96, Effect.MAX_HP, 12 ),

	IMMORTAL( RuneRarity.LEGENDARY, 168, Effect.MAX_HP, 18 );

	public enum Effect {
		MAX_HP, ACCURACY, EVASION, ARMOR, STRENGTH
	}

	public final RuneRarity rarity;
	public final int icon;
	public final Effect effect;
	public final int perPoint;

	HextechRune( RuneRarity rarity, int icon, Effect effect, int perPoint ) {
		this.rarity = rarity;
		this.icon = icon;
		this.effect = effect;
		this.perPoint = perPoint;
	}

	public String title() {
		return Messages.get( HextechRune.class, name().toLowerCase( Locale.ENGLISH ) );
	}

	public String desc() {
		return Messages.get( HextechRune.class, name().toLowerCase( Locale.ENGLISH ) + "_desc", perPoint );
	}

	public static HextechRune forTalent( Hero hero, Talent talent ) {
		if (hero == null || talent == null) {
			return null;
		}

		HextechRune rune = hero.runeMap.get( talent );
		if (rune != null) {
			return rune;
		}

		//talents added mid-run (subclass, armor ability) get their rune the first time they're needed
		if (!hero.hasTalentSlot( talent )) {
			return null;
		}

		Random.pushGenerator( Dungeon.seed * 31L + talent.ordinal() * 131L );
		try {
			rune = random( hero.runeMap );
		} finally {
			Random.popGenerator();
		}
		hero.runeMap.put( talent, rune );
		return rune;
	}

	//rolls one rune for every talent slot the hero has, once, at the start of a run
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

	//immediate effects on upgrading a talent point; passive bonuses are computed from the map
	public static void applyUpgrade( Hero hero, Talent talent ) {
		HextechRune rune = forTalent( hero, talent );
		if (rune == null) {
			return;
		}
		switch (rune.effect) {
			case MAX_HP:
				hero.HT += rune.perPoint;
				hero.HP = Math.min( hero.HT, hero.HP + rune.perPoint );
				break;
			case STRENGTH:
				hero.STR += rune.perPoint;
				break;
			default:
				break;
		}
	}

	public static int accuracyBonus( Hero hero ) {
		return totalBonus( hero, Effect.ACCURACY );
	}

	public static int evasionBonus( Hero hero ) {
		return totalBonus( hero, Effect.EVASION );
	}

	public static int armorBonus( Hero hero ) {
		return totalBonus( hero, Effect.ARMOR );
	}

	private static int totalBonus( Hero hero, Effect effect ) {
		if (hero == null) {
			return 0;
		}
		int total = 0;
		for (Map.Entry<Talent, HextechRune> entry : hero.runeMap.entrySet()) {
			if (entry.getValue().effect == effect) {
				total += entry.getValue().perPoint * hero.pointsInTalent( entry.getKey() );
			}
		}
		return total;
	}
}
