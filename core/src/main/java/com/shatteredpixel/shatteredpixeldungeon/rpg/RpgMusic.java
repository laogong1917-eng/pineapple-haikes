package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.TownLevel;
import com.watabou.noosa.audio.Music;

//local-only bgm pack: files live in assets/music/bs/ and are gitignored.
//if the pack is missing the game falls back to the bundled tracks.
public class RpgMusic {

	private static boolean has( String path ) {
		return Gdx.files.internal( path ).exists();
	}

	public static boolean townBgm() {
		if (has( "music/bs/town1.ogg" )) {
			Music.INSTANCE.play( "music/bs/town1.ogg", true );
			return true;
		}
		return false;
	}

	public static boolean dungeonBgm( Level level ) {
		if (level instanceof TownLevel) return false;
		//keep vanilla boss music
		if (Dungeon.depth % 5 == 0) return false;

		int region = Math.min( 5, (Dungeon.depth - 1) / 4 + 1 );
		String path = "music/bs/dungeon" + region + ".ogg";
		if (has( path )) {
			Music.INSTANCE.play( path, true );
			return true;
		}
		return false;
	}
}
