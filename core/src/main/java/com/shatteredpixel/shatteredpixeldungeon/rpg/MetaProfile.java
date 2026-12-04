package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

//progress that persists across runs (kept in settings, not in the save slot)
public class MetaProfile {

	private static final String KILLS = "rpg_meta_kills";
	private static final String CHAPTERS = "rpg_meta_chapters";
	private static final String DEPTH = "rpg_meta_depth";

	private static boolean loaded = false;
	public static int kills = 0;
	public static int chapters = 0;
	public static int bestDepth = 0;

	public static void load() {
		if (loaded) return;
		loaded = true;
		kills = SPDSettings.getMetaInt( KILLS, 0 );
		chapters = SPDSettings.getMetaInt( CHAPTERS, 0 );
		bestDepth = SPDSettings.getMetaInt( DEPTH, 0 );
	}

	public static void save() {
		SPDSettings.putMetaInt( KILLS, kills );
		SPDSettings.putMetaInt( CHAPTERS, chapters );
		SPDSettings.putMetaInt( DEPTH, bestDepth );
	}

	public static void onKill() {
		load();
		kills++;
		save();
	}

	public static void onChapterCleared() {
		load();
		chapters++;
		save();
	}

	public static void onDepth( int depth ) {
		load();
		if (depth > bestDepth) {
			bestDepth = depth;
			save();
		}
	}

	//permanent bonus for every chapter cleared
	public static int bonusHT() {
		load();
		return 2 * chapters;
	}

	public static void applyTo( Hero hero ) {
		int bonus = bonusHT();
		if (bonus > 0) {
			hero.HT += bonus;
			hero.HP += bonus;
		}
	}
}
