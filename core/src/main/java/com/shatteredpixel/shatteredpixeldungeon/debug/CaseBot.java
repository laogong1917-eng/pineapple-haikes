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

package com.shatteredpixel.shatteredpixeldungeon.debug;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.hextech.CaseRarity;
import com.shatteredpixel.shatteredpixeldungeon.items.hextech.HextechCasePool;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndCaseOpening;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Scene;
import com.watabou.utils.DeviceCompat;

import java.util.EnumMap;
import java.util.Map;

//Automated smoke-test bot for the hextech case-opening system.
//On debug builds it can start a run on its own and then drive the real window:
//fast-forwarded spins, closing mid-spin, reward delivery, and rolled rarity odds.
//Run it with: gradlew desktop:debug -Pcasebot [-PcasebotExit]
public class CaseBot {

	private static final String TAG = "CaseBot";

	private static boolean pending = false;
	private static boolean started = false;
	private static int botSlot = -1;
	private static boolean finished = false;

	private static int fastSpins = 0;
	private static int fastOk = 0;
	private static int closeSpins = 0;
	private static int closeOk = 0;
	private static int animSpins = 0;
	private static int animOk = 0;

	//accepts both -Dflag=true and -Dflag=1
	private static boolean flag( String key ) {
		String value = System.getProperty( key );
		return value != null && (value.equalsIgnoreCase( "true" ) || value.equals( "1" ));
	}

	public static boolean autoStart() {
		return !started && DeviceCompat.isDebug() && flag( "spd.casebot" );
	}

	public static boolean pending() {
		return pending;
	}

	private static void log( String message ) {
		Gdx.app.log( TAG, message );
	}

	//starts a fresh run from the title screen, then lets the bot continue once GameScene is up
	public static void startFromTitle() {
		if (started) {
			return;
		}
		started = true;

		log( "starting a new run" );

		int slot = GamesInProgress.firstEmpty();
		if (slot == -1) {
			log( "all save slots are full, refusing to start a test run" );
			return;
		}

		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		botSlot = slot;
		GamesInProgress.curSlot = slot;

		Dungeon.hero = null;
		Dungeon.daily = Dungeon.dailyReplay = false;
		Dungeon.initSeed();

		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		pending = true;
		ShatteredPixelDungeon.switchScene( InterlevelScene.class );
	}

	//called once the game scene exists, waits a moment and then runs everything
	public static void onScene( final Scene scene ) {
		if (finished) {
			return;
		}
		pending = false;

		scene.add( new Gizmo() {
			private float time = 0;

			@Override
			public void update() {
				time += Game.elapsed;
				if (time > 1f) {
					kill();
					runAll( scene );
				}
			}
		} );
	}

	private static void runAll( Scene scene ) {
		if (Dungeon.hero == null) {
			log( "no hero in the dungeon, aborting" );
			return;
		}

		log( "=== hextech case self-test ===" );

		testFastSpins();
		testCloseMidSpin();

		//the animated spins take a few frames, so the rest waits for them to finish
		testAnimated( scene, 3, () -> finish( scene ) );
	}

	private static void finish( Scene scene ) {
		if (finished) {
			return;
		}
		finished = true;

		String odds = testOdds();
		String summary = buildSummary( odds );
		log( summary.replace( "\n", " | " ) );

		scene.add( new WndMessage( summary ) );

		if (flag( "spd.casebot.exit" )) {
			log( "exiting" );

			//remove the throwaway test run and skip the usual shutdown save
			if (botSlot != -1) {
				Dungeon.deleteGame( botSlot, true );
			}
			System.exit( 0 );
		}
	}

	//runs many spins with the animation skipped, checking that every prize is handed over
	private static void testFastSpins() {
		final int count = 200;
		final int[] ok = {0};

		WndCaseOpening wnd = new WndCaseOpening( HextechCasePool.defaultPool() );
		wnd.rewardListener = ( item, rarity, delivered ) -> {
			if (delivered) ok[0]++;
		};

		for (int i = 0; i < count; i++) {
			wnd.startSpin();
			wnd.finishNow();
		}
		wnd.destroy();

		fastSpins += count;
		fastOk += ok[0];
		log( "fast spins: " + ok[0] + "/" + count );
	}

	//closing the window mid-spin must still deliver the already-rolled prize
	private static void testCloseMidSpin() {
		final int[] ok = {0};

		WndCaseOpening wnd = new WndCaseOpening( HextechCasePool.defaultPool() );
		wnd.rewardListener = ( item, rarity, delivered ) -> {
			if (delivered) ok[0]++;
		};

		wnd.startSpin();
		wnd.destroy();

		closeSpins++;
		closeOk += ok[0];
		log( "close mid-spin: " + ok[0] + "/1" );
	}

	//plays a few spins through the real animation, just at a much faster clock
	private static void testAnimated( final Scene scene, final int target, final Runnable done ) {
		WndCaseOpening.timeScale = 12f;

		final WndCaseOpening wnd = new WndCaseOpening( HextechCasePool.defaultPool() );
		scene.add( wnd );

		final int[] rewards = {0};
		wnd.rewardListener = ( item, rarity, delivered ) -> {
			if (delivered) rewards[0]++;
		};

		scene.add( new Gizmo() {
			private int started = 0;

			@Override
			public void update() {
				if (rewards[0] >= target) {
					kill();
					WndCaseOpening.timeScale = 1f;
					scene.erase( wnd );
					wnd.destroy();

					animSpins += target;
					animOk += Math.min( rewards[0], target );
					log( "animated spins: " + rewards[0] + "/" + target );

					done.run();
					return;
				}

				if (!wnd.isSpinning() && started == rewards[0] && started < target) {
					wnd.startSpin();
					started++;
				}
			}
		} );
	}

	//rolls the pool a lot and reports the actual rarity distribution
	private static String testOdds() {
		HextechCasePool pool = HextechCasePool.defaultPool();

		Map<CaseRarity, Integer> counts = new EnumMap<>( CaseRarity.class );
		for (CaseRarity rarity : CaseRarity.values()) {
			counts.put( rarity, 0 );
		}

		final int rolls = 5000;
		for (int i = 0; i < rolls; i++) {
			HextechCasePool.Drop drop = pool.roll();
			counts.put( drop.rarity, counts.get( drop.rarity ) + 1 );
		}

		StringBuilder sb = new StringBuilder();
		for (Map.Entry<CaseRarity, Integer> entry : counts.entrySet()) {
			sb.append( entry.getKey().title() )
					.append( ": " )
					.append( String.format( "%.1f%%", entry.getValue() * 100f / rolls ) )
					.append( '\n' );
		}
		return sb.toString();
	}

	private static String buildSummary( String odds ) {
		StringBuilder sb = new StringBuilder();
		sb.append( "CaseBot results" ).append( '\n' ).append( '\n' );
		sb.append( "fast spins: " ).append( fastOk ).append( '/' ).append( fastSpins ).append( '\n' );
		sb.append( "close mid-spin: " ).append( closeOk ).append( '/' ).append( closeSpins ).append( '\n' );
		sb.append( "animated spins: " ).append( animOk ).append( '/' ).append( animSpins ).append( '\n' );
		sb.append( '\n' );
		sb.append( "odds over 5000 rolls:" ).append( '\n' ).append( odds );
		return sb.toString();
	}
}
