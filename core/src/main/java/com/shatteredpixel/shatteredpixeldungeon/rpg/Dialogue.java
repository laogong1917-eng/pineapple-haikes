package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

//chapter dialogue for the rpg layer
public class Dialogue {

	public static final String CHAPTER_ONE_INTRO =
			"你在地牢门口醒来，身边只剩一块残破的石碑。\n\n" +
			"石碑上刻着：『想要下去，先证明你配得上。』\n\n" +
			"起点的小镇还亮着灯，商铺老板和任务板都在等你。";

	public static final String CHAPTER_ONE_CLEAR =
			"腐化的黏液终于停止了蠕动。\n\n" +
			"你从它体内取出一枚发烫的符文石，石碑上的第一条刻痕亮了起来。\n\n" +
			"通往更深处的路，似乎开了。";

	public static void show( final String text ) {
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndStory( text ) );
			}
		} );
	}
}
