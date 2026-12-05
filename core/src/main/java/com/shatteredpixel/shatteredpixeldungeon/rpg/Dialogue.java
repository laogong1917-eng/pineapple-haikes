package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndRpgStory;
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

	public static final String CHAPTER_TWO_INTRO =
			"空气中的酸味淡了，取而代之的是铁锈与旧血。\n\n" +
			"石碑上的第二道刻痕亮起，像是有什么东西在更深处等你。\n\n" +
			"回据点补给一下，再往下走吧。";

	public static final String CHAPTER_TWO_CLEAR =
			"Tengu 的面具碎在地上，风从裂口里灌了进来。\n\n" +
			"第二道刻痕亮了，深处传来更沉的心跳声。\n\n" +
			"回营地整备一下吧。";

	public static void show( final String text ) {
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndRpgStory( text ) );
			}
		} );
	}
}
