package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.Game;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuestBoard;

//the rpg quest board, placed in the first room of the dungeon
public class RpgQuestBoard extends NPC {

	{
		spriteClass = StatueSprite.class;
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		//gold statue, distinct from the blue return portal
		if (sprite != null) sprite.hardlight( 0xFFD479 );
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
		//indestructible
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, c.pos );
		if (c != Dungeon.hero) {
			return true;
		}
		Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				GameScene.show( new WndQuestBoard() );
			}
		} );
		return true;
	}
}
