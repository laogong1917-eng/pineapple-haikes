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
		Shopkeeper shop = new Shopkeeper();
		shop.pos = (H / 2) * W + W / 2 - 3;
		if (Actor.findChar( shop.pos ) == null && map[shop.pos] != Terrain.WALL) {
			mobs.add( shop );
		}

		RpgQuestBoard board = new RpgQuestBoard();
		board.pos = (H / 2) * W + W / 2 + 3;
		if (Actor.findChar( board.pos ) == null && map[board.pos] != Terrain.WALL) {
			mobs.add( board );
		}

		TownPortal portal = new TownPortal();
		portal.pos = arrivalCell - W;
		if (Actor.findChar( portal.pos ) == null && map[portal.pos] != Terrain.WALL) {
			mobs.add( portal );
		}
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
		//ignore transitions right after arriving, otherwise the hero can bounce
		if (createdAt > 0 && System.currentTimeMillis() - createdAt < 2000L) {
			return false;
		}
		return super.activateTransition( hero, transition );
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
