package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.rpg.MetaProfile;
import com.shatteredpixel.shatteredpixeldungeon.rpg.Quest;
import com.shatteredpixel.shatteredpixeldungeon.rpg.QuestLog;
import com.shatteredpixel.shatteredpixeldungeon.rpg.RpgStyle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;

//chapter quest board, styled with the dark fantasy palette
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

	private String flavorText() {
		Quest q1 = QuestLog.byId( "ch1_q1" );
		Quest boss = QuestLog.byId( "ch1_q3" );
		Quest c2boss = QuestLog.byId( "ch2_q2" );

		if (c2boss != null && c2boss.state == Quest.State.DONE) {
			return "镇长：\"第二章也过了？地牢深处的门，真的在为你打开。\"";
		}
		if (boss != null && boss.state == Quest.State.CLAIMED) {
			return "镇长：\"第二道门已经开了，往下走吧。\"";
		}
		if (q1 != null && q1.state == Quest.State.CLAIMED) {
			return "镇长：\"先攒点金币，地牢里的商人不收赊账。\"";
		}
		return "镇长：\"新来的？先把第一层清干净，活下来再说。\"";
	}

	public WndQuestBoard() {
		super();

		ColorBlock bg = new ColorBlock( WIDTH - 8, 10, RpgStyle.BG );
		bg.x = 4;
		bg.y = 4;
		add( bg );

		int y = 8;

		RenderedTextBlock title = PixelScene.renderTextBlock( "任务板 · " + chapterName(), 9 );
		title.hardlight( RpgStyle.TITLE );
		title.setPos( (WIDTH - title.width()) / 2f, y );
		add( title );
		y = (int)(title.bottom() + 3*GAP);

		ColorBlock line = new ColorBlock( WIDTH - 24, 1, RpgStyle.ACCENT );
		line.x = 12;
		line.y = y;
		add( line );
		y += 3*GAP;

		RenderedTextBlock flavor = PixelScene.renderTextBlock( flavorText(), 6 );
		flavor.maxWidth( WIDTH - 8 );
		flavor.hardlight( RpgStyle.TEXT_DIM );
		flavor.setPos( 4, y );
		add( flavor );
		y = (int)(flavor.bottom() + 4*GAP);

		for (final Quest q : QuestLog.quests()) {

			RenderedTextBlock name = PixelScene.renderTextBlock( q.title, 7 );
			name.hardlight( RpgStyle.TEXT );
			name.setPos( 4, y );
			add( name );
			y = (int)(name.bottom() + GAP);

			RenderedTextBlock desc = PixelScene.renderTextBlock( q.desc, 6 );
			desc.maxWidth( WIDTH - 8 );
			desc.setPos( 4, y );
			desc.hardlight( RpgStyle.TEXT_FAINT );
			add( desc );
			y = (int)(desc.bottom() + GAP);

			if (q.state == Quest.State.ACTIVE || q.state == Quest.State.DONE) {
				RenderedTextBlock prog = PixelScene.renderTextBlock( q.progressText(), 6 );
				prog.setPos( 4, y );
				prog.hardlight( q.state == Quest.State.DONE ? RpgStyle.GOOD : RpgStyle.ACCENT );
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
				claim.setRect( 4, y, WIDTH - 8, 16 );
				add( claim );
				y = (int)(claim.bottom() + GAP);
			} else if (q.state == Quest.State.LOCKED) {
				RenderedTextBlock locked = PixelScene.renderTextBlock( "未解锁", 6 );
				locked.setPos( 4, y );
				locked.hardlight( RpgStyle.TEXT_FAINT );
				add( locked );
				y = (int)(locked.bottom() + GAP);
			} else if (q.state == Quest.State.CLAIMED) {
				RenderedTextBlock done = PixelScene.renderTextBlock( "已完成", 6 );
				done.setPos( 4, y );
				done.hardlight( RpgStyle.GOOD );
				add( done );
				y = (int)(done.bottom() + GAP);
			}

			y += 4;
		}

		RenderedTextBlock meta = PixelScene.renderTextBlock(
				"累计击杀 " + MetaProfile.kills + " ｜ 通关章节 " + MetaProfile.chapters + " ｜ 最深层数 " + MetaProfile.bestDepth, 6 );
		meta.maxWidth( WIDTH - 8 );
		meta.hardlight( RpgStyle.TEXT_FAINT );
		meta.setPos( 4, y + 2*GAP );
		add( meta );
		y = (int)(meta.bottom() + GAP);

		bg.size( WIDTH - 8, y - 4 );

		resize( WIDTH, y + 6 );
	}
}
