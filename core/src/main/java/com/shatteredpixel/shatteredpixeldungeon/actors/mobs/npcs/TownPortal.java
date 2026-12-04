package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.watabou.noosa.Game;

//travels between the dungeon and the town hub
public class TownPortal extends NPC {

	{
		spriteClass = StatueSprite.class;
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		//distinct look from the quest board statue
		if (sprite != null) sprite.hardlight( 0x66CCFF );
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		travel();
		return true;
	}

	public static void travel() {
		Level.beforeTransition();
		if (Dungeon.branch == 0) {
			InterlevelScene.curTransition = new LevelTransition( Dungeon.level, Dungeon.hero.pos,
					LevelTransition.Type.BRANCH_ENTRANCE, 1, 2,
					LevelTransition.Type.BRANCH_ENTRANCE );
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		} else {
			InterlevelScene.curTransition = new LevelTransition( Dungeon.level, Dungeon.hero.pos,
					LevelTransition.Type.BRANCH_EXIT, 1, 0,
					LevelTransition.Type.BRANCH_EXIT );
			InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
		}
		Game.switchScene( InterlevelScene.class );
	}
}
