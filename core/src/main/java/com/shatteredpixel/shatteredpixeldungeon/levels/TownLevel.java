package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RpgQuestBoard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

//the rpg hub: a small safe town with a shopkeeper, quest board and a way back to the dungeon
public class TownLevel extends Level {

	private static final int W = 17;
	private static final int H = 11;

	{
		color1 = 0x4a3b2a;
		color2 = 0xc9b27a;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HALLS;
	}

	protected int arrivalCell = -1;

	@Override
	protected boolean build() {

		setSize( W, H );

		for (int y = 0; y < H; y++) {
			for (int x = 0; x < W; x++) {
				int cell = y * W + x;
				if (x == 0 || y == 0 || x == W - 1 || y == H - 1) {
					map[cell] = Terrain.WALL;
				} else if (x >= 3 && x <= W - 4 && y >= 3 && y <= H - 4) {
					map[cell] = Terrain.EMPTY_SP;
				} else {
					map[cell] = Terrain.EMPTY;
				}
			}
		}

		arrivalCell = (H - 2) * W + W / 2;
		map[arrivalCell] = Terrain.EMPTY_SP;

		transitions.add( new LevelTransition( this, arrivalCell,
				LevelTransition.Type.BRANCH_ENTRANCE, 1, 0,
				LevelTransition.Type.BRANCH_EXIT ) );



		return true;
	}

	@Override
	protected void createMobs() {
		//fixed anchors, but snapped to a nearby walkable cell in case the layout shifts
		Shopkeeper shop = new Shopkeeper();
		shop.pos = freeCellNear( (H / 2) * W + W / 2 + 4 );
		mobs.add( shop );

		RpgQuestBoard board = new RpgQuestBoard();
		board.pos = freeCellNear( (H / 2) * W + W / 2 - 4 );
		mobs.add( board );

		TownPortal portal = new TownPortal();
		portal.pos = freeCellNear( 4 * W + W / 2 );
		mobs.add( portal );

		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampInnkeeper inn =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampInnkeeper();
		inn.pos = freeCellNear( 7 * W + W / 2 + 4 );
		mobs.add( inn );

		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith smith =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith();
		smith.pos = freeCellNear( 3 * W + W / 2 - 4 );
		mobs.add( smith );

		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampGambler gambler =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampGambler();
		gambler.pos = freeCellNear( 7 * W + W / 2 - 4 );
		mobs.add( gambler );

		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampChest chest =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampChest();
		chest.pos = freeCellNear( 3 * W + W / 2 + 4 );
		mobs.add( chest );



	}

	private boolean walkable( int cell ) {
		return cell >= 0 && cell < length()
				&& map[cell] != Terrain.WALL
				&& map[cell] != Terrain.DOOR
				&& map[cell] != Terrain.SECRET_DOOR
				&& map[cell] != Terrain.LOCKED_DOOR
				&& passable[cell]
				&& cell != arrivalCell
				&& findMob( cell ) == null;
	}

	private int freeCellNear( int desired ) {
		if (walkable( desired )) return desired;
		for (int radius = 1; radius <= 5; radius++) {
			for (int i = 0; i < length(); i++) {
				if (distance( desired, i ) != radius) continue;
				if (walkable( i )) return i;
			}
		}
		return desired;
	}

	@Override
	public void playLevelMusic() {
		if (com.shatteredpixel.shatteredpixeldungeon.rpg.RpgMusic.townBgm()) return;
		com.watabou.noosa.audio.Music.INSTANCE.play( Assets.Music.CAMP_AMBIENT, true );
	}

	@Override
	protected void createItems() {
	}

	private float createdAt = -1;

	@Override
	public void create() {
		super.create();
		createdAt = System.currentTimeMillis();
	}

	@Override
	public boolean activateTransition( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero,
			LevelTransition transition ) {
		//the town is a destination only: leaving is done through the portal npc
		return false;
	}

	@Override
	public int entrance() {
		return arrivalCell;
	}

	@Override
	public int exit() {
		return arrivalCell;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return arrivalCell;
	}

	@Override
	public void seal() {
		super.seal();
	}

	public int arrival() {
		return arrivalCell;
	}
}
