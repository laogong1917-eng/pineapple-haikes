package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.rpg.Quest;
import com.shatteredpixel.shatteredpixeldungeon.rpg.QuestLog;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

//chapter 1 quest board
public class WndQuestBoard extends Window {

	private static final int WIDTH = 210;
	private static final int GAP = 2;

	private String chapterName() {
		Quest boss = QuestLog.byId( "ch1_q3" );
		if (boss != null && boss.state == Quest.State.CLAIMED) {
			return "第二章";
		}
		return "第一章";
	}

	public WndQuestBoard() {
		super();

		int y = 0;

		RenderedTextBlock title = PixelScene.renderTextBlock( "任务板 · " + chapterName(), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2f, y );
		add( title );
		y = (int)(title.bottom() + 3*GAP);

		for (final Quest q : QuestLog.quests()) {

			RenderedTextBlock name = PixelScene.renderTextBlock( q.title, 7 );
			name.hardlight( 0xFFFFFF );
			name.setPos( 0, y );
			add( name );
			y = (int)(name.bottom() + GAP);

			RenderedTextBlock desc = PixelScene.renderTextBlock( q.desc, 6 );
			desc.maxWidth( WIDTH );
			desc.setPos( 0, y );
			desc.hardlight( 0xAAAAAA );
			add( desc );
			y = (int)(desc.bottom() + GAP);

			if (q.state == Quest.State.ACTIVE || q.state == Quest.State.DONE) {
				RenderedTextBlock prog = PixelScene.renderTextBlock( q.progressText(), 6 );
				prog.setPos( 0, y );
				prog.hardlight( q.state == Quest.State.DONE ? 0x55FF55 : 0xFFFF55 );
				add( prog );
				y = (int)(prog.bottom() + GAP);
			}

			if (q.state == Quest.State.DONE) {
				RedButton claim = new RedButton( "领取奖励（" + q.rewardGold + " 金币）" ) {
					@Override
					protected void onClick() {
						super.onClick();
						QuestLog.claim( Dungeon.hero, q.id );
						hide();
						GameScene.show( new WndQuestBoard() );
					}
				};
				claim.setRect( 0, y, WIDTH, 16 );
				add( claim );
				y = (int)(claim.bottom() + GAP);
			} else if (q.state == Quest.State.LOCKED) {
				RenderedTextBlock locked = PixelScene.renderTextBlock( "未解锁", 6 );
				locked.setPos( 0, y );
				locked.hardlight( 0x888888 );
				add( locked );
				y = (int)(locked.bottom() + GAP);
			} else if (q.state == Quest.State.CLAIMED) {
				RenderedTextBlock done = PixelScene.renderTextBlock( "已完成", 6 );
				done.setPos( 0, y );
				done.hardlight( 0x55FF55 );
				add( done );
				y = (int)(done.bottom() + GAP);
			}

			y += 4;
		}

		resize( WIDTH, y + GAP );
	}
}
