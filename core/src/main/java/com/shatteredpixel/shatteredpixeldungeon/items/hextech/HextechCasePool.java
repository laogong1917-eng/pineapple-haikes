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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.hextech;

import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

//the contents of a hextech case: a list of item factories with drop weights
public class HextechCasePool {

	public interface ItemFactory {
		Item create();
	}

	public static class Entry {
		public final ItemFactory factory;
		public final float weight;

		public Entry( ItemFactory factory, float weight ) {
			this.factory = factory;
			this.weight = weight;
		}
	}

	private final List<Entry> entries = new ArrayList<>();
	private float totalWeight = 0;

	public HextechCasePool add( ItemFactory factory, float weight ) {
		if (weight > 0) {
			entries.add( new Entry( factory, weight ) );
			totalWeight += weight;
		}
		return this;
	}

	public boolean isEmpty() {
		return entries.isEmpty();
	}

	//rolls a single item out of the pool, weighted by each entry's weight
	public Item roll() {
		if (entries.isEmpty()) {
			return null;
		}

		float roll = Random.Float( totalWeight );
		for (Entry entry : entries) {
			roll -= entry.weight;
			if (roll < 0) {
				return entry.factory.create();
			}
		}

		return entries.get( entries.size() - 1 ).factory.create();
	}

	//placeholder contents, to be replaced once the hextech dungeon itself is designed
	public static HextechCasePool defaultPool() {
		HextechCasePool pool = new HextechCasePool();
		pool.add( PotionOfHealing::new, 24 );
		pool.add( PotionOfHaste::new, 10 );
		pool.add( PotionOfInvisibility::new, 8 );
		pool.add( PotionOfExperience::new, 4 );
		pool.add( ScrollOfUpgrade::new, 4 );
		pool.add( ScrollOfIdentify::new, 12 );
		pool.add( ScrollOfTeleportation::new, 10 );
		pool.add( ScrollOfMagicMapping::new, 8 );
		pool.add( () -> {
			Gold gold = new Gold();
			gold.quantity( Random.Int( 40, 120 ) );
			return gold;
		}, 20 );
		return pool;
	}
}
